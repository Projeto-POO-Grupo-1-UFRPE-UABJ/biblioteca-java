package gerenciadores;

import java.util.ArrayList;
import modelos.Livro;
import excecoes.*;
import dao.*;
import utilitarios.Validador;

public class GerenciadorLivros {
    public static ArrayList<Livro> getLivros() throws PersistenciaException {
        return LivroDAO.listar();
    }

    public static Livro buscarLivro(int id) throws RegistroNaoEncontradoException, PersistenciaException {
        return LivroDAO.buscarPorId(id);
    }

    public static ArrayList<Livro> buscarLivros(Integer id, String titulo, String autor, String isbn) throws PersistenciaException {
        if (id == null && titulo == null && autor == null && isbn == null) {
            return getLivros();
        }
        return LivroDAO.buscar(id, titulo, autor, isbn);
    }

    public static ArrayList<Livro> buscarLivros(Integer id, String titulo, String autor, String isbn, FiltroLivros filtro) throws PersistenciaException {
        return filtrarLivros(buscarLivros(id, titulo, autor, isbn), filtro);
    }

    public static void cadastrarLivro(String titulo, String autor, String isbn, int totalExemplares)
            throws OperacaoInvalidaException, PersistenciaException {
        String tituloValido = Validador.validarTituloLivro(titulo);
        String autorValido = Validador.validarNomePessoa(autor, "Autor");
        String isbnValido = Validador.validarIsbn(isbn);
        int estoqueValido = Validador.validarEstoque(totalExemplares);

        validarIsbnLivre(isbnValido, -1);

        Livro livro = new Livro(0, tituloValido, autorValido, isbnValido, estoqueValido);
        LivroDAO.cadastrar(livro);
    }

    public static void editarLivro(int id, String titulo, String autor, String isbn, int totalExemplares)
            throws RegistroNaoEncontradoException, OperacaoInvalidaException, PersistenciaException {
        Livro livro = buscarLivro(id);

        String tituloValido = Validador.validarTituloLivro(titulo);
        String autorValido = Validador.validarNomePessoa(autor, "Autor");
        String isbnValido = Validador.validarIsbn(isbn);
        int estoqueValido = Validador.validarEstoque(totalExemplares);

        validarIsbnLivre(isbnValido, id);

        livro.setTitulo(tituloValido);
        livro.setAutor(autorValido);
        livro.setIsbn(isbnValido);
        livro.alterarEstoque(estoqueValido);

        LivroDAO.atualizar(livro);
    }

    public static void removerLivro(int id) throws RegistroNaoEncontradoException, OperacaoInvalidaException, PersistenciaException {
        Livro livro = buscarLivro(id);
 
        if (livro.getExemplaresDisponiveis() < livro.getTotalExemplares()) {
            throw new OperacaoInvalidaException("Não é possível remover um livro que possui exemplares emprestados.");
        }
 
        LivroDAO.remover(id);
    }

    private static void validarIsbnLivre(String isbn, int idIgnorado) throws OperacaoInvalidaException, PersistenciaException {
        String isbnRecebido = isbn.replace("-", "").replace(" ", "");
        for (Livro livro : LivroDAO.listar()) {
            String isbnDB = livro.getIsbn().replace("-", "").replace(" ", "");
            if (livro.getId() != idIgnorado && isbnDB.equalsIgnoreCase(isbnRecebido)) {
                throw new OperacaoInvalidaException("Já existe um livro cadastrado com o ISBN " + isbn.trim() + ".");
            }
        }
    }

    public static ArrayList<Livro> filtrarLivros(ArrayList<Livro> todos, FiltroLivros filtro) throws PersistenciaException {
        if(todos == null) {
            todos = getLivros();
        }

        if (filtro == null || filtro == FiltroLivros.TODOS) {
            return todos;
        }

        ArrayList<Livro> livros = new ArrayList<>();

        switch (filtro) {
            case DISPONIVEIS:
                for(Livro livro : todos) {
                    if(livro.temExemplar()) {
                        livros.add(livro);
                    }
                }
                return livros;

            case INDISPONIVEIS:
                for(Livro livro : todos) {
                    if(!livro.temExemplar()) {
                        livros.add(livro);
                    }
                }
                return livros;

            case EMPRESTADOS:
                for(Livro livro : todos) {
                    if(livro.getTotalExemplares() != livro.getExemplaresDisponiveis()) {
                        livros.add(livro);
                    }
                }
                return livros;

            case NAO_EMPRESTADOS:
                for(Livro livro : todos) {
                    if(livro.getTotalExemplares() == livro.getExemplaresDisponiveis()) {
                        livros.add(livro);
                    }
                }
                return livros;
        }

        return livros;
    }

    public static int getQuantidadeTotal() throws PersistenciaException {
        return LivroDAO.contar();
    }
}