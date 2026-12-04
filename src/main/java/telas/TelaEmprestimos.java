package telas;

import gerenciadores.FiltroEmprestimos;
import gerenciadores.GerenciadorEmprestimos;
import gerenciadores.GerenciadorLivros;
import gerenciadores.GerenciadorUsuarios;
import modelos.Emprestimo;
import modelos.Livro;
import modelos.Usuario;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import excecoes.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import utilitarios.*;

public class TelaEmprestimos extends JFrame implements ActionListener {
    private static final int COLUNA_ID = 0;
    private static final int COLUNA_STATUS = 8;

    JPanel linhaCaixas = new JPanel(new GridLayout(1, 2, 15, 0));
    JPanel painelBotoes = new JPanel(new BorderLayout(15, 5));
    JPanel painelEsquerdaBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
    JPanel painelDireitaBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
    JPanel painelMeio = new JPanel(new GridLayout(2, 1, 0, 5));
    JPanel painelTabela = new JPanel(new BorderLayout(15, 15));
    JPanel painelConteudo = new JPanel(new BorderLayout(0, 10));

    String[] colunas = {"ID", "Usuário", "Livro", "Empréstimo", "Prevista", "Devolução", "Atraso (dias)", "Multa", "Status"};
    DefaultTableModel modeloTabela = new DefaultTableModel(colunas, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);
    JScrollPane scroll = new JScrollPane(tabela);

    private Usuario usuarioSelecionado = null;
    private Livro livroSelecionado = null;

    private final JTextField campoUsuario = new JTextField("Selecione um usuário...");
    private final JTextField campoLivro = new JTextField("Selecione um livro...");
    private final JButton botaoSelecionarUsuario = new JButton("Selecionar Usuário");
    private final JButton botaoSelecionarLivro = new JButton("Selecionar Livro");
    private final JComboBox<FiltroEmprestimos> comboFiltro = new JComboBox<>(FiltroEmprestimos.values());

    private final JButton botaoEmprestar = new JButton("Emprestar");
    private final JButton botaoDevolver = new JButton("Devolver (hoje)");
    private final JButton botaoDevolverData = new JButton("Devolver em outra data...");
    private final JButton botaoLimpar = new JButton("Limpar");
    private final JButton botaoRelatorio = new JButton("Exportar CSV");

    private final JMenuItem itemDevolver = new JMenuItem("Devolver (hoje)");
    private final JMenuItem itemDevolverData = new JMenuItem("Devolver em outra data...");
    private final JMenuItem itemApagar = new JMenuItem("Apagar registro");

    private final JLabel textoResumo = new JLabel(" ");
    private final DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");


