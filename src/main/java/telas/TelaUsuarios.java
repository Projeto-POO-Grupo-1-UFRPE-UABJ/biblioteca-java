package telas;

import excecoes.*;
import gerenciadores.*;
import modelos.*;
import utilitarios.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;

public class TelaUsuarios extends JFrame implements ActionListener {

    private final String[] colunas = {"ID", "Nome", "Matrícula", "Tipo", "Empréstimos", "Multa Pendente"};
    DefaultTableModel modeloTabela = new DefaultTableModel(colunas, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    JTable tabela = new JTable(modeloTabela);
    JScrollPane scroll = new JScrollPane(tabela);

    private final JTextField campoNome = new JTextField(45);
    private final JTextField campoMatricula = new JTextField(20);
    private final JComboBox<String> comboTipo = new JComboBox<>(new String[]{"-", "Aluno", "Professor"});
    private final JButton botaoCadastrar = new JButton("Cadastrar");
    private final JButton botaoLimpar = new JButton("Limpar");
    private final JButton botaoBuscar = new JButton("Buscar");
    private final JButton botaoRelatorio = new JButton("Exportar CSV");
    private final JComboBox<FiltroUsuarios> comboFiltro = new JComboBox<>(FiltroUsuarios.values());
    private final JMenuItem itemEditar = new JMenuItem("Editar");
    private final JMenuItem itemRemover = new JMenuItem("Remover");
    private final JMenuItem itemListarEmprestimos = new JMenuItem("Listar Empréstimos");
    private final JMenuItem itemQuitarMulta = new JMenuItem("Quitar Multa");
    private boolean buscaAtiva = false;
    private Integer buscaId = null;
    private String buscaNome = "";
    private String buscaMatricula = "";
    private String buscaTipo = "Todos";

    public TelaUsuarios(int largura, int altura, Point posicao, int estado) throws PersistenciaException {
        UtilidadesTelas.configurarTela("Usuários", this, largura, altura, posicao, estado);

        JPanel linha1 = new JPanel(new BorderLayout(5, 0)), linha1Dir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        JPanel painelBotoes = new JPanel(new BorderLayout(15, 5));
        JPanel painelEsquerdaBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        JPanel painelDireitaBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        JPanel painelMeio = new JPanel(new GridLayout(3, 1, 0, 5)), painelConteudo = new JPanel(new BorderLayout(0, 10));

        add(painelConteudo, BorderLayout.CENTER);
        painelConteudo.add(painelMeio, BorderLayout.NORTH);
        painelConteudo.add(scroll, BorderLayout.CENTER);

        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15),
                BorderFactory.createLineBorder(Color.GRAY, 1)
        ));

        linha1.add(new JPanel(), BorderLayout.WEST);
        linha1.add(UtilidadesTelas.criarCaixa("Nome", campoNome), BorderLayout.CENTER);
        linha1Dir.add(UtilidadesTelas.criarCaixa("Matrícula", campoMatricula));
        linha1.add(linha1Dir, BorderLayout.EAST);

        comboTipo.setPreferredSize(new Dimension(200, 26));
        comboTipo.setBackground(Color.WHITE);
        linha2.add(UtilidadesTelas.criarCaixa("Tipo", comboTipo));

        for (JButton b : new JButton[]{botaoCadastrar, botaoLimpar, botaoBuscar}) {
            painelEsquerdaBotoes.add(b);
            b.addActionListener(this);
        }
        painelEsquerdaBotoes.add(comboFiltro);
        comboFiltro.addActionListener(this);
        comboFiltro.setBackground(Color.WHITE);

        painelDireitaBotoes.add(botaoRelatorio);
        botaoRelatorio.addActionListener(this);

        painelBotoes.add(painelEsquerdaBotoes, BorderLayout.WEST);
        painelBotoes.add(painelDireitaBotoes, BorderLayout.EAST);

        painelMeio.add(linha1); painelMeio.add(linha2); painelMeio.add(painelBotoes);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setRowHeight(28);
        tabela.setIntercellSpacing(new Dimension(8, 1));

        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        int[] larguras = {45, 380, 200, 130, 105, 135};
        for (int i = 0; i < larguras.length; i++) tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);
        tabela.getColumnModel().getColumn(3).setMaxWidth(160);
        tabela.getColumnModel().getColumn(4).setMaxWidth(120);
        tabela.getColumnModel().getColumn(5).setMaxWidth(150);
        for (int col : new int[]{0, 2, 3, 4, 5}) tabela.getColumnModel().getColumn(col).setCellRenderer(centro);

        atualizarTabela(GerenciadorUsuarios.getUsuarios());

        for (JMenuItem item : new JMenuItem[]{ itemEditar, itemQuitarMulta, itemRemover, itemListarEmprestimos}) item.addActionListener(this);
        UtilidadesTelas.configurarMenuTabela(tabela, itemEditar, itemQuitarMulta, itemRemover, itemListarEmprestimos);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src instanceof JMenuItem) {
            int linha = tabela.getSelectedRow();
            if (linha == -1) return;
            int id = (int) modeloTabela.getValueAt(linha, 0);
            if (src == itemEditar) editar(id, linha);
            else if (src == itemRemover && UtilidadesTelas.confirmarAcao(this, "Tem certeza que deseja apagar o usuário de ID " + id + "?", "Confirmar Exclusão")) remover(id);
            else if (src == itemListarEmprestimos) listarEmprestimos(id);
            else if (src == itemQuitarMulta) quitarMulta(id);
            return;
        }
        if (src == botaoCadastrar) cadastrar();
        else if (src == botaoBuscar) buscar();
        else if (src == botaoLimpar) {
            campoNome.setText(""); campoMatricula.setText(""); comboTipo.setSelectedIndex(0);
            if (buscaAtiva) {
                buscaAtiva = false;
                buscaId = null;
                buscaNome = "";
                buscaMatricula = "";
                buscaTipo = "Todos";
                aplicarFiltro();
            }
        } else if (src == comboFiltro) {
            buscaAtiva = false;
            buscaId = null;
            buscaNome = "";
            buscaMatricula = "";
            buscaTipo = "Todos";
            aplicarFiltro();
        } else if (src == botaoRelatorio) {
            try {
                salvarRelatorio();
            } catch (PersistenciaException ex) {
                UtilidadesTelas.mensagemErro(this, "Erro ao carregar usuários: " + ex.getMessage(), "Erro de Conexão");
            }
        }
    }

    private void atualizarTabela(ArrayList<Usuario> lista) {
        modeloTabela.setRowCount(0);
        for (Usuario u : lista) {
            modeloTabela.addRow(new Object[]{
                    u.getId(), u.getNome(), u.getMatricula(), u.getTipo(),
                    u.getLimite() + "/" + u.getLimiteMaximo(),
                    String.format("R$ %.2f", u.getMultaPendente())
            });
        }
    }

    private void aplicarFiltro() {
        try {
            if (buscaAtiva) {
                atualizarTabela(GerenciadorUsuarios.buscarUsuarios(buscaId, buscaNome, buscaMatricula, buscaTipo));
            } else {
                atualizarTabela(GerenciadorUsuarios.filtrarUsuarios(null, (FiltroUsuarios) comboFiltro.getSelectedItem()));
            }
        } catch (PersistenciaException ex) {
            UtilidadesTelas.mensagemErro(this, "Erro ao listar usuários: " + ex.getMessage(), "Erro de Conexão");
        }
    }

    private void cadastrar() {
        String nome = campoNome.getText().trim(), mat = campoMatricula.getText().trim(), tipo = (String) comboTipo.getSelectedItem();
        try {
            GerenciadorUsuarios.cadastrarUsuario(nome, mat, tipo);
            campoNome.setText(""); campoMatricula.setText(""); comboTipo.setSelectedIndex(0);
            buscaAtiva = false;
            buscaId = null;
            buscaNome = "";
            buscaMatricula = "";
            buscaTipo = "Todos";
            aplicarFiltro();
            UtilidadesTelas.mensagemInformacao(this, "Usuário cadastrado com sucesso!", "Sucesso");
        } catch (OperacaoInvalidaException ex) {
            UtilidadesTelas.mensagemAviso(this, ex.getMessage(), "Operação não permitida");
        } catch (PersistenciaException ex) {
            UtilidadesTelas.mensagemErro(this, "Erro ao cadastrar usuário: " + ex.getMessage(), "Erro");
        }
    }

    private void remover(int id) {
        try {
            GerenciadorUsuarios.removerUsuario(id);
            aplicarFiltro();
            UtilidadesTelas.mensagemInformacao(this, "O usuário foi removido com sucesso!", "Sucesso");
        } catch (OperacaoInvalidaException ex) {
            UtilidadesTelas.mensagemAviso(this, ex.getMessage(), "Operação não permitida");
        } catch (RegistroNaoEncontradoException ex) {
            UtilidadesTelas.mensagemAviso(this, ex.getMessage(), "Usuário não encontrado");
            aplicarFiltro();
        } catch (PersistenciaException ex) {
            UtilidadesTelas.mensagemErro(this, "Erro ao conectar com o banco: " + ex.getMessage(), "Erro de Conexão");
        }
    }

    private void editar(int id, int linha) {
        JDialog popup = criarDialogo("Editando usuário de ID " + id, 460, 320, 400, 280);
        JTextField cNome = new JTextField(modeloTabela.getValueAt(linha, 1).toString()), cMat = new JTextField(modeloTabela.getValueAt(linha, 2).toString());
        JComboBox<String> cTipo = new JComboBox<>(new String[]{"Aluno", "Professor"});
        cTipo.setSelectedItem(modeloTabela.getValueAt(linha, 3).toString());
        cTipo.setEnabled(false);

        JButton bSalvar = new JButton("Salvar"), bCancelar = new JButton("Cancelar");
        bCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ev) {
                popup.dispose();
            }
        });
        bSalvar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ev) {
                String n = cNome.getText().trim(), m = cMat.getText().trim();
                try {
                    GerenciadorUsuarios.editarUsuario(id, n, m);
                    aplicarFiltro();
                    popup.dispose();
                    UtilidadesTelas.mensagemInformacao(TelaUsuarios.this, "Usuário atualizado com sucesso!", "Sucesso");
                } catch (OperacaoInvalidaException ex) {
                    UtilidadesTelas.mensagemAviso(TelaUsuarios.this, ex.getMessage(), "Operação não permitida");
                } catch (PersistenciaException ex) {
                    UtilidadesTelas.mensagemErro(TelaUsuarios.this, "Erro ao atualizar: " + ex.getMessage(), "Erro");
                } catch (RegistroNaoEncontradoException ex) {
                    UtilidadesTelas.mensagemErro(TelaUsuarios.this, ex.getMessage(), "Erro");
                    popup.dispose();
                    aplicarFiltro();
                }
            }
        });
        exibirDialogo(popup, criarPainelCampos(UtilidadesTelas.criarCaixa("Nome", cNome), UtilidadesTelas.criarCaixa("Matrícula", cMat), UtilidadesTelas.criarCaixa("Tipo", cTipo)), bSalvar, bCancelar);
    }

    private void buscar() {
        JDialog popup = criarDialogo("Buscar Usuários", 460, 370, 400, 330);
        JTextField cId = new JTextField(buscaId != null ? String.valueOf(buscaId) : "");
        JTextField cNome = new JTextField(buscaNome);
        JTextField cMat = new JTextField(buscaMatricula);
        JComboBox<String> cTipo = new JComboBox<>(new String[]{"Todos", "Aluno", "Professor"});
        cTipo.setSelectedItem(buscaTipo);
        cTipo.setBackground(Color.white);

        JButton bBuscar = new JButton("Buscar"), bCancelar = new JButton("Cancelar");
        bCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ev) {
                popup.dispose();
            }
        });
        bBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ev) {
                try {
                    Integer idF = Validador.validarIdOpcional(cId.getText(), "ID");
                    String nomeB = Validador.validarNomePessoaOpcional(cNome.getText(), "Nome");
                    String matB = Validador.validarMatriculaBusca(cMat.getText());
                    String tipoB = (String) cTipo.getSelectedItem();

                    if (idF == null && nomeB == null && matB == null && "Todos".equals(tipoB)) {
                        UtilidadesTelas.mensagemAviso(popup, "Preencha pelo menos um campo ou selecione um tipo para buscar.", "Operação Inválida");
                        return;
                    }

                    ArrayList<Usuario> achados = GerenciadorUsuarios.buscarUsuarios(idF, nomeB, matB, tipoB);
                    if (achados.isEmpty()) {
                        UtilidadesTelas.mensagemInformacao(popup, "Nenhum usuário encontrado.", "Busca");
                        return;
                    }
                    buscaId = idF;
                    buscaNome = nomeB == null ? "" : nomeB;
                    buscaMatricula = matB == null ? "" : matB;
                    buscaTipo = tipoB;
                    buscaAtiva = true;
                    atualizarTabela(achados);
                    tabela.setRowSelectionInterval(0, 0);
                    popup.dispose();
                } catch (OperacaoInvalidaException ex) {
                    UtilidadesTelas.mensagemAviso(popup, ex.getMessage(), "Entrada Inválida");
                } catch (PersistenciaException ex) {
                    UtilidadesTelas.mensagemErro(popup, "Erro ao buscar usuários: " + ex.getMessage(), "Erro de Conexão");
                }
            }
        });
        exibirDialogo(popup, criarPainelCampos(UtilidadesTelas.criarCaixa("ID", cId), UtilidadesTelas.criarCaixa("Nome", cNome), UtilidadesTelas.criarCaixa("Matrícula", cMat), UtilidadesTelas.criarCaixa("Tipo", cTipo)), bBuscar, bCancelar);
    }

    private void listarEmprestimos(int idUsuario) {
        try {
            ArrayList<Emprestimo> lista = new ArrayList<>();
            for (Emprestimo emp : GerenciadorEmprestimos.getEmprestimos()) {
                if (emp.getUsuario().getId() == idUsuario) {
                    lista.add(emp);
                }
            }

            if (lista.isEmpty()) {
                UtilidadesTelas.mensagemInformacao(this, "Este usuário não possui empréstimos.", "Empréstimos - ID " + idUsuario);
                return;
            }

            String[] colunasEmp = {"ID", "Livro", "Empréstimo", "Previsão", "Devolução", "Multa", "Situação"};
            DefaultTableModel mod = new DefaultTableModel(colunasEmp, 0) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };

            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            for (Emprestimo e : lista) {
                String sit = e.estaAberto()
                        ? (e.estaAtrasado() ? "Atrasado" : "Ativo")
                        : (e.estaAtrasado() ? "Encerrado (com Atraso)" : "Encerrado");

                mod.addRow(new Object[]{
                        e.getId(),
                        e.getLivro().getTitulo(),
                        e.getDataEmprestimo().format(formato),
                        e.getDataPrevista().format(formato),
                        e.estaAberto() ? "-" : e.getDataDevolucao().format(formato),
                        String.format("R$ %.2f", e.calcMulta()),
                        sit
                });
            }

            JTable tab = new JTable(mod);
            tab.setRowHeight(28);
            tab.setIntercellSpacing(new Dimension(8, 1));
            tab.setFillsViewportHeight(true);
            tab.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            tab.getTableHeader().setReorderingAllowed(false);

            tab.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionada, boolean foco, int linha, int coluna) {
                    super.getTableCellRendererComponent(t, valor, selecionada, foco, linha, coluna);
                    setHorizontalAlignment(coluna == 1 ? SwingConstants.LEFT : SwingConstants.CENTER);
                    return this;
                }
            });

            int[] largurasEmp = {45, 220, 95, 95, 95, 80, 150};
            for (int i = 0; i < largurasEmp.length; i++) {
                tab.getColumnModel().getColumn(i).setPreferredWidth(largurasEmp[i]);
            }
            tab.getColumnModel().getColumn(0).setMaxWidth(60);

            JScrollPane scrollEmp = new JScrollPane(tab);
            JPanel painelTabela = new JPanel(new BorderLayout());
            painelTabela.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));
            painelTabela.add(scrollEmp, BorderLayout.CENTER);

            JDialog popup = criarDialogo("Empréstimos do Usuário de ID " + idUsuario, 830, 310, 720, 260);
            JButton bFechar = new JButton("Fechar");
            bFechar.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent ev) {
                    popup.dispose();
                }
            });

            exibirDialogo(popup, painelTabela, bFechar);
        } catch (PersistenciaException | RegistroNaoEncontradoException ex) {
            UtilidadesTelas.mensagemErro(this, "Erro ao carregar empréstimos: " + ex.getMessage(), "Erro");
        }
    }

    private JDialog criarDialogo(String titulo, int w, int h, int minW, int minH) {
        JDialog d = new JDialog(this, titulo, true);
        UtilidadesTelas.ajustarTamanho(d, w, h, minW, minH); d.setLocationRelativeTo(this); d.setLayout(new BorderLayout(10, 10));
        return d;
    }

    private JPanel criarPainelCampos(JComponent... comps) {
        JPanel p = new JPanel(new GridLayout(comps.length, 1, 0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        for (JComponent c : comps) p.add(c);
        return p;
    }

    private void exibirDialogo(JDialog d, Component centro, JButton... botoes) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        for (JButton b : botoes) p.add(b);
        d.add(centro, BorderLayout.CENTER); d.add(p, BorderLayout.SOUTH); d.setVisible(true);
    }

    private void salvarRelatorio() throws PersistenciaException {
        JDialog popup = new JDialog(this, "Exportar CSV", true);
        UtilidadesTelas.ajustarTamanho(popup, 450, 260, 400, 230);
        popup.setLocationRelativeTo(this);
        popup.setLayout(new BorderLayout(10, 10));

        JPanel campos = new JPanel(new GridLayout(2, 1, 0, 5));
        campos.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        int qtdFiltro = modeloTabela.getRowCount();
        int qtdTotal = GerenciadorUsuarios.getUsuarios().size();

        JComboBox<String> comboSelecao = new JComboBox<>(new String[]{
                "Apenas o filtro atual (" + qtdFiltro + (qtdFiltro == 1 ? " usuário)" : " usuários)"),
                "Todos os usuários cadastrados (" + qtdTotal + (qtdTotal == 1 ? " usuário)" : " usuários)")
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
                    ArrayList<String[]> linhas = new ArrayList<>();

                    if (comboSelecao.getSelectedIndex() == 0) {
                        for (int i = 0; i < modeloTabela.getRowCount(); i++) {
                            String[] emp = String.valueOf(modeloTabela.getValueAt(i, 4)).split("/");
                            linhas.add(new String[]{
                                    String.valueOf(modeloTabela.getValueAt(i, 0)),
                                    String.valueOf(modeloTabela.getValueAt(i, 1)),
                                    String.valueOf(modeloTabela.getValueAt(i, 2)),
                                    String.valueOf(modeloTabela.getValueAt(i, 3)),
                                    emp[0],
                                    emp[1],
                                    String.valueOf(modeloTabela.getValueAt(i, 5))
                            });
                        }
                    } else {
                        for (Usuario u : GerenciadorUsuarios.getUsuarios()) {
                            linhas.add(new String[]{
                                    String.valueOf(u.getId()),
                                    u.getNome(),
                                    u.getMatricula(),
                                    u.getTipo(),
                                    String.valueOf(u.getLimite()),
                                    String.valueOf(u.getLimiteMaximo()),
                                    String.format("R$ %.2f", u.getMultaPendente())
                            });
                        }
                    }

                    String[] colunasCsv = {"ID", "Nome", "Matrícula", "Tipo", "Empréstimos Ativos", "Limite", "Multa Pendente"};
                    Exportador.exportar(popup, colunasCsv, linhas, comboSeparador.getSelectedIndex() == 0 ? ";" : ",");

                } catch (PersistenciaException ex) {
                    UtilidadesTelas.mensagemErro(popup, "Erro ao Exportar: " + ex.getMessage(), "Erro");
                }
            }
        });

        popup.add(campos, BorderLayout.CENTER);
        popup.add(botoes, BorderLayout.SOUTH);
        popup.setVisible(true);
    }

    private void quitarMulta(int id) {
        try {
            Usuario usuario = GerenciadorUsuarios.buscarUsuario(id);

            if (!usuario.temMulta()) {
                UtilidadesTelas.mensagemAviso(this, "Este usuário não possui multa pendente.", "Operação Inválida");
                return;
            }

            String mensagem = String.format(
                    "Confirmar o pagamento da multa de R$ %.2f do usuário %s (ID %d)?",
                    usuario.getMultaPendente(), usuario.getNome(), id
            );

            if (!UtilidadesTelas.confirmarAcao(this, mensagem, "Quitar Multa")) {
                return;
            }

            GerenciadorUsuarios.quitarMulta(id);
            aplicarFiltro();
            UtilidadesTelas.mensagemInformacao(this, "Multa quitada com sucesso!", "Sucesso");
        } catch (OperacaoInvalidaException ex) {
            UtilidadesTelas.mensagemAviso(this, ex.getMessage(), "Operação não permitida");
        } catch (RegistroNaoEncontradoException ex) {
            UtilidadesTelas.mensagemErro(this, ex.getMessage(), "Usuário não encontrado");
            aplicarFiltro();
        } catch (PersistenciaException ex) {
            UtilidadesTelas.mensagemErro(this, "Erro ao quitar multa: " + ex.getMessage(), "Erro");
        }
    }
}