package gerenciadores;

public enum FiltroUsuarios {
    TODOS("Todos os usuários"),
    ALUNOS("Alunos"),
    PROFESSORES("Professores"),
    COM_EMPRESTIMOS("Com empréstimos ativos"),
    NO_LIMITE("No limite de empréstimos");

    private final String descricao;

    FiltroUsuarios(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}