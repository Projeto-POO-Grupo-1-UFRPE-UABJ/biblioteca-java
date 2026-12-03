package telas;

import gerenciadores.FiltroLivros;
import gerenciadores.GerenciadorEmprestimos;
import gerenciadores.GerenciadorLivros;
import modelos.Emprestimo;
import modelos.Livro;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import excecoes.*;
import utilitarios.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class TelaLivros extends JFrame implements ActionListener {
    JPanel linha1Caixas = new JPanel(new BorderLayout(5, 0));
    JPanel linha2Caixas = new JPanel(new BorderLayout(5, 0));
    JPanel linha2DireitaCaixas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
    JPanel painelBotoes = new JPanel(new BorderLayout(15, 5));
    JPanel painelEsquerdaBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
    JPanel painelDireitaBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
    JPanel painelMeio = new JPanel(new GridLayout(3, 1, 0, 5));
    JPanel painelTabela = new JPanel(new BorderLayout(15, 15));
    JPanel painelConteudo = new JPanel(new BorderLayout(0, 10));

    String[] colunas = {"ID", "Título", "Autor", "ISBN", "Estoque", "Disponíveis"};
    DefaultTableModel modeloTabela = new DefaultTableModel(colunas, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == 0 || columnIndex == 4 || columnIndex == 5) {
                return Integer.class;
            }
            return String.class;
        }
    };
    DefaultTableCellRenderer centralizado = new DefaultTableCellRenderer();
    private final JTable tabela = new JTable(modeloTabela);
    JScrollPane scroll = new JScrollPane(tabela);
    TableRowSorter<TableModel> ordenador = new TableRowSorter<>(tabela.getModel());

    private final JTextField campoTitulo = new JTextField(80);
    private final JTextField campoAutor = new JTextField(40);
    private final JTextField campoISBN = new JTextField(20);
    private final SpinnerNumberModel modeloSpinner = new SpinnerNumberModel(0, 0, 99999, 1);
    private final JSpinner campoExemplares = new JSpinner(modeloSpinner);

    private final JMenuItem itemEditar = new JMenuItem("Editar");
    private final JMenuItem itemRemover = new JMenuItem("Remover");
    private final JMenuItem itemListarEmprestimos = new JMenuItem("Listar Empréstimos");

    private final JButton botaoCadastrar = new JButton("Cadastrar");
    private final JButton botaoLimpar = new JButton("Limpar");
    private final JButton botaoBuscar = new JButton("Buscar");
    private final JButton botaoRelatorio = new JButton("Exportar CSV");

    private final JComboBox<FiltroLivros> comboFiltro = new JComboBox<>(FiltroLivros.values());

    private final JLabel textoBusca = new JLabel(" ");
    private Integer buscaId = null;
    private String buscaTitulo = null;
    private String buscaAutor = null;
    private String buscaISBN = null;

    public TelaLivros(int largura, int altura, Point posicao, int estado) throws PersistenciaException {
        UtilidadesTelas.configurarTela("Livros", this, largura, altura, posicao, estado);

        this.add(textoBusca, BorderLayout.SOUTH);
        textoBusca.setFont(new Font("Arial", Font.ITALIC, 12));
        textoBusca.setBorder(BorderFactory.createEmptyBorder(4, 15, 4, 15));

        this.add(painelConteudo, BorderLayout.CENTER);
        painelConteudo.add(painelMeio, BorderLayout.NORTH);
        painelConteudo.add(painelTabela, BorderLayout.CENTER);

        linha1Caixas.add(new JPanel(), BorderLayout.WEST);
        linha1Caixas.add(UtilidadesTelas.criarCaixa("Título", campoTitulo), BorderLayout.CENTER);
        linha1Caixas.add(new JPanel(), BorderLayout.EAST);

        linha2Caixas.add(new JPanel(), BorderLayout.WEST);
        linha2Caixas.add(UtilidadesTelas.criarCaixa("Autor", campoAutor), BorderLayout.CENTER);
        linha2DireitaCaixas.add(UtilidadesTelas.criarCaixa("ISBN", campoISBN));
        linha2DireitaCaixas.add(UtilidadesTelas.criarCaixa("Estoque", campoExemplares));
        linha2Caixas.add(linha2DireitaCaixas, BorderLayout.EAST);

        painelEsquerdaBotoes.add(botaoCadastrar);
        botaoCadastrar.addActionListener(this);
        painelEsquerdaBotoes.add(botaoLimpar);
        botaoLimpar.addActionListener(this);
        painelEsquerdaBotoes.add(botaoBuscar);
        botaoBuscar.addActionListener(this);

        painelEsquerdaBotoes.add(comboFiltro);
        comboFiltro.setBackground(Color.WHITE);
        comboFiltro.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    atualizarTabela();

                } catch (PersistenciaException ex) {
                    UtilidadesTelas.mensagemErro(
                            TelaLivros.this,
                            "Erro ao conectar com o banco de dados: " + ex.getMessage(),
                            "Erro de Conexão"
                    );
                }
            }
        });

        painelDireitaBotoes.add(botaoRelatorio);
        botaoRelatorio.addActionListener(this);
        painelBotoes.add(BorderLayout.WEST, painelEsquerdaBotoes);
        painelBotoes.add(BorderLayout.EAST, painelDireitaBotoes);

        painelMeio.add(linha1Caixas);
        painelMeio.add(linha2Caixas);
        painelMeio.add(painelBotoes);

        painelTabela.add(scroll);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15),
                BorderFactory.createLineBorder(Color.GRAY, 1)
        ));

        tabela.setFillsViewportHeight(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setRowSorter(ordenador);

        centralizado.setHorizontalAlignment(SwingConstants.CENTER);

        tabela.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(450);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(250);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(220);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(85);

        tabela.getColumnModel().getColumn(0).setMaxWidth(60);
        tabela.getColumnModel().getColumn(4).setMaxWidth(90);
        tabela.getColumnModel().getColumn(5).setMaxWidth(100);

        tabela.getColumnModel().getColumn(0).setCellRenderer(centralizado);
        tabela.getColumnModel().getColumn(4).setCellRenderer(centralizado);
        tabela.getColumnModel().getColumn(5).setCellRenderer(centralizado);

        tabela.setRowHeight(28);
        tabela.setIntercellSpacing(new Dimension(8, 1));
        atualizarTabela();

        itemEditar.addActionListener(this);
        itemRemover.addActionListener(this);
        itemListarEmprestimos.addActionListener(this);

        UtilidadesTelas.configurarMenuTabela(tabela, itemEditar, itemRemover, itemListarEmprestimos);
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource().getClass() == JMenuItem.class) {
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                return;
            }

            linha = tabela.convertRowIndexToModel(linha);

            int idLivro = (int) modeloTabela.getValueAt(linha, 0);

            if(e.getSource() == itemEditar) {
                editar(idLivro);

            } else if(e.getSource() == itemRemover) {
                if(UtilidadesTelas.confirmarAcao(this, "Tem certeza que deseja apagar o livro de ID " + idLivro + "?\nEsta ação é irreversível.", "Confirmar Exclusão")) {
                    try {
                        remover(idLivro);
                    } catch (PersistenciaException ex) {
                        if (ex.getMessage() != null && ex.getMessage().contains("FOREIGN KEY constraint failed")) {
                            UtilidadesTelas.mensagemAviso(
                                    this,
                                    "Este livro não pode ser removido porque está vinculado a um empréstimo registrado.",
                                    "Operação não permitida"
                            );
                        } else {
                            UtilidadesTelas.mensagemErro(
                                    this,
                                    "Erro ao conectar com o banco de dados: " + ex.getMessage(),
                                    "Erro de Conexão"
                            );
                        }
                    } catch (OperacaoInvalidaException ex) {
                        UtilidadesTelas.mensagemAviso(
                                this,
                                ex.getMessage(),
                                "Operação não permitida"
                        );
                    } catch (RegistroNaoEncontradoException ex) {
                        UtilidadesTelas.mensagemErro(
                                this,
                                ex.getMessage(),
                                "Registro Não Encontrado"
                        );
                    }
                }
            } else if(e.getSource() == itemListarEmprestimos) {
                listarEmprestimos(idLivro);
            }
        }

        try {
            if (e.getSource() == botaoCadastrar){
                try {
                    cadastrar(campoTitulo.getText(), campoAutor.getText(), campoISBN.getText() , (int) campoExemplares.getValue());

                } catch (OperacaoInvalidaException ex) {
                    UtilidadesTelas.mensagemAviso(
                            this,
                            ex.getMessage(),
                            "Operação não permitida"
                            );
                }

            } else if (e.getSource() == botaoLimpar) {
                campoTitulo.setText("");
                campoAutor.setText("");
                campoISBN.setText("");
                campoExemplares.setValue(0);

                comboFiltro.setSelectedIndex(0);

                tabela.clearSelection();

                textoBusca.setText(" ");
                buscaId = null;
                buscaTitulo = null;
                buscaAutor = null;
                buscaISBN = null;

                atualizarTabela();

            } else if (e.getSource() == botaoBuscar) {
                buscar();

            } else if (e.getSource() == botaoRelatorio) {
                salvarRelatorio();
            }

        } catch (PersistenciaException ex) {
            UtilidadesTelas.mensagemErro(
                    this,
                    "Erro ao conectar com o banco de dados: " + ex.getMessage(),
                    "Erro de Conexão"
            );
        }
    }

    private void atualizarTabela() throws PersistenciaException {
        ArrayList<Livro> lista = GerenciadorLivros.buscarLivros(buscaId, buscaTitulo, buscaAutor, buscaISBN, (FiltroLivros) comboFiltro.getSelectedItem());

        modeloTabela.setRowCount(0);
        for (Livro livro : lista) {
            modeloTabela.addRow(new Object[]{
                    livro.getId(),
                    livro.getTitulo(),
                    livro.getAutor(),
                    livro.getIsbn(),
                    livro.getTotalExemplares(),
                    livro.getExemplaresDisponiveis()
            });
        }
    }

    private void cadastrar(String titulo, String autor, String isbn, int totalExemplares) throws PersistenciaException, OperacaoInvalidaException {
        GerenciadorLivros.cadastrarLivro(titulo, autor, isbn, totalExemplares);
        UtilidadesTelas.mensagemInformacao(this, "O livro foi cadastrado com sucesso!", "SUCESSO");
        atualizarTabela();
    }

    private void remover(int id) throws PersistenciaException, RegistroNaoEncontradoException, OperacaoInvalidaException {
        GerenciadorLivros.removerLivro(id);
        UtilidadesTelas.mensagemInformacao(this, "O livro foi removido com sucesso!", "SUCESSO");
        atualizarTabela();
    }

    private void editar(int idLivro) {
        int linha = tabela.getSelectedRow();

        if (linha != -1) {
            linha = tabela.convertRowIndexToModel(linha);
            String titulo = modeloTabela.getValueAt(linha, 1).toString();
            String autor = modeloTabela.getValueAt(linha, 2).toString();
            String isbn = modeloTabela.getValueAt(linha, 3).toString();
            String estoque = modeloTabela.getValueAt(linha, 4).toString();

            JDialog popup = new JDialog(this, "Editando livro de ID " + idLivro, true);
            UtilidadesTelas.ajustarTamanho(popup, 500, 310, 420, 260);
            popup.setLocationRelativeTo(this);
            popup.setLayout(new BorderLayout(10, 10));

            JTextField campoTitulo = new JTextField(titulo);
            JTextField campoAutor = new JTextField(autor);
            JTextField campoISBN = new JTextField(isbn);
            SpinnerNumberModel modeloSpinner = new SpinnerNumberModel(Integer.parseInt(estoque), 0, 99999, 1);
            JSpinner campoEstoque = new JSpinner(modeloSpinner);

            JComponent caixaEstoque = UtilidadesTelas.criarCaixa("Estoque", campoEstoque);
            caixaEstoque.setPreferredSize(new Dimension(110, 0));

            JPanel linhaIsbnEstoque = new JPanel(new BorderLayout(10, 0));
            linhaIsbnEstoque.add(UtilidadesTelas.criarCaixa("ISBN", campoISBN), BorderLayout.CENTER);
            linhaIsbnEstoque.add(caixaEstoque, BorderLayout.EAST);

            JPanel campos = new JPanel(new GridLayout(3, 1, 0, 8));
            campos.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
            campos.add(UtilidadesTelas.criarCaixa("Título", campoTitulo));
            campos.add(UtilidadesTelas.criarCaixa("Autor", campoAutor));
            campos.add(linhaIsbnEstoque);

            JButton botaoSalvar = new JButton("Salvar");
            JButton botaoCancelar = new JButton("Cancelar");

            JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

            botoes.add(botaoSalvar);
            botoes.add(botaoCancelar);

            botaoCancelar.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    popup.dispose();
                }
            });

            botaoSalvar.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    try {
                        int novoEstoque = (Integer) campoEstoque.getValue();
                        GerenciadorLivros.editarLivro(idLivro, campoTitulo.getText(), campoAutor.getText(), campoISBN.getText(), novoEstoque);
                        atualizarTabela();
                        UtilidadesTelas.mensagemInformacao(popup, "Livro atualizado com sucesso!", "Sucesso");
                        popup.dispose();

                    } catch (PersistenciaException ex) {
                        UtilidadesTelas.mensagemErro(popup, "Erro ao atualizar: " + ex.getMessage(), "Erro");

                    } catch (RegistroNaoEncontradoException ex) {
                        UtilidadesTelas.mensagemErro(popup, ex.getMessage(), "Registro Não Encontrado");

                    } catch (OperacaoInvalidaException ex) {
                        UtilidadesTelas.mensagemAviso(popup, ex.getMessage(), "Operação Inválida");
                    }
                }
            });

            popup.add(campos, BorderLayout.CENTER);
            popup.add(botoes, BorderLayout.SOUTH);
            popup.setVisible(true);
        }
    }

    private void buscar() {
        JDialog popup = new JDialog(this, "Buscar Livros", true);
        UtilidadesTelas.ajustarTamanho(popup, 500, 380, 420, 320);
        popup.setLocationRelativeTo(this);
        popup.setLayout(new BorderLayout(10, 10));

        JTextField campoId = new JTextField(buscaId != null ? String.valueOf(buscaId) : "");
        JTextField campoTitulo = new JTextField(buscaTitulo);
        JTextField campoAutor = new JTextField(buscaAutor);
        JTextField campoISBN = new JTextField(buscaISBN);

        JPanel campos = new JPanel(new GridLayout(4, 1, 0, 8));
        campos.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        campos.add(UtilidadesTelas.criarCaixa("ID", campoId));
        campos.add(UtilidadesTelas.criarCaixa("Título", campoTitulo));
        campos.add(UtilidadesTelas.criarCaixa("Autor", campoAutor));
        campos.add(UtilidadesTelas.criarCaixa("ISBN", campoISBN));

        JButton botaoBuscar = new JButton("Buscar");
        JButton botaoCancelar = new JButton("Cancelar");

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        botoes.add(botaoBuscar);
        botoes.add(botaoCancelar);

        botaoCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                popup.dispose();
            }
        });

        botaoBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String textoId = campoId.getText().trim();
                    String textoTitulo = campoTitulo.getText().trim();
                    String textoAutor = campoAutor.getText().trim();
                    String textoISBN = campoISBN.getText().replace("-", "").replace(" ", "");

                    if (textoId.isEmpty() && textoTitulo.isEmpty() && textoAutor.isEmpty() && textoISBN.isEmpty()) {
                        UtilidadesTelas.mensagemAviso(
                                popup,
                                "Preencha pelo menos um campo para buscar",
                                "Operação Inválida"
                        );
                        return;
                    }

                    Integer id = null;
                    if (!textoId.isEmpty()) {
                        id = Integer.parseInt(textoId);
                        if (id < 1) {
                            throw new NumberFormatException();
                        }
                    }

                    String titulo = textoTitulo.isEmpty() ? null : textoTitulo;
                    String autor = textoAutor.isEmpty() ? null : textoAutor;
                    String isbn = textoISBN.isEmpty() ? null : textoISBN;

                    ArrayList<Livro> resultados = GerenciadorLivros.buscarLivros(id, titulo, autor, isbn, (FiltroLivros) comboFiltro.getSelectedItem());

                    if (resultados.isEmpty()) {
                        UtilidadesTelas.mensagemInformacao(popup, "Nenhum livro encontrado.", "Busca");
                    } else {
                        ArrayList<String> filtrosUsados = new ArrayList<>();
                        if (id != null) {
                            filtrosUsados.add("ID: \"" + id + "\"");
                        }
                        if (titulo != null) {
                            filtrosUsados.add("Título: \"" + titulo + "\"");
                        }
                        if (autor != null) {
                            filtrosUsados.add("Autor: \"" + autor + "\"");
                        }
                        if (isbn != null) {
                            filtrosUsados.add("ISBN: \"" + isbn + "\"");
                        }

                        textoBusca.setText("Filtrando livros por " + String.join(", ", filtrosUsados));
                        tabela.clearSelection();

                        buscaId = id;
                        buscaTitulo = textoTitulo;
                        buscaAutor = textoAutor;
                        buscaISBN = campoISBN.getText().trim();
                        atualizarTabela();

                        popup.dispose();
                    }

                } catch (NumberFormatException ex) {
                    UtilidadesTelas.mensagemAviso(
                            popup,
                            "O ID deve ser um número inteiro válido maior que zero.",
                            "Erro"
                    );

                } catch (PersistenciaException ex) {
                    UtilidadesTelas.mensagemErro(
                            popup,
                            "Erro ao buscar: " + ex.getMessage(),
                            "Erro"
                    );
                }
            }
        });

        popup.add(campos, BorderLayout.CENTER);
        popup.add(botoes, BorderLayout.SOUTH);
        popup.setVisible(true);
    }

    private void salvarRelatorio() throws PersistenciaException {
        JDialog popup = new JDialog(this, "Exportar CSV", true);
        UtilidadesTelas.ajustarTamanho(popup, 450, 260, 400, 230);
        popup.setLocationRelativeTo(this);
        popup.setLayout(new BorderLayout(10, 10));

        JPanel campos = new JPanel(new GridLayout(2, 1, 0, 5));
        campos.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        int qtdFiltro = modeloTabela.getRowCount();
        int qtdTotal = GerenciadorLivros.getQuantidadeTotal();

        JComboBox<String> comboSelecao = new JComboBox<>(new String[]{
                "Apenas o filtro atual (" + qtdFiltro + (qtdFiltro == 1 ? " livro)" : " livros)"),
                "Todos os livros cadastrados (" + qtdTotal + (qtdTotal == 1 ? " livro)" : " livros)")
        });

        JComboBox<String> comboSeparador = new JComboBox<>(new String[]{
                "Ponto e vírgula ( ; )",
                "Vírgula ( , )"
        });

        campos.add(UtilidadesTelas.criarCaixa("O que deseja exportar?", comboSelecao));
        campos.add(UtilidadesTelas.criarCaixa("Separador de colunas:", comboSeparador));

        JButton botaoExportar = new JButton("Exportar");
        JButton botaoCancelar = new JButton("Cancelar");

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        botoes.add(botaoExportar);
        botoes.add(botaoCancelar);

        botaoCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                popup.dispose();
            }
        });

        botaoExportar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    ArrayList<Livro> lista;

                    if (comboSelecao.getSelectedIndex() == 0) {
                        lista = GerenciadorLivros.buscarLivros(buscaId, buscaTitulo, buscaAutor, buscaISBN, (FiltroLivros) comboFiltro.getSelectedItem());

                    } else {
                        lista = GerenciadorLivros.buscarLivros(null, null, null, null, FiltroLivros.TODOS);

                    }

                    ArrayList<String[]> linhas = new ArrayList<>();

                    for (Livro livro : lista) {
                        linhas.add(new String[]{
                                String.valueOf(livro.getId()),
                                livro.getTitulo(),
                                livro.getAutor(),
                                livro.getIsbn(),
                                String.valueOf(livro.getTotalExemplares()),
                                String.valueOf(livro.getExemplaresDisponiveis())
                        });
                    }

                    Exportador.exportar(popup, colunas, linhas, comboSeparador.getSelectedIndex() == 0 ? ";" : ",");

                } catch (PersistenciaException ex) {
                    UtilidadesTelas.mensagemErro(
                            popup,
                            "Erro ao Exportar: " + ex.getMessage(),
                            "Erro"
                    );
                }
            }
        });

        popup.add(campos, BorderLayout.CENTER);
        popup.add(botoes, BorderLayout.SOUTH);
        popup.setVisible(true);
    }

    public void listarEmprestimos(int id) {
        try {
            ArrayList<Emprestimo> lista = new ArrayList<>();

            for(Emprestimo emprestimo : GerenciadorEmprestimos.getEmprestimos()) {
                if(emprestimo.getLivro().getId() == id) {
                    lista.add(emprestimo);
                }
            }

            if(lista.isEmpty()) {
                UtilidadesTelas.mensagemInformacao(
                        this,
                        "O Livro de id " + id + " não possui nenhum empréstimo cadastrado",
                        "Empréstimos do Livro"
                );
                return;
            }

            String[] colunasEmprestimos = {"ID", "Data", "Previsão", "Devolução", "Multa", "Situação"};
            DefaultTableModel modeloTabelaEmprestimos = new DefaultTableModel(colunasEmprestimos, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable tabelaEmprestimos = new JTable(modeloTabelaEmprestimos);
            JScrollPane scrollEmprestimos = new JScrollPane(tabelaEmprestimos);

            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            for(Emprestimo emprestimo : lista) {
                String situacao = emprestimo.estaAberto() ? (emprestimo.estaAtrasado() ? "Atrasado" : "Ativo") : (emprestimo.estaAtrasado() ? "Encerrado (com Atraso)" : "Encerrado");
                modeloTabelaEmprestimos.addRow(new Object[] {
                        emprestimo.getId(),
                        emprestimo.getDataEmprestimo().format(formato),
                        emprestimo.getDataPrevista().format(formato),
                        emprestimo.estaAberto() ? "-" : emprestimo.getDataDevolucao().format(formato),
                        String.format("R$ %.2f", emprestimo.calcMulta()),
                        situacao
                });
            }

            tabelaEmprestimos.setRowHeight(28);
            tabelaEmprestimos.setIntercellSpacing(new Dimension(8, 1));
            tabelaEmprestimos.setFillsViewportHeight(true);
            tabelaEmprestimos.setDefaultRenderer(Object.class, centralizado);

            tabelaEmprestimos.getColumnModel().getColumn(0).setPreferredWidth(45);
            tabelaEmprestimos.getColumnModel().getColumn(1).setPreferredWidth(95);
            tabelaEmprestimos.getColumnModel().getColumn(2).setPreferredWidth(95);
            tabelaEmprestimos.getColumnModel().getColumn(3).setPreferredWidth(95);
            tabelaEmprestimos.getColumnModel().getColumn(4).setPreferredWidth(80);
            tabelaEmprestimos.getColumnModel().getColumn(5).setPreferredWidth(150);


            JDialog popup = new JDialog(this, "Empréstimos do Livro de Id " + id, true);
            UtilidadesTelas.ajustarTamanho(popup, 690, 290, 620, 250);
            popup.setLocationRelativeTo(this);
            popup.setLayout(new BorderLayout(10, 10));

            JPanel campos = new JPanel(new BorderLayout(0, 10));
            campos.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

            JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
            JButton botaoFechar = new JButton("Fechar");
            botoes.add(botaoFechar);

            botaoFechar.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    popup.dispose();
                }
            });

            popup.add(campos, BorderLayout.CENTER);
            campos.add(scrollEmprestimos, BorderLayout.CENTER);
            campos.add(botoes, BorderLayout.SOUTH);
            popup.setVisible(true);

        } catch (PersistenciaException | RegistroNaoEncontradoException e) {
            UtilidadesTelas.mensagemErro(
                    this,
                    "Erro ao Listar Empréstimos: " + e.getMessage(),
                    "Erro"
            );
        }
    }
}