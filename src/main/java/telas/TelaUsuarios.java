package telas;

import dao.*;
import excecoes.RegistroNaoEncontradoException;
import modelos.*;
import utilitarios.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class TelaUsuarios extends JFrame implements ActionListener {

    DefaultTableModel modeloTabela = new DefaultTableModel(new String[]{"ID", "Nome", "Matrícula", "Tipo", "Empréstimos"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    JTable tabela = new JTable(modeloTabela);

    private final JTextField campoNome = new JTextField(45);
    private final JTextField campoMatricula = new JTextField(20);
    private final JComboBox<String> comboTipo = new JComboBox<>(new String[]{"-", "Aluno", "Professor"});
    private final JButton botaoCadastrar = new JButton("Cadastrar");
    private final JButton botaoLimpar = new JButton("Limpar");
    private final JButton botaoBuscar = new JButton("Buscar");
    private final JComboBox<String> comboFiltro = new JComboBox<>(new String[]{
            "Todos os usuários", "Alunos", "Professores", "Com empréstimos ativos", "No limite de empréstimos"
    });
    private final JMenuItem itemCopiarNome = new JMenuItem("Copiar Nome");
    private final JMenuItem itemCopiarMatricula = new JMenuItem("Copiar Matrícula");
    private final JMenuItem itemEditar = new JMenuItem("Editar");
    private final JMenuItem itemRemover = new JMenuItem("Remover");
    private final JMenuItem itemListarEmprestimos = new JMenuItem("Listar Empréstimos");
    private boolean buscaAtiva = false;

    public TelaUsuarios() throws SQLException { this(1150, 800, null, JFrame.NORMAL); }

    public TelaUsuarios(int largura, int altura, Point posicao, int estado) throws SQLException {
        UtilidadesTelas.configurarTela("Usuários", this, largura, altura, posicao, estado);

        JPanel linha1 = new JPanel(new BorderLayout(5, 0)), linha1Dir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0)), painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        JPanel painelMeio = new JPanel(new GridLayout(3, 1, 0, 5)), painelConteudo = new JPanel(new BorderLayout(0, 10));

        add(painelConteudo, BorderLayout.CENTER);
        painelConteudo.add(painelMeio, BorderLayout.NORTH);
        painelConteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);

        linha1.add(new JPanel(), BorderLayout.WEST);
        linha1.add(UtilidadesTelas.criarCaixa("Nome", campoNome), BorderLayout.CENTER);
        linha1Dir.add(UtilidadesTelas.criarCaixa("Matrícula", campoMatricula));
        linha1.add(linha1Dir, BorderLayout.EAST);

        comboTipo.setPreferredSize(new Dimension(200, 26));
        linha2.add(UtilidadesTelas.criarCaixa("Tipo", comboTipo));

        for (JButton b : new JButton[]{botaoCadastrar, botaoLimpar, botaoBuscar}) { painelBotoes.add(b); b.addActionListener(this); }
        painelBotoes.add(comboFiltro);
        comboFiltro.addActionListener(this);

        painelMeio.add(linha1); painelMeio.add(linha2); painelMeio.add(painelBotoes);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setRowHeight(28);
        tabela.setIntercellSpacing(new Dimension(8, 1));

        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        int[] larguras = {45, 460, 230, 150, 110};
        for (int i = 0; i < larguras.length; i++) tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);
        tabela.getColumnModel().getColumn(3).setMaxWidth(180);
        tabela.getColumnModel().getColumn(4).setMaxWidth(130);
        for (int col : new int[]{0, 2, 3, 4}) tabela.getColumnModel().getColumn(col).setCellRenderer(centro);

        atualizarTabela(UsuarioDAO.listar());

        for (JMenuItem item : new JMenuItem[]{itemCopiarNome, itemCopiarMatricula, itemEditar, itemRemover, itemListarEmprestimos}) item.addActionListener(this);
        UtilidadesTelas.configurarMenuTabela(tabela, itemCopiarNome, itemCopiarMatricula, itemEditar, itemRemover, itemListarEmprestimos);
    }

    private JPanel criarCaixa(String titulo, JComponent comp) {
        JPanel bloco = new JPanel(new BorderLayout(0, 4));
        bloco.setOpaque(false);
        JLabel label = new JLabel(titulo);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        bloco.add(label, BorderLayout.NORTH);
        bloco.add(comp, BorderLayout.CENTER);
        return bloco;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src instanceof JMenuItem) {
            int linha = tabela.getSelectedRow();
            if (linha == -1) return;
            int id = (int) modeloTabela.getValueAt(linha, 0);
            if (src == itemCopiarNome || src == itemCopiarMatricula) {
                String txt = modeloTabela.getValueAt(linha, src == itemCopiarNome ? 1 : 2).toString();
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(txt), null);
            } else if (src == itemEditar) editar(id, linha);
            else if (src == itemRemover && UtilidadesTelas.confirmarAcao(this, "Tem certeza que deseja apagar o usuário de ID " + id + "?", "Confirmar Exclusão")) remover(id);
            else if (src == itemListarEmprestimos) listarEmprestimos(id);
            return;
        }
        if (src == botaoCadastrar) cadastrar();
        else if (src == botaoBuscar) buscar();
        else if (src == botaoLimpar) {
            campoNome.setText(""); campoMatricula.setText(""); comboTipo.setSelectedIndex(0);
            if (buscaAtiva) { buscaAtiva = false; aplicarFiltro(); }
        } else if (src == comboFiltro) {
            buscaAtiva = false; aplicarFiltro();
        }
    }

    private void atualizarTabela(ArrayList<Usuario> lista) {
        modeloTabela.setRowCount(0);
        for (Usuario u : lista) modeloTabela.addRow(new Object[]{u.getId(), u.getNome(), u.getMatricula(), u.getTipo(), u.getLimite() + "/" + u.getLimiteMaximo()});
    }

    private void aplicarFiltro() {
        try {
            String filtro = (String) comboFiltro.getSelectedItem();
            ArrayList<Usuario> resultado = new ArrayList<>();
            for (Usuario u : UsuarioDAO.listar()) {
                boolean ok = "Todos os usuários".equals(filtro)
                        || ("Alunos".equals(filtro) && "Aluno".equalsIgnoreCase(u.getTipo()))
                        || ("Professores".equals(filtro) && "Professor".equalsIgnoreCase(u.getTipo()))
                        || ("Com empréstimos ativos".equals(filtro) && u.getLimite() > 0)
                        || ("No limite de empréstimos".equals(filtro) && !u.temLimite());
                if (ok) resultado.add(u);
            }
            atualizarTabela(resultado);
        } catch (SQLException ex) { UtilidadesTelas.mensagemErro(this, "Erro ao listar usuários: " + ex.getMessage(), "Erro de Conexão"); }
    }

    private void cadastrar() {
        String nome = campoNome.getText().trim(), mat = campoMatricula.getText().trim(), tipo = (String) comboTipo.getSelectedItem();
        if (nome.isEmpty() || mat.isEmpty()) { UtilidadesTelas.mensagemAviso(this, "Preencha os campos Nome e Matrícula.", "Campos obrigatórios"); return; }
        if (!"Aluno".equals(tipo) && !"Professor".equals(tipo)) { UtilidadesTelas.mensagemAviso(this, "Selecione o tipo (Aluno ou Professor).", "Tipo inválido"); return; }
        try {
            UsuarioDAO.cadastrar("Professor".equals(tipo) ? new Professor(0, nome, mat) : new Aluno(0, nome, mat));
            campoNome.setText(""); campoMatricula.setText(""); comboTipo.setSelectedIndex(0);
            buscaAtiva = false; aplicarFiltro();
            UtilidadesTelas.mensagemInformacao(this, "Usuário cadastrado com sucesso!", "Sucesso");
        } catch (SQLException ex) { tratarErroSql(ex, mat, "Erro ao cadastrar usuário: "); }
    }

    private void remover(int id) {
        try {
            if (UsuarioDAO.buscarPorId(id).getLimite() > 0) {
                UtilidadesTelas.mensagemAviso(this, "Não é possível remover um usuário que possui empréstimos ativos.", "Operação não permitida"); return;
            }
            UsuarioDAO.remover(id); aplicarFiltro();
            UtilidadesTelas.mensagemInformacao(this, "O usuário foi removido com sucesso!", "Sucesso");
        } catch (RegistroNaoEncontradoException ex) {
            UtilidadesTelas.mensagemAviso(this, ex.getMessage(), "Usuário não encontrado"); aplicarFiltro();
        } catch (SQLException ex) {
            String msg = ex.getMessage() != null && ex.getMessage().contains("FOREIGN KEY constraint failed")
                    ? "Não é possível remover um usuário que possui empréstimos registrados." : "Erro ao conectar com o banco: " + ex.getMessage();
            UtilidadesTelas.mensagemAviso(this, msg, "Operação não permitida");
        }
    }

    private void editar(int id, int linha) {
        JDialog popup = criarDialogo("Editando usuário de ID " + id, 460, 320, 400, 280);
        JTextField cNome = new JTextField(modeloTabela.getValueAt(linha, 1).toString()), cMat = new JTextField(modeloTabela.getValueAt(linha, 2).toString());
        JComboBox<String> cTipo = new JComboBox<>(new String[]{"Aluno", "Professor"});
        cTipo.setSelectedItem(modeloTabela.getValueAt(linha, 3).toString());
        cTipo.setEnabled(false);

        JButton bSalvar = new JButton("Salvar"), bCancelar = new JButton("Cancelar");
        bCancelar.addActionListener(ev -> popup.dispose());
        bSalvar.addActionListener(ev -> {
            String n = cNome.getText().trim(), m = cMat.getText().trim();
            if (n.isEmpty() || m.isEmpty()) { UtilidadesTelas.mensagemAviso(this, "Preencha Nome e Matrícula.", "Campos obrigatórios"); return; }
            try {
                Usuario u = UsuarioDAO.buscarPorId(id);
                u.setNome(n); u.setMatricula(m); UsuarioDAO.atualizar(u);
                aplicarFiltro(); popup.dispose();
                UtilidadesTelas.mensagemInformacao(this, "Usuário atualizado com sucesso!", "Sucesso");
            } catch (SQLException ex) { tratarErroSql(ex, m, "Erro ao atualizar: "); }
            catch (RegistroNaoEncontradoException ex) { UtilidadesTelas.mensagemErro(this, ex.getMessage(), "Erro"); popup.dispose(); aplicarFiltro(); }
        });
        exibirDialogo(popup, criarPainelCampos(UtilidadesTelas.criarCaixa("Nome", cNome), UtilidadesTelas.criarCaixa("Matrícula", cMat), UtilidadesTelas.criarCaixa("Tipo", cTipo)), bSalvar, bCancelar);
    }

    private void buscar() {
        JDialog popup = criarDialogo("Buscar Usuários", 460, 370, 400, 330);
        JTextField cId = new JTextField(), cNome = new JTextField(), cMat = new JTextField();
        JComboBox<String> cTipo = new JComboBox<>(new String[]{"Todos", "Aluno", "Professor"});
        JButton bBuscar = new JButton("Buscar"), bCancelar = new JButton("Cancelar");
        bCancelar.addActionListener(ev -> popup.dispose());
        bBuscar.addActionListener(ev -> {
            String idTxt = cId.getText().trim(), nomeB = cNome.getText().trim().toLowerCase(), matB = cMat.getText().trim().toLowerCase(), tipoB = (String) cTipo.getSelectedItem();
            Integer idF = null;
            if (!idTxt.isEmpty()) {
                try { idF = Integer.parseInt(idTxt); } catch (NumberFormatException ex) { UtilidadesTelas.mensagemAviso(this, "O ID deve ser um número inteiro.", "ID inválido"); return; }
            }
            try {
                ArrayList<Usuario> achados = new ArrayList<>();
                for (Usuario u : UsuarioDAO.listar()) {
                    if ((idF == null || u.getId() == idF) && u.getNome().toLowerCase().contains(nomeB) && u.getMatricula().toLowerCase().contains(matB)
                            && ("Todos".equals(tipoB) || u.getTipo().equalsIgnoreCase(tipoB))) achados.add(u);
                }
                if (achados.isEmpty()) { UtilidadesTelas.mensagemInformacao(this, "Nenhum usuário encontrado.", "Busca"); return; }
                buscaAtiva = !(idF == null && nomeB.isEmpty() && matB.isEmpty() && "Todos".equals(tipoB));
                atualizarTabela(achados);
                tabela.setRowSelectionInterval(0, 0);
                popup.dispose();
            } catch (SQLException ex) { UtilidadesTelas.mensagemErro(this, "Erro ao buscar usuários: " + ex.getMessage(), "Erro de Conexão"); }
        });
        exibirDialogo(popup, criarPainelCampos(UtilidadesTelas.criarCaixa("ID", cId), UtilidadesTelas.criarCaixa("Nome", cNome), UtilidadesTelas.criarCaixa("Matrícula", cMat), UtilidadesTelas.criarCaixa("Tipo", cTipo)), bBuscar, bCancelar);
    }

    private void listarEmprestimos(int idUsuario) {
        try {
            ArrayList<Emprestimo> lista = new ArrayList<>();
            for (Emprestimo emp : EmprestimoDAO.listar()) if (emp.getUsuario().getId() == idUsuario) lista.add(emp);
            if (lista.isEmpty()) { UtilidadesTelas.mensagemInformacao(this, "Este usuário não possui empréstimos.", "Empréstimos - ID " + idUsuario); return; }

            DefaultTableModel mod = new DefaultTableModel(new String[]{"ID", "Livro", "Empréstimo", "Previsão", "Devolução", "Situação", "Multa"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            for (Emprestimo e : lista) {
                String sit = e.estaAberto() ? (e.estaAtrasado() ? "Atrasado" : "Ativo") : (e.estaAtrasado() ? "Encerrado (Atraso)" : "Encerrado");
                mod.addRow(new Object[]{e.getId(), e.getLivro().getTitulo(), e.getDataEmprestimo(), e.getDataPrevista(), e.estaAberto() ? "-" : e.getDataDevolucao(), sit, String.format("R$ %.2f", e.calcMulta())});
            }
            JDialog popup = criarDialogo("Empréstimos do usuário de ID " + idUsuario, 760, 420, 620, 320);
            JTable tab = new JTable(mod); tab.setRowHeight(26); tab.getTableHeader().setReorderingAllowed(false);
            JButton bFechar = new JButton("Fechar"); bFechar.addActionListener(ev -> popup.dispose());
            exibirDialogo(popup, new JScrollPane(tab), bFechar);
        } catch (SQLException | RegistroNaoEncontradoException ex) { UtilidadesTelas.mensagemErro(this, "Erro ao carregar empréstimos: " + ex.getMessage(), "Erro"); }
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

    private void tratarErroSql(SQLException ex, String mat, String prefixo) {
        if (ex.getMessage() != null && ex.getMessage().contains("UNIQUE constraint failed"))
            UtilidadesTelas.mensagemAviso(this, "Já existe um usuário com a matrícula \"" + mat + "\".", "Matrícula duplicada");
        else UtilidadesTelas.mensagemErro(this, prefixo + ex.getMessage(), "Erro");
    }
}
