package telas;

import utilitarios.UtilidadesTelas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import excecoes.PersistenciaException;

public class TelaMenu extends JFrame implements ActionListener {

    private final JButton botaoUsuarios = criarBotao("Usuários");
    private final JButton botaoEmprestimos = criarBotao("Empréstimos");
    private final JButton botaoLivros = criarBotao("Livros");

    public TelaMenu(int largura, int altura, Point posicao, int estado) {
        this.setTitle("UABJoteca");
        UtilidadesTelas.ajustarTamanho(this, largura, altura, 860, 500, posicao, estado);
        this.setIconImage(UtilidadesTelas.carregarImagem("/imagens/logo_uabjoteca.png", 64, 64).getImage());
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel painelTopo = new JPanel(new BorderLayout());
        this.add(painelTopo, BorderLayout.NORTH);
        JPanel painelMeio = new JPanel(new GridLayout(2, 1));
        this.add(painelMeio, BorderLayout.CENTER);

        JLabel textoBemVindo = new JLabel("Seja bem-vindo à", SwingConstants.CENTER);
        textoBemVindo.setFont(new Font("Arial", Font.BOLD, 38));
        JLabel textoUabjoteca = new JLabel("<html><font color='#cb3400'>U</font><font color='#003e89'>A</font><font color='#15ae2d'>B</font><font color='#91089e'>J</font>OTECA</html>", SwingConstants.CENTER);
        textoUabjoteca.setFont(new Font("Arial", Font.BOLD, 80));
        JLabel textoInicial = new JLabel("Menu Inicial", SwingConstants.CENTER);
        textoInicial.setFont(new Font("Arial", Font.BOLD, 30));

        textoBemVindo.setForeground(Color.BLACK);
        textoUabjoteca.setForeground(Color.BLACK);
        textoInicial.setForeground(Color.BLACK);


        JPanel painelTitulo = new JPanel(new GridLayout(2, 1));
        painelTitulo.add(textoBemVindo);
        painelTitulo.add(textoUabjoteca);

        JLabel imagemCoruja = new JLabel(UtilidadesTelas.carregarImagem("/imagens/logo_uabjoteca.png", 150, 150));
        painelTopo.add(imagemCoruja, BorderLayout.WEST);
        painelTopo.add(painelTitulo, BorderLayout.CENTER);
        JLabel imagemUfrpe = new JLabel(UtilidadesTelas.carregarImagem("/imagens/logo_ufrpe.png", 150, 150));
        painelTopo.add(imagemUfrpe, BorderLayout.EAST);

        painelMeio.add(textoInicial);
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        painelMeio.add(painelBotoes);

        painelBotoes.add(botaoUsuarios);
        painelBotoes.add(botaoEmprestimos);
        painelBotoes.add(botaoLivros);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == botaoUsuarios) {
                TelaUsuarios menuUsuarios = new TelaUsuarios(this.getWidth(), this.getHeight(), this.getLocation(), this.getExtendedState());
                menuUsuarios.setVisible(true);
                this.dispose();

            } else if (e.getSource() == botaoEmprestimos) {
                TelaEmprestimos menuEmprestimos = new TelaEmprestimos(this.getWidth(), this.getHeight(), this.getLocation(), this.getExtendedState());
                menuEmprestimos.setVisible(true);
                this.dispose();

            } else if (e.getSource() == botaoLivros) {
                TelaLivros menuLivros = new TelaLivros(this.getWidth(), this.getHeight(), this.getLocation(), this.getExtendedState());
                menuLivros.setVisible(true);
                this.dispose();
            }
        } catch (PersistenciaException ex) {
            UtilidadesTelas.mensagemErro(this, "Erro ao conectar com o banco de dados: " + ex.getMessage(), "Erro de Conexão");
        }
    }

    private JButton criarBotao(String texto) {
        JButton botao = new JButton(texto);

        botao.setPreferredSize(new Dimension(190, 55));
        botao.setBackground(new Color(27, 45, 79));
        botao.setForeground(Color.WHITE);
        botao.setFont(new Font("Arial", Font.BOLD, 20));
        botao.setFocusPainted(false);

        botao.addActionListener(this);
        return botao;
    }

    public static void main(String[] args) {
        System.setProperty("sun.java2d.win.uiScaleX", "1.0");
        System.setProperty("sun.java2d.win.uiScaleY", "1.0");

        TelaMenu menu = new TelaMenu(1150, 800, null, JFrame.NORMAL);
        menu.setVisible(true);
    }
}