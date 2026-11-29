package telas;

import gerenciadores.FiltroLivros;
import gerenciadores.GerenciadorLivros;
import modelos.Livro;

import java.sql.SQLException;
import java.util.ArrayList;

import excecoes.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class TelaLivros extends JFrame implements ActionListener {
    JPanel linha1Caixas = new JPanel(new BorderLayout(5, 0));
    JPanel linha2Caixas = new JPanel(new BorderLayout(5, 0));
    JPanel linha2DireitaCaixas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
    JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
    JPanel painelMeio = new JPanel(new GridLayout(3, 1, 0, 5));
    JPanel painelTabela = new JPanel(new BorderLayout(15, 15));
    JPanel painelConteudo = new JPanel(new BorderLayout(0, 10));

    String[] colunas = {"ID", "Título", "Autor", "ISBN", "Estoque", "Disponíveis"};
    DefaultTableModel modeloTabela = new DefaultTableModel(colunas, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    DefaultTableCellRenderer centralizado = new DefaultTableCellRenderer();
    private final JTable tabela = new JTable(modeloTabela);
    JScrollPane scroll = new JScrollPane(tabela);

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

    private final JComboBox<FiltroLivros> comboFiltro = new JComboBox<>(FiltroLivros.values());

    private final JLabel textoBusca = new JLabel(" ");
    private Integer buscaId = null;
    private String buscaTitulo = null;
    private String buscaAutor = null;
    private String buscaISBN = null;


    public TelaLivros() throws SQLException {
        this(1150, 800, null, JFrame.NORMAL);
    }

    public TelaLivros(int largura, int altura, Point posicao, int estado) throws SQLException {
        Utilidades.configurarTela("Livros", this, largura, altura, posicao, estado);

        this.add(textoBusca, BorderLayout.SOUTH);
        textoBusca.setFont(new Font("Arial", Font.ITALIC, 12));
        textoBusca.setBorder(BorderFactory.createEmptyBorder(4, 15, 4, 15));

        this.add(painelConteudo, BorderLayout.CENTER);
        painelConteudo.add(painelMeio, BorderLayout.NORTH);
        painelConteudo.add(painelTabela, BorderLayout.CENTER);

        linha1Caixas.add(new JPanel(), BorderLayout.WEST);
        linha1Caixas.add(Utilidades.criarCaixa("Título", campoTitulo), BorderLayout.CENTER);
        linha1Caixas.add(new JPanel(), BorderLayout.EAST);

        linha2Caixas.add(new JPanel(), BorderLayout.WEST);
        linha2Caixas.add(Utilidades.criarCaixa("Autor", campoAutor), BorderLayout.CENTER);
        linha2DireitaCaixas.add(Utilidades.criarCaixa("ISBN", campoISBN));
        linha2DireitaCaixas.add(Utilidades.criarCaixa("Estoque", campoExemplares));
        linha2Caixas.add(linha2DireitaCaixas, BorderLayout.EAST);

        painelBotoes.add(botaoCadastrar);
        botaoCadastrar.addActionListener(this);
        painelBotoes.add(botaoLimpar);
        botaoLimpar.addActionListener(this);
        painelBotoes.add(botaoBuscar);
        botaoBuscar.addActionListener(this);

        painelBotoes.add(comboFiltro);
        comboFiltro.setBackground(Color.WHITE);
        comboFiltro.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    atualizarTabela();

                } catch (SQLException ex) {
                    Utilidades.mensagemErro(
                            TelaLivros.this,
                            "Erro ao conectar com o banco de dados: " + ex.getMessage(),
                            "Erro de Conexão"
                    );
                }
            }
        });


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

        Utilidades.configurarMenuTabela(tabela, itemEditar, itemRemover, itemListarEmprestimos);
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource().getClass() == JMenuItem.class) {
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                return;
            }

            int idLivro = (int) modeloTabela.getValueAt(linha, 0);

            if(e.getSource() == itemEditar) {
                editar(idLivro);

            } else if(e.getSource() == itemRemover) {
                if(Utilidades.confirmarAcao(this, "Tem certeza que deseja apagar o livro de ID " + idLivro + "?\nEsta ação é irreversível.", "Confirmar Exclusão")) {
                    try {
                        remover(idLivro);
                    } catch (SQLException ex) {
                        if (ex.getMessage() != null && ex.getMessage().contains("FOREIGN KEY constraint failed")) {
                            Utilidades.mensagemAviso(
                                    this,
                                    "Este livro não pode ser removido porque está vinculado a um empréstimo registrado.",
                                    "Operação não permitida"
                            );
                        } else {
                            Utilidades.mensagemErro(
                                    this,
                                    "Erro ao conectar com o banco de dados: " + ex.getMessage(),
                                    "Erro de Conexão"
                            );
                        }
                    } catch (OperacaoInvalidaException ex) {
                        Utilidades.mensagemAviso(
                                this,
                                ex.getMessage(),
                                "Operação não permitida"
                        );
                    } catch (RegistroNaoEncontradoException ex) {
                        Utilidades.mensagemErro(
                                this,
                                ex.getMessage(),
                                "Registro Não Encontrado"
                        );
                    }
                }
            } else if(e.getSource() == itemListarEmprestimos) {
                //todo: listar emrpestimos que tem o livro
                System.out.println("lista dos emprestimos do livro tal");

            }
        }

        if (e.getSource() == botaoCadastrar){
            try {
                cadastrar(campoTitulo.getText(), campoAutor.getText(), campoISBN.getText() , (int) campoExemplares.getValue());

            } catch (OperacaoInvalidaException ex) {
                Utilidades.mensagemAviso(
                        this,
                        ex.getMessage(),
                        "Operação não permitida"
                        );

            } catch (SQLException ex) {
                Utilidades.mensagemErro(
                        this,
                        "Erro ao conectar com o banco de dados: " + ex.getMessage(),
                        "Erro de Conexão"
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

            try {
                atualizarTabela();
            } catch (SQLException ex) {
                Utilidades.mensagemErro(
                        this,
                        "Erro ao conectar com o banco de dados: " + ex.getMessage(),
                        "Erro de Conexão"
                );
            }

        } else if (e.getSource() == botaoBuscar) {
            buscar();
        }
    }

    private void atualizarTabela() throws SQLException {
        ArrayList<Livro> lista = GerenciadorLivros.buscarLivros(
                buscaId, buscaTitulo, buscaAutor, buscaISBN, (FiltroLivros) comboFiltro.getSelectedItem()
        );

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

    private void cadastrar(String titulo, String autor, String isbn, int totalExemplares) throws SQLException, OperacaoInvalidaException {
        GerenciadorLivros.cadastrarLivro(titulo, autor, isbn, totalExemplares);
        Utilidades.mensagemInformacao(this, "O livro foi cadastrado com sucesso!", "SUCESSO");
        atualizarTabela();
    }

    private void remover(int id) throws SQLException, RegistroNaoEncontradoException, OperacaoInvalidaException {
        GerenciadorLivros.removerLivro(id);
        Utilidades.mensagemInformacao(this, "O livro foi removido com sucesso!", "SUCESSO");
        atualizarTabela();
    }

    private void editar(int idLivro) {
        int linha = tabela.getSelectedRow();

        if (linha != -1) {
            String titulo = modeloTabela.getValueAt(linha, 1).toString();
            String autor = modeloTabela.getValueAt(linha, 2).toString();
            String isbn = modeloTabela.getValueAt(linha, 3).toString();
            String estoque = modeloTabela.getValueAt(linha, 4).toString();

            JDialog popup = new JDialog(this, "Editando livro de ID " + idLivro, true);
            Utilidades.ajustarTamanho(popup, 500, 310, 420, 260);
            popup.setLocationRelativeTo(this);
            popup.setLayout(new BorderLayout(10, 10));

            JTextField campoTitulo = new JTextField(titulo);
            JTextField campoAutor = new JTextField(autor);
            JTextField campoISBN = new JTextField(isbn);
            SpinnerNumberModel modeloSpinner = new SpinnerNumberModel(Integer.parseInt(estoque), 0, 99999, 1);
            JSpinner campoEstoque = new JSpinner(modeloSpinner);

            JComponent caixaEstoque = Utilidades.criarCaixa("Estoque", campoEstoque);
            caixaEstoque.setPreferredSize(new Dimension(110, 0));

            JPanel linhaIsbnEstoque = new JPanel(new BorderLayout(10, 0));
            linhaIsbnEstoque.add(Utilidades.criarCaixa("ISBN", campoISBN), BorderLayout.CENTER);
            linhaIsbnEstoque.add(caixaEstoque, BorderLayout.EAST);

            JPanel campos = new JPanel(new GridLayout(3, 1, 0, 8));
            campos.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
            campos.add(Utilidades.criarCaixa("Título", campoTitulo));
            campos.add(Utilidades.criarCaixa("Autor", campoAutor));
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
                        Utilidades.mensagemInformacao(popup, "Livro atualizado com sucesso!", "Sucesso");
                        popup.dispose();

                    } catch (SQLException ex) {
                        Utilidades.mensagemErro(popup, "Erro ao atualizar: " + ex.getMessage(), "Erro");

                    } catch (RegistroNaoEncontradoException ex) {
                        Utilidades.mensagemErro(popup, ex.getMessage(), "Registro Não Encontrado");

                    } catch (OperacaoInvalidaException ex) {
                        Utilidades.mensagemAviso(popup, ex.getMessage(), "Operação Inválida");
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
        Utilidades.ajustarTamanho(popup, 500, 380, 420, 320);
        popup.setLocationRelativeTo(this);
        popup.setLayout(new BorderLayout(10, 10));

        JTextField campoId = new JTextField(buscaId != null ? String.valueOf(buscaId) : "");
        JTextField campoTitulo = new JTextField(buscaTitulo);
        JTextField campoAutor = new JTextField(buscaAutor);
        JTextField campoISBN = new JTextField(buscaISBN);

        JPanel campos = new JPanel(new GridLayout(4, 1, 0, 8));
        campos.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        campos.add(Utilidades.criarCaixa("ID", campoId));
        campos.add(Utilidades.criarCaixa("Título", campoTitulo));
        campos.add(Utilidades.criarCaixa("Autor", campoAutor));
        campos.add(Utilidades.criarCaixa("ISBN", campoISBN));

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
                        Utilidades.mensagemAviso(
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
                        Utilidades.mensagemInformacao(popup, "Nenhum livro encontrado.", "Busca");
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
                    Utilidades.mensagemAviso(
                            popup,
                            "O ID deve ser um número inteiro válido maior que zero.",
                            "Erro"
                    );

                } catch (SQLException ex) {
                    Utilidades.mensagemErro(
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
}