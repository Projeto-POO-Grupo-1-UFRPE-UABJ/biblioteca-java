package telas;

import excecoes.*;
import gerenciadores.GerenciadorUsuarios;
import modelos.Usuario;
import utilitarios.UtilidadesTelas;
import utilitarios.Validador;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class SeletorUsuario extends JDialog implements ActionListener {

    private Usuario usuarioSelecionado = null;
    private Integer buscaId = null;
    private String buscaNome = null;
    private String buscaMatricula = null;
    private String buscaTipo = "Todos";

    private final String[] colunas = {"ID", "Nome", "Matrícula", "Tipo", "Empréstimos", "Multa Pendente"};
    private final DefaultTableModel modeloTabela = new DefaultTableModel(colunas, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);

    private final JLabel textoFiltro = new JLabel(" ");
    private final JButton botaoBuscar = new JButton("Buscar");
    private final JButton botaoLimpar = new JButton("Limpar");
    private final JButton botaoSelecionar = new JButton("Selecionar");
    private final JButton botaoCancelar = new JButton("Cancelar");

    public SeletorUsuario(JFrame pai) throws PersistenciaException {
        super(pai, "Selecionar Usuário", true);
        UtilidadesTelas.ajustarTamanho(this, 880, 480, 740, 380);
        this.setLocationRelativeTo(pai);
        this.setLayout(new BorderLayout(10, 10));

        tabela.setRowHeight(28);
        tabela.setIntercellSpacing(new Dimension(8, 1));
        tabela.setFillsViewportHeight(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);

        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int lin, int col) {
                super.getTableCellRendererComponent(t, valor, sel, foco, lin, col);
                setHorizontalAlignment(col == 1 ? SwingConstants.LEFT : SwingConstants.CENTER);
                return this;
            }
        });

        int[] larguras = {45, 320, 160, 110, 100, 120};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);

        textoFiltro.setFont(new Font("Arial", Font.ITALIC, 12));
        textoFiltro.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        preencherTabela(GerenciadorUsuarios.getUsuarios());

        JPanel centro = new JPanel(new BorderLayout(0, 6));
        centro.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);
        centro.add(textoFiltro, BorderLayout.SOUTH);

        JPanel esq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        esq.add(botaoBuscar);
        esq.add(botaoLimpar);

        JPanel dir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        dir.add(botaoSelecionar);
        dir.add(botaoCancelar);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(esq, BorderLayout.WEST);
        rodape.add(dir, BorderLayout.EAST);

        botaoBuscar.addActionListener(this);
        botaoLimpar.addActionListener(this);
        botaoSelecionar.addActionListener(this);
        botaoCancelar.addActionListener(this);

        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() != -1) {
                    selecionar();
                }
            }
        });

        this.add(centro, BorderLayout.CENTER);
        this.add(rodape, BorderLayout.SOUTH);
    }

    public Usuario getUsuarioSelecionado() {
        return usuarioSelecionado;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origem = e.getSource();

        if (origem == botaoBuscar) {
            buscar();
        } else if (origem == botaoLimpar) {
            limpar();
        } else if (origem == botaoSelecionar) {
            selecionar();
        } else if (origem == botaoCancelar) {
            this.dispose();
        }
    }

    private void preencherTabela(ArrayList<Usuario> lista) {
        modeloTabela.setRowCount(0);
        for (Usuario u : lista) {
            modeloTabela.addRow(new Object[]{
                    u.getId(),
                    u.getNome(),
                    u.getMatricula(),
                    u.getTipo(),
                    u.getLimite() + "/" + u.getLimiteMaximo(),
                    String.format("R$ %.2f", u.getMultaPendente())
            });
        }
    }

    private void limpar() {
        try {
            buscaId = null;
            buscaNome = null;
            buscaMatricula = null;
            buscaTipo = "Todos";
            preencherTabela(GerenciadorUsuarios.getUsuarios());
            textoFiltro.setText(" ");
            tabela.clearSelection();
        } catch (PersistenciaException ex) {
            UtilidadesTelas.mensagemErro(this, "Erro ao listar usuários: " + ex.getMessage(), "Erro");
        }
    }

    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            UtilidadesTelas.mensagemAviso(this, "Selecione um usuário na tabela.", "Nenhum usuário selecionado");
            return;
        }

        int id = (int) modeloTabela.getValueAt(linha, 0);
        try {
            usuarioSelecionado = GerenciadorUsuarios.buscarUsuario(id);
            this.dispose();
        } catch (RegistroNaoEncontradoException | PersistenciaException ex) {
            UtilidadesTelas.mensagemErro(this, ex.getMessage(), "Erro");
        }
    }

    private void buscar() {
        JDialog popupBusca = new JDialog(this, "Buscar Usuários", true);
        UtilidadesTelas.ajustarTamanho(popupBusca, 460, 370, 400, 330);
        popupBusca.setLocationRelativeTo(this);
        popupBusca.setLayout(new BorderLayout(10, 10));

        JTextField cId = new JTextField(buscaId != null ? String.valueOf(buscaId) : "");
        JTextField cNome = new JTextField(buscaNome);
        JTextField cMat = new JTextField(buscaMatricula);
        JComboBox<String> cTipo = new JComboBox<>(new String[]{"Todos", "Aluno", "Professor"});
        cTipo.setSelectedItem(buscaTipo);
        cTipo.setBackground(Color.white);

        JPanel campos = new JPanel(new GridLayout(4, 1, 0, 8));
        campos.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        campos.add(UtilidadesTelas.criarCaixa("ID", cId));
        campos.add(UtilidadesTelas.criarCaixa("Nome", cNome));
        campos.add(UtilidadesTelas.criarCaixa("Matrícula", cMat));
        campos.add(UtilidadesTelas.criarCaixa("Tipo", cTipo));

        JButton btnOk = new JButton("Buscar");
        JButton btnCanc = new JButton("Cancelar");
        JPanel botoesBusca = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        botoesBusca.add(btnOk);
        botoesBusca.add(btnCanc);

        btnCanc.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ev) {
                popupBusca.dispose();
            }
        });

        btnOk.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ev) {
                try {
                    Integer idF = Validador.validarIdOpcional(cId.getText(), "ID");
                    String nomeB = Validador.validarNomePessoaOpcional(cNome.getText(), "Nome");
                    String matB = Validador.validarMatriculaBusca(cMat.getText());
                    String tipoB = (String) cTipo.getSelectedItem();

                    if (idF == null && nomeB == null && matB == null && "Todos".equals(tipoB)) {
                        UtilidadesTelas.mensagemAviso(popupBusca, "Preencha pelo menos um campo ou selecione um tipo para buscar.", "Operação Inválida");
                        return;
                    }

                    ArrayList<Usuario> achados = GerenciadorUsuarios.buscarUsuarios(idF, nomeB, matB, tipoB);
                    if (achados.isEmpty()) {
                        UtilidadesTelas.mensagemInformacao(popupBusca, "Nenhum usuário encontrado.", "Busca");
                        return;
                    }
                    buscaId = idF;
                    buscaNome = nomeB;
                    buscaMatricula = matB;
                    buscaTipo = tipoB;
                    preencherTabela(achados);
                    tabela.setRowSelectionInterval(0, 0);
                    textoFiltro.setText("Mostrando " + achados.size() + " resultado(s) da busca (clique em Limpar para ver todos).");
                    popupBusca.dispose();
                } catch (OperacaoInvalidaException ex) {
                    UtilidadesTelas.mensagemAviso(popupBusca, ex.getMessage(), "Entrada Inválida");
                } catch (PersistenciaException ex) {
                    UtilidadesTelas.mensagemErro(popupBusca, "Erro ao buscar usuários: " + ex.getMessage(), "Erro");
                }
            }
        });

        popupBusca.add(campos, BorderLayout.CENTER);
        popupBusca.add(botoesBusca, BorderLayout.SOUTH);
        popupBusca.setVisible(true);
    }
}