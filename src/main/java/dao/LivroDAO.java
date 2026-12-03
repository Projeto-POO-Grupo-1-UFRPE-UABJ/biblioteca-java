package dao;

import java.sql.*;
import conexao.Conexao;
import excecoes.*;
import modelos.Livro;
import java.util.ArrayList;

public class LivroDAO {

    public static void cadastrar(Livro livro) throws PersistenciaException, OperacaoInvalidaException {
        String sql = "INSERT INTO livro (titulo, autor, isbn, total_exemplares, exemplares_disponiveis) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement declaracao = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            declaracao.setString(1, livro.getTitulo());
            declaracao.setString(2, livro.getAutor());
            declaracao.setString(3, livro.getIsbn());
            declaracao.setInt(4, livro.getTotalExemplares());
            declaracao.setInt(5, livro.getExemplaresDisponiveis());
            declaracao.executeUpdate();

            try (ResultSet chavesGeradas = declaracao.getGeneratedKeys()) {
                if (chavesGeradas.next()) {
                    livro.setId(chavesGeradas.getInt(1));
                }
            }
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
                throw new OperacaoInvalidaException("Já existe um livro cadastrado com o ISBN " + livro.getIsbn() + ".");
            }
            throw new PersistenciaException("Erro ao cadastrar livro no banco de dados: " + e.getMessage(), e);
        }
    }

    public static ArrayList<Livro> listar() throws PersistenciaException {
        String sql = "SELECT id, titulo, autor, isbn, total_exemplares, exemplares_disponiveis FROM livro";
        ArrayList<Livro> livro = new ArrayList<>();
        try (Connection conexao = Conexao.conectar();
             PreparedStatement declaracao = conexao.prepareStatement(sql);
             ResultSet rs = declaracao.executeQuery()) {
            while (rs.next()) {
                Livro l = new Livro(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("isbn"),
                        rs.getInt("total_exemplares"),
                        rs.getInt("exemplares_disponiveis")
                );
                livro.add(l);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar livros no banco de dados: " + e.getMessage(), e);
        }
        return livro;
    }

    public static ArrayList<Livro> buscar(Integer id, String titulo, String autor, String isbn) throws PersistenciaException {
        String sql = "SELECT * FROM livro WHERE (? IS NULL OR id = ?) " +
                "AND LOWER(titulo) LIKE ? " +
                "AND LOWER(autor) LIKE ? " +
                "AND REPLACE(REPLACE(LOWER(isbn), '-', ''), ' ', '') LIKE ?";
        ArrayList<Livro> livros = new ArrayList<>();
        try (Connection conexao = Conexao.conectar();
             PreparedStatement declaracao = conexao.prepareStatement(sql)) {
            declaracao.setObject(1, id);
            declaracao.setObject(2, id);
            declaracao.setString(3, "%" + (titulo == null ? "" : titulo.trim().toLowerCase()) + "%");
            declaracao.setString(4, "%" + (autor == null ? "" : autor.trim().toLowerCase()) + "%");
            declaracao.setString(5, "%" + (isbn == null ? "" : isbn.trim().toLowerCase().replace("-", "").replace(" ", "")) + "%");
            try (ResultSet rs = declaracao.executeQuery()) {
                while (rs.next()) {
                    livros.add(new Livro(
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            rs.getString("autor"),
                            rs.getString("isbn"),
                            rs.getInt("total_exemplares"),
                            rs.getInt("exemplares_disponiveis")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar livros no banco de dados: " + e.getMessage(), e);
        }
        return livros;
    }

    public static Livro buscarPorId(int id) throws PersistenciaException, RegistroNaoEncontradoException {
        String sql = "SELECT id, titulo, autor, isbn, total_exemplares, exemplares_disponiveis FROM livro WHERE id = ?";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement declaracao = conexao.prepareStatement(sql)) {
            declaracao.setInt(1, id);
            try (ResultSet rs = declaracao.executeQuery()) {
                if (rs.next()) {
                    return new Livro(
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            rs.getString("autor"),
                            rs.getString("isbn"),
                            rs.getInt("total_exemplares"),
                            rs.getInt("exemplares_disponiveis")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar livro por ID no banco de dados: " + e.getMessage(), e);
        }
        throw new RegistroNaoEncontradoException("Não há nenhum livro com o Id " + id + ".");
    }

    public static void atualizar(Livro livro) throws PersistenciaException, OperacaoInvalidaException {
        try (Connection conexao = Conexao.conectar()) {
            atualizar(conexao, livro);
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
                throw new OperacaoInvalidaException("Já existe um livro cadastrado com o ISBN " + livro.getIsbn() + ".");
            }
            throw new PersistenciaException("Erro ao atualizar livro no banco de dados: " + e.getMessage(), e);
        }
    }

    public static void atualizar(Connection conexao, Livro livro) throws SQLException {
        String sql = "UPDATE livro SET titulo = ?, autor = ?, isbn = ?, total_exemplares = ?, exemplares_disponiveis = ? WHERE id = ?";
        try (PreparedStatement declaracao = conexao.prepareStatement(sql)) {
            declaracao.setString(1, livro.getTitulo());
            declaracao.setString(2, livro.getAutor());
            declaracao.setString(3, livro.getIsbn());
            declaracao.setInt(4, livro.getTotalExemplares());
            declaracao.setInt(5, livro.getExemplaresDisponiveis());
            declaracao.setInt(6, livro.getId());
            declaracao.executeUpdate();
        }
    }

    public static void remover(int id) throws PersistenciaException, OperacaoInvalidaException {
        String sql = "DELETE FROM livro WHERE id = ?";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement declaracao = conexao.prepareStatement(sql)) {
            declaracao.setInt(1, id);
            declaracao.executeUpdate();
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("FOREIGN KEY constraint failed")) {
                throw new OperacaoInvalidaException("Este livro não pode ser removido porque está vinculado a um empréstimo registrado.");
            }
            throw new PersistenciaException("Erro ao remover livro no banco de dados: " + e.getMessage(), e);
        }
    }

    public static int contar() throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM livro";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao contar livros no banco de dados: " + e.getMessage(), e);
        }
        return 0;
    }
}