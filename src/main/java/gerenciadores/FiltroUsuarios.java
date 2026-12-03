package gerenciadores;

public enum FiltroUsuarios {
    TODOS("Todos os usuários"),
    COM_EMPRESTIMOS("Com empréstimos ativos"),
    SEM_EMPRESTIMOS("Sem empréstimos ativos"),
    NO_LIMITE("No limite de empréstimos"),
    COM_MULTA("Com multa pendente");

    private final String descricao;

    FiltroUsuarios(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}