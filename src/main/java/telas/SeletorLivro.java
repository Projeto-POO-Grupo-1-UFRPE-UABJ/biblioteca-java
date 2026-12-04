package telas;

import excecoes.*;
import gerenciadores.GerenciadorLivros;
import modelos.Livro;
import utilitarios.UtilidadesTelas;
import utilitarios.Validador;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class SeletorLivro extends JDialog implements ActionListener {

    private Livro livroSelecionado = null;
    private Integer buscaId = null;
    private String buscaTitulo = null;
    private String buscaAutor = null;
    private String buscaISBN = null;

    private final String[] colunas = {"ID", "Título", "Autor", "ISBN", "Estoque", "Disponíveis"};
    private final DefaultTableModel modeloTabela = new DefaultTableModel(colunas, 0) {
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
    private final JTable tabela = new JTable(modeloTabela);

    private final JLabel textoFiltro = new JLabel(" ");
    private final JButton botaoBuscar = new JButton("Buscar");
    private final JButton botaoLimpar = new JButton("Limpar");
    private final JButton botaoSelecionar = new JButton("Selecionar");
    private final JButton botaoCancelar = new JButton("Cancelar");

    public SeletorLivro(JFrame pai) throws PersistenciaException {
        super(pai, "Selecionar Livro", true);
        UtilidadesTelas.ajustarTamanho(this, 900, 480, 740, 380);
        this.setLocationRelativeTo(pai);
        this.setLayout(new BorderLayout(10, 10));

        tabela.setRowHeight(28);
        tabela.setIntercellSpacing(new Dimension(8, 1));
        tabela.setFillsViewportHeight(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setRowSorter(new TableRowSorter<>(modeloTabela));

        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int lin, int col) {
                super.getTableCellRendererComponent(t, valor, sel, foco, lin, col);
                setHorizontalAlignment((col == 1 || col == 2) ? SwingConstants.LEFT : SwingConstants.CENTER);
                return this;
            }
        });

        DefaultTableCellRenderer centroInt = new DefaultTableCellRenderer();
        centroInt.setHorizontalAlignment(SwingConstants.CENTER);
        tabela.getColumnModel().getColumn(0).setCellRenderer(centroInt);
        tabela.getColumnModel().getColumn(4).setCellRenderer(centroInt);
        tabela.getColumnModel().getColumn(5).setCellRenderer(centroInt);

        int[] larguras = {45, 340, 200, 150, 75, 85};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);

        textoFiltro.setFont(new Font("Arial", Font.ITALIC, 12));
        textoFiltro.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        preencherTabela(GerenciadorLivros.getLivros());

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

    public Livro getLivroSelecionado() {
        return livroSelecionado;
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

    private void preencherTabela(ArrayList<Livro> lista) {
        modeloTabela.setRowCount(0);
        for (Livro l : lista) {
            modeloTabela.addRow(new Object[]{
                    l.getId(),
                    l.getTitulo(),
                    l.getAutor(),
                    l.getIsbn(),
                    l.getTotalExemplares(),
                    l.getExemplaresDisponiveis()
            });
        }
    }

    private void limpar() {
        try {
            buscaId = null;
            buscaTitulo = null;
            buscaAutor = null;
            buscaISBN = null;
            preencherTabela(GerenciadorLivros.getLivros());
            textoFiltro.setText(" ");
            tabela.clearSelection();
        } catch (PersistenciaException ex) {
            UtilidadesTelas.mensagemErro(this, "Erro ao listar livros: " + ex.getMessage(), "Erro");
        }
    }

    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            UtilidadesTelas.mensagemAviso(this, "Selecione um livro na tabela.", "Nenhum livro selecionado");
            return;
        }

        linha = tabela.convertRowIndexToModel(linha);
        int id = (int) modeloTabela.getValueAt(linha, 0);
        try {
            livroSelecionado = GerenciadorLivros.buscarLivro(id);
            this.dispose();
        } catch (RegistroNaoEncontradoException | PersistenciaException ex) {
            UtilidadesTelas.mensagemErro(this, ex.getMessage(), "Erro");
        }
    }

    private void buscar() {
        JDialog popupBusca = new JDialog(this, "Buscar Livros", true);
        UtilidadesTelas.ajustarTamanho(popupBusca, 500, 380, 420, 320);
        popupBusca.setLocationRelativeTo(this);
        popupBusca.setLayout(new BorderLayout(10, 10));

        JTextField cId = new JTextField(buscaId != null ? String.valueOf(buscaId) : "");
        JTextField cTitulo = new JTextField(buscaTitulo);
        JTextField cAutor = new JTextField(buscaAutor);
        JTextField cIsbn = new JTextField(buscaISBN);

        JPanel campos = new JPanel(new GridLayout(4, 1, 0, 8));
        campos.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        campos.add(UtilidadesTelas.criarCaixa("ID", cId));
        campos.add(UtilidadesTelas.criarCaixa("Título", cTitulo));
        campos.add(UtilidadesTelas.criarCaixa("Autor", cAutor));
        campos.add(UtilidadesTelas.criarCaixa("ISBN", cIsbn));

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
                    String textoTitulo = cTitulo.getText().trim();
                    String tit = textoTitulo.isEmpty() ? null : textoTitulo;
                    String aut = Validador.validarNomePessoaOpcional(cAutor.getText(), "Autor");
                    String isb = Validador.validarIsbnBusca(cIsbn.getText());

                    if (idF == null && tit == null && aut == null && isb == null) {
                        UtilidadesTelas.mensagemAviso(popupBusca, "Preencha pelo menos um campo para buscar.", "Operação Inválida");
                        return;
                    }

                    ArrayList<Livro> achados = GerenciadorLivros.buscarLivros(idF, tit, aut, isb);
                    if (achados.isEmpty()) {
                        UtilidadesTelas.mensagemInformacao(popupBusca, "Nenhum livro encontrado.", "Busca");
                        return;
                    }
                    buscaId = idF;
                    buscaTitulo = tit;
                    buscaAutor = aut;
                    buscaISBN = cIsbn.getText().trim();
                    preencherTabela(achados);
                    tabela.setRowSelectionInterval(0, 0);
                    textoFiltro.setText("Mostrando " + achados.size() + " resultado(s) da busca (clique em Limpar para ver todos).");
                    popupBusca.dispose();
                } catch (OperacaoInvalidaException ex) {
                    UtilidadesTelas.mensagemAviso(popupBusca, ex.getMessage(), "Entrada Inválida");
                } catch (PersistenciaException ex) {
                    UtilidadesTelas.mensagemErro(popupBusca, "Erro ao buscar livros: " + ex.getMessage(), "Erro");
                }
            }
        });

        popupBusca.add(campos, BorderLayout.CENTER);
        popupBusca.add(botoesBusca, BorderLayout.SOUTH);
        popupBusca.setVisible(true);
    }
}