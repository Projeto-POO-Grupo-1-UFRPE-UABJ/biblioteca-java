package gerenciadores;

public enum FiltroLivros {
    TODOS("Todos os livros"),
    DISPONIVEIS("Disponíveis para empréstimo"),
    INDISPONIVEIS("Sem estoque / Indisponíveis"),
    EMPRESTADOS("Com exemplares emprestados"),
    NAO_EMPRESTADOS("Sem exemplares emprestados");

    private final String descricao;

    FiltroLivros(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}

