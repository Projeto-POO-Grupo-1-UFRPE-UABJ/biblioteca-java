package modelos;

import excecoes.*;

public class Livro {
    private int id;
    private String titulo;
    private String autor;
    private String isbn;
    private int totalExemplares;
    private int exemplaresDisponiveis;

    public Livro(int id, String titulo, String autor, String isbn, int totalExemplares) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.totalExemplares = totalExemplares;
        this.exemplaresDisponiveis = totalExemplares;
    }

    public Livro(int id, String titulo, String autor, String isbn, int totalExemplares, int exemplaresDisponiveis) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.totalExemplares = totalExemplares;
        this.exemplaresDisponiveis = exemplaresDisponiveis;
    }
    
    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getTotalExemplares() {
        return totalExemplares;
    }

    public int getExemplaresDisponiveis() {
        return exemplaresDisponiveis;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setAutor (String autor) {
        this.autor = autor;
    }

    public void setIsbn (String isbn) {
        this.isbn = isbn;
    }

    public void alterarEstoque(int novoTotal) throws OperacaoInvalidaException {
        if (novoTotal < 0) {
            throw new OperacaoInvalidaException("O estoque não pode ser negativo.");
        }

        int emprestados = this.totalExemplares - this.exemplaresDisponiveis;
        if (novoTotal < emprestados) {
            throw new OperacaoInvalidaException(
                    "O novo estoque (" + novoTotal + ") não pode ser menor que a quantidade de livros emprestados (" + emprestados + ")."
            );
        }

        this.totalExemplares = novoTotal;
        this.exemplaresDisponiveis = novoTotal - emprestados;
    }
    
    public boolean temExemplar() {
        return exemplaresDisponiveis > 0;
    }

    public void emprestarExemplar() throws LivroIndisponivelException {
        if (!temExemplar()) {
            throw new LivroIndisponivelException("O livro não possui mais exemplares disponíveis.");
        }
        exemplaresDisponiveis = exemplaresDisponiveis - 1;
    }

    public void devolverExemplar() {
        if (exemplaresDisponiveis < totalExemplares) {
            exemplaresDisponiveis = exemplaresDisponiveis + 1;
        }
    }
}