    public TelaEmprestimos(int largura, int altura, Point posicao, int estado) throws PersistenciaException {
        UtilidadesTelas.configurarTela("Empréstimos", this, largura, altura, posicao, estado);

        this.add(textoResumo, BorderLayout.SOUTH);
        textoResumo.setFont(new Font("Arial", Font.ITALIC, 12));
        textoResumo.setBorder(BorderFactory.createEmptyBorder(4, 15, 4, 15));

        this.add(painelConteudo, BorderLayout.CENTER);
        painelConteudo.add(painelMeio, BorderLayout.NORTH);
        painelConteudo.add(painelTabela, BorderLayout.CENTER);


        linhaCaixas.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        campoUsuario.setEditable(false);
        campoUsuario.setBackground(Color.WHITE);
        campoLivro.setEditable(false);
        campoLivro.setBackground(Color.WHITE);

        botaoSelecionarUsuario.addActionListener(this);
        botaoSelecionarLivro.addActionListener(this);

        JPanel painelUsuario = new JPanel(new BorderLayout(8, 0));
        painelUsuario.setOpaque(false);
        painelUsuario.add(campoUsuario, BorderLayout.CENTER);
        painelUsuario.add(botaoSelecionarUsuario, BorderLayout.EAST);

        JPanel painelLivro = new JPanel(new BorderLayout(8, 0));
        painelLivro.setOpaque(false);
        painelLivro.add(campoLivro, BorderLayout.CENTER);
        painelLivro.add(botaoSelecionarLivro, BorderLayout.EAST);

        linhaCaixas.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        linhaCaixas.add(UtilidadesTelas.criarCaixa("Usuário", painelUsuario));
        linhaCaixas.add(UtilidadesTelas.criarCaixa("Livro", painelLivro));

        painelEsquerdaBotoes.add(botaoEmprestar);
        botaoEmprestar.addActionListener(this);
        painelEsquerdaBotoes.add(botaoDevolver);
        botaoDevolver.addActionListener(this);
        botaoDevolver.setToolTipText("Selecione um empréstimo na tabela e clique para devolver hoje");
        painelEsquerdaBotoes.add(botaoDevolverData);
        botaoDevolverData.addActionListener(this);
        botaoDevolverData.setToolTipText("Selecione um empréstimo na tabela e informe a data da devolução");
        painelEsquerdaBotoes.add(botaoLimpar);
        botaoLimpar.addActionListener(this);

        painelEsquerdaBotoes.add(comboFiltro);
        comboFiltro.setBackground(Color.WHITE);
        comboFiltro.addActionListener(this);
        comboFiltro.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice, boolean selecionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
                if (valor instanceof FiltroEmprestimos) {
                    setText(rotuloFiltro((FiltroEmprestimos) valor));
                }
                return this;
            }
        });

        painelDireitaBotoes.add(botaoRelatorio);
        botaoRelatorio.addActionListener(this);

        painelBotoes.add(painelEsquerdaBotoes, BorderLayout.WEST);
        painelBotoes.add(painelDireitaBotoes, BorderLayout.EAST);

        painelMeio.add(linhaCaixas);
        painelMeio.add(painelBotoes);

        painelTabela.add(scroll);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15),
                BorderFactory.createLineBorder(Color.GRAY, 1)
        ));

        tabela.setFillsViewportHeight(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setDefaultRenderer(Object.class, new RenderizadorEmprestimos());

        tabela.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(240);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(300);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(6).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(7).setPreferredWidth(90);
        tabela.getColumnModel().getColumn(8).setPreferredWidth(100);

        tabela.getColumnModel().getColumn(0).setMaxWidth(60);

        tabela.setRowHeight(28);
        tabela.setIntercellSpacing(new Dimension(8, 1));

        itemDevolver.addActionListener(this);
        itemDevolverData.addActionListener(this);
        itemApagar.addActionListener(this);
        UtilidadesTelas.configurarMenuTabela(tabela, itemDevolver, itemDevolverData, itemApagar);

        recarregar();
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        Object origem = e.getSource();

        try {
            if (origem == botaoSelecionarUsuario) {
                selecionarUsuario();

            } else if (origem == botaoSelecionarLivro) {
                selecionarLivro();

            } else if (origem == botaoEmprestar) {
                emprestar();

            } else if (origem == botaoDevolver || origem == itemDevolver) {
                devolver(false);

            } else if (origem == botaoDevolverData || origem == itemDevolverData) {
                devolver(true);

            } else if (origem == itemApagar) {
                apagar();

            } else if (origem == botaoLimpar) {
                usuarioSelecionado = null;
                livroSelecionado = null;
                atualizarCamposSelecao();
                comboFiltro.setSelectedIndex(0);
                tabela.clearSelection();
                recarregar();

            } else if (origem == comboFiltro) {
                atualizarTabela();

            } else if (origem == botaoRelatorio) {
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

    private void recarregar() throws PersistenciaException {
        atualizarSelecionados();
        atualizarTabela();
    }

    private void selecionarUsuario() throws PersistenciaException {
        SeletorUsuario seletor = new SeletorUsuario(this);
        seletor.setVisible(true);
        if (seletor.getUsuarioSelecionado() != null) {
            usuarioSelecionado = seletor.getUsuarioSelecionado();
            atualizarCamposSelecao();
        }
    }

    private void selecionarLivro() throws PersistenciaException {
        SeletorLivro seletor = new SeletorLivro(this);
        seletor.setVisible(true);
        if (seletor.getLivroSelecionado() != null) {
            livroSelecionado = seletor.getLivroSelecionado();
            atualizarCamposSelecao();
        }
    }

    private void atualizarSelecionados() throws PersistenciaException {
        if (usuarioSelecionado != null) {
            try {
                usuarioSelecionado = GerenciadorUsuarios.buscarUsuario(usuarioSelecionado.getId());
            } catch (RegistroNaoEncontradoException ex) {
                usuarioSelecionado = null;
            }
        }
        if (livroSelecionado != null) {
            try {
                livroSelecionado = GerenciadorLivros.buscarLivro(livroSelecionado.getId());
            } catch (RegistroNaoEncontradoException ex) {
                livroSelecionado = null;
            }
        }
        atualizarCamposSelecao();
    }

    private void atualizarCamposSelecao() {
        if (usuarioSelecionado == null) {
            campoUsuario.setText("Selecione um usuário...");
        } else {
            String multaTxt = usuarioSelecionado.temMulta()
                    ? String.format(" | Multa: R$ %.2f", usuarioSelecionado.getMultaPendente())
                    : "";
            campoUsuario.setText("Usuário de ID " + usuarioSelecionado.getId()
                    + " - " + usuarioSelecionado.getNome()
                    + " (" + usuarioSelecionado.getTipo() + ", "
                    + usuarioSelecionado.getLimite() + "/" + usuarioSelecionado.getLimiteMaximo() + ")" + multaTxt);
        }

        if (livroSelecionado == null) {
            campoLivro.setText("Selecione um livro...");
        } else {
            campoLivro.setText("Livro de ID " + livroSelecionado.getId()
                    + " - " + livroSelecionado.getTitulo()
                    + " (" + livroSelecionado.getExemplaresDisponiveis() + "/" + livroSelecionado.getTotalExemplares() + " disp.)");
        }
    }

    private void atualizarTabela() throws PersistenciaException {
        ArrayList<Emprestimo> todos;
        try {
            todos = GerenciadorEmprestimos.getEmprestimos();
        } catch (RegistroNaoEncontradoException ex) {
            UtilidadesTelas.mensagemErro(this, ex.getMessage(), "Registro Não Encontrado");
            return;
        }

        FiltroEmprestimos filtro = (FiltroEmprestimos) comboFiltro.getSelectedItem();

        modeloTabela.setRowCount(0);
        int ativos = 0;
        int atrasados = 0;
        int encerrados = 0;

        for (Emprestimo emprestimo : todos) {
            if (emprestimo.estaAberto()) {
                ativos++;
                if (emprestimo.estaAtrasado()) {
                    atrasados++;
                }
            } else {
                encerrados++;
            }

            if (passaNoFiltro(emprestimo, filtro)) {
                String devolucao = emprestimo.estaAberto() ? "-" : emprestimo.getDataDevolucao().format(formatoData);

                String status;
                if (!emprestimo.estaAberto()) {
                    status = "ENCERRADO";
                } else if (emprestimo.estaAtrasado()) {
                    status = "ATRASADO";
                } else {
                    status = "ATIVO";
                }

                modeloTabela.addRow(new Object[]{
                        emprestimo.getId(),
                        emprestimo.getUsuario().getNome() + " (" + emprestimo.getUsuario().getTipo() + ")",
                        emprestimo.getLivro().getTitulo(),
                        emprestimo.getDataEmprestimo().format(formatoData),
                        emprestimo.getDataPrevista().format(formatoData),
                        devolucao,
                        emprestimo.calcAtraso(),
                        String.format("R$ %.2f", emprestimo.calcMulta()),
                        status
                });
            }
        }

        textoResumo.setText("Total: " + todos.size() + "  |  Ativos: " + ativos
                + "  |  Atrasados: " + atrasados + "  |  Encerrados: " + encerrados);
    }

    private boolean passaNoFiltro(Emprestimo emprestimo, FiltroEmprestimos filtro) {
        switch (filtro) {
            case ATIVOS:
                return emprestimo.estaAberto();
            case ENCERRADOS:
                return !emprestimo.estaAberto();
            case ATRASADOS:
                return emprestimo.estaAberto() && emprestimo.estaAtrasado();
            default:
                return true;
        }
    }

    private String rotuloFiltro(FiltroEmprestimos filtro) {
        switch (filtro) {
            case ATIVOS:
                return "Ativos (em aberto)";
            case ENCERRADOS:
                return "Encerrados (devolvidos)";
            case ATRASADOS:
                return "Atrasados";
            default:
                return "Todos";
        }
    }

    private void emprestar() throws PersistenciaException {
        if (usuarioSelecionado == null || livroSelecionado == null) {
            UtilidadesTelas.mensagemAviso(
                    this,
                    "Selecione um usuário e um livro para registrar o empréstimo.",
                    "Operação não permitida"
            );
            return;
        }

        try {
            Usuario usuario = GerenciadorUsuarios.buscarUsuario(usuarioSelecionado.getId());
            Livro livro = GerenciadorLivros.buscarLivro(livroSelecionado.getId());

            Emprestimo emprestimo = GerenciadorEmprestimos.realizarEmprestimo(usuario, livro);

            UtilidadesTelas.mensagemInformacao(
                    this,
                    "Empréstimo registrado com sucesso!\n\n"
                            + "Usuário: " + usuario.getNome() + " (" + usuario.getTipo() + ")\n"
                            + "Livro: " + livro.getTitulo() + "\n"
                            + "Devolver até: " + emprestimo.getDataPrevista().format(formatoData),
                    "SUCESSO"
            );

        } catch (LimiteEmprestimosException | LivroIndisponivelException | MultaPendenteException ex) {
            UtilidadesTelas.mensagemAviso(this, ex.getMessage(), "Operação não permitida");

        } catch (RegistroNaoEncontradoException ex) {
            UtilidadesTelas.mensagemErro(this, ex.getMessage(), "Registro Não Encontrado");
        }

        recarregar();
    }

    private void devolver(boolean escolherData) throws PersistenciaException {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            UtilidadesTelas.mensagemAviso(this, "Selecione um empréstimo na tabela.", "Nenhum empréstimo selecionado");
            return;
        }

        int id = (int) modeloTabela.getValueAt(linha, COLUNA_ID);

        Emprestimo selecionado;
        try {
            selecionado = GerenciadorEmprestimos.buscarEmprestimo(id);
        } catch (RegistroNaoEncontradoException ex) {
            UtilidadesTelas.mensagemErro(this, ex.getMessage(), "Registro Não Encontrado");
            recarregar();
            return;
        }

        if (!selecionado.estaAberto()) {
            UtilidadesTelas.mensagemAviso(
                    this,
                    "Não é possível encerrar este empréstimo pois ele já foi encerrado anteriormente na data: "
                            + selecionado.getDataDevolucao().format(formatoData),
                    "Operação não permitida"
            );
            return;
        }

        LocalDate data = null;
        if (escolherData) {
            String texto = JOptionPane.showInputDialog(
                    this,
                    "Data da devolução (dd/mm/aaaa):",
                    LocalDate.now().format(formatoData)
            );

            if (texto == null) {
                return;
            }

            try {
                data = Validador.validarData(texto, "Data da devolução");
            } catch (OperacaoInvalidaException ex) {
                UtilidadesTelas.mensagemAviso(this, ex.getMessage(), "Data inválida");
                return;
            }
        }

        try {
            double multa;
            if (data == null) {
                multa = GerenciadorEmprestimos.encerrarEmprestimo(id);
            } else {
                multa = GerenciadorEmprestimos.encerrarEmprestimo(id, data);
            }

            Emprestimo devolvido = GerenciadorEmprestimos.buscarEmprestimo(id);

            String mensagem = "Devolução registrada com sucesso!\n\n";
            if (multa > 0) {
                mensagem += "Atraso: " + devolvido.calcAtraso() + " dia(s)\n"
                        + "Multa a pagar: " + String.format("R$ %.2f", multa);
            } else {
                mensagem += "Devolvido no prazo. Sem multa.";
            }

            UtilidadesTelas.mensagemInformacao(this, mensagem, "Devolução");

        } catch (EmprestimoEncerradoException ex) {
            UtilidadesTelas.mensagemAviso(this, ex.getMessage(), "Operação não permitida");

        } catch (IllegalArgumentException ex) {
            UtilidadesTelas.mensagemAviso(this, ex.getMessage(), "Data inválida");

        } catch (RegistroNaoEncontradoException ex) {
            UtilidadesTelas.mensagemErro(this, ex.getMessage(), "Registro Não Encontrado");
        }

        recarregar();
    }

    private void apagar() throws PersistenciaException {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            UtilidadesTelas.mensagemAviso(this, "Selecione um empréstimo na tabela.", "Nenhum empréstimo selecionado");
            return;
        }

        int id = (int) modeloTabela.getValueAt(linha, COLUNA_ID);

        if (!UtilidadesTelas.confirmarAcao(this, "Tem certeza que deseja apagar o empréstimo de ID " + id + "?\nEsta ação é irreversível.", "Confirmar Exclusão")) {
            return;
        }

        try {
            GerenciadorEmprestimos.apagarEmprestimo(id);
            UtilidadesTelas.mensagemInformacao(this, "O empréstimo foi apagado com sucesso!", "SUCESSO");

        } catch (RegistroNaoEncontradoException ex) {
            UtilidadesTelas.mensagemErro(this, ex.getMessage(), "Registro Não Encontrado");
        } catch (OperacaoInvalidaException ex) {
             UtilidadesTelas.mensagemErro(this, ex.getMessage(), "Operação inválida");
        }
        recarregar();
    }

    private static class RenderizadorEmprestimos extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionada, boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(t, valor, selecionada, foco, linha, coluna);

            String status = String.valueOf(t.getValueAt(linha, COLUNA_STATUS));

            if (!selecionada) {
                if (status.equals("ATRASADO")) {
                    setBackground(new Color(255, 205, 205));
                    setForeground(new Color(140, 0, 0));
                } else if (status.equals("ENCERRADO")) {
                    setBackground(t.getBackground());
                    setForeground(Color.GRAY);
                } else {
                    setBackground(t.getBackground());
                    setForeground(t.getForeground());
                }
            }

            if (coluna == 1 || coluna == 2) {
                setHorizontalAlignment(SwingConstants.LEFT);
            } else {
                setHorizontalAlignment(SwingConstants.CENTER);
            }

            return this;
        }
    }

    private void salvarRelatorio() throws PersistenciaException {
        int qtdTotal;
        try {
            qtdTotal = GerenciadorEmprestimos.getEmprestimos().size();
        } catch (RegistroNaoEncontradoException ex) {
            UtilidadesTelas.mensagemErro(this, ex.getMessage(), "Registro Não Encontrado");
            return;
        }

        JDialog popup = new JDialog(this, "Exportar CSV", true);
        UtilidadesTelas.ajustarTamanho(popup, 480, 360, 430, 330);
        popup.setLocationRelativeTo(this);
        popup.setLayout(new BorderLayout(10, 10));

        JPanel campos = new JPanel(new GridLayout(4, 1, 0, 8));
        campos.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        int qtdFiltro = modeloTabela.getRowCount();

        JComboBox<String> comboSelecao = new JComboBox<>(new String[]{
                "Apenas o filtro atual (" + qtdFiltro + (qtdFiltro == 1 ? " empréstimo)" : " empréstimos)"),
                "Todos os empréstimos cadastrados (" + qtdTotal + (qtdTotal == 1 ? " empréstimo)" : " empréstimos)")
        });

        JComboBox<String> comboSeparador = new JComboBox<>(new String[]{
                "Ponto e vírgula ( ; )",
                "Vírgula ( , )"
        });

        JCheckBox checkPeriodo = new JCheckBox("Filtrar por período (data do empréstimo)", true);
        JTextField campoDataInicio = new JTextField(LocalDate.now().minusDays(30).format(formatoData));
        JTextField campoDataFim = new JTextField(LocalDate.now().format(formatoData));

        checkPeriodo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean ativo = checkPeriodo.isSelected();
                campoDataInicio.setEnabled(ativo);
                campoDataFim.setEnabled(ativo);
            }
        });

        JPanel painelDatas = new JPanel(new GridLayout(1, 2, 10, 0));
        painelDatas.add(UtilidadesTelas.criarCaixa("Data inicial (dd/mm/aaaa):", campoDataInicio));
        painelDatas.add(UtilidadesTelas.criarCaixa("Data final (dd/mm/aaaa):", campoDataFim));

        campos.add(UtilidadesTelas.criarCaixa("O que deseja exportar?", comboSelecao));
        campos.add(UtilidadesTelas.criarCaixa("Separador de colunas:", comboSeparador));
        campos.add(checkPeriodo);
        campos.add(painelDatas);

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
                    ArrayList<Emprestimo> listaBase;

                    if (checkPeriodo.isSelected()) {
                        LocalDate dataInicio = Validador.validarData(campoDataInicio.getText(), "Data inicial");
                        LocalDate dataFim = Validador.validarData(campoDataFim.getText(), "Data final");
                        listaBase = GerenciadorEmprestimos.buscarPorPeriodo(dataInicio, dataFim);
                    } else {
                        listaBase = GerenciadorEmprestimos.getEmprestimos();
                    }

                    FiltroEmprestimos filtro = (FiltroEmprestimos) comboFiltro.getSelectedItem();
                    ArrayList<String[]> linhas = new ArrayList<>();

                    for (Emprestimo emprestimo : listaBase) {
                        if (comboSelecao.getSelectedIndex() == 0 && !passaNoFiltro(emprestimo, filtro)) {
                            continue;
                        }

                        String devolucao = emprestimo.estaAberto() ? "-" : emprestimo.getDataDevolucao().format(formatoData);
                        String status;
                        if (!emprestimo.estaAberto()) {
                            status = "ENCERRADO";
                        } else if (emprestimo.estaAtrasado()) {
                            status = "ATRASADO";
                        } else {
                            status = "ATIVO";
                        }

                        linhas.add(new String[]{
                                String.valueOf(emprestimo.getId()),
                                emprestimo.getUsuario().getNome() + " (" + emprestimo.getUsuario().getTipo() + ")",
                                emprestimo.getLivro().getTitulo(),
                                emprestimo.getDataEmprestimo().format(formatoData),
                                emprestimo.getDataPrevista().format(formatoData),
                                devolucao,
                                String.valueOf(emprestimo.calcAtraso()),
                                String.format("R$ %.2f", emprestimo.calcMulta()),
                                status
                        });
                    }

                    if (linhas.isEmpty()) {
                        UtilidadesTelas.mensagemInformacao(
                                popup,
                                "Nenhum empréstimo encontrado para o período/filtro informado.",
                                "Exportar CSV"
                        );
                        return;
                    }

                    Exportador.exportar(popup, colunas, linhas, comboSeparador.getSelectedIndex() == 0 ? ";" : ",");

                } catch (OperacaoInvalidaException | IllegalArgumentException ex) {
                    UtilidadesTelas.mensagemAviso(popup, ex.getMessage(), "Período inválido");
                } catch (PersistenciaException ex) {
                    UtilidadesTelas.mensagemErro(popup, "Erro ao Exportar: " + ex.getMessage(), "Erro");
                } catch (RegistroNaoEncontradoException ex) {
                    UtilidadesTelas.mensagemErro(popup, ex.getMessage(), "Registro Não Encontrado");
                }
            }
        });

        popup.add(campos, BorderLayout.CENTER);
        popup.add(botoes, BorderLayout.SOUTH);
        popup.setVisible(true);
    }
}
