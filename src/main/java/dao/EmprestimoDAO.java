package dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import conexao.Conexao;
import excecoes.*;
import modelos.*;

public class EmprestimoDAO {

    private static final String SELECT = """
            SELECT e.id, e.id_livro, e.data_emprestimo, e.data_prevista, e.data_devolucao, e.multa,
                   u.id AS id_usuario, u.nome, u.matricula, u.limite, u.tipo_usuario, u.multa_pendente
            FROM emprestimo e
            JOIN usuario u ON u.id = e.id_usuario""";

    public static Emprestimo registrarEmprestimo(Emprestimo emprestimo) throws PersistenciaException {
        Connection conexao = null;
        try {
            conexao = Conexao.conectar();
            conexao.setAutoCommit(false);
            LivroDAO.atualizar(conexao, emprestimo.getLivro());
            UsuarioDAO.atualizar(conexao, emprestimo.getUsuario());
            cadastrar(conexao, emprestimo);
            conexao.commit();
            return emprestimo;
        } catch (SQLException e) {
            if (conexao != null) {
                try {
                    conexao.rollback();
                } catch (SQLException exRollback) {
                    e.addSuppressed(exRollback);
                }
            }
            throw new PersistenciaException("Erro ao registrar empréstimo no banco de dados: " + e.getMessage(), e);
        } finally {
            if (conexao != null) {
                try {
                    conexao.setAutoCommit(true);
                    conexao.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public static void registrarDevolucao(Emprestimo emprestimo) throws PersistenciaException {
        Connection conexao = null;
        try {
            conexao = Conexao.conectar();
            conexao.setAutoCommit(false);
            atualizar(conexao, emprestimo);
            LivroDAO.atualizar(conexao, emprestimo.getLivro());
            UsuarioDAO.atualizar(conexao, emprestimo.getUsuario());
            conexao.commit();
        } catch (SQLException e) {
            if (conexao != null) {
                try {
                    conexao.rollback();
                } catch (SQLException exRollback) {
                    e.addSuppressed(exRollback);
                }
            }
            throw new PersistenciaException("Erro ao registrar devolução no banco de dados: " + e.getMessage(), e);
        } finally {
            if (conexao != null) {
                try {
                    conexao.setAutoCommit(true);
                    conexao.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public static Emprestimo cadastrar(Emprestimo emprestimo) throws PersistenciaException {
        try (Connection conexao = Conexao.conectar()) {
            return cadastrar(conexao, emprestimo);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao cadastrar empréstimo no banco de dados: " + e.getMessage(), e);
        }
    }

    private static Emprestimo cadastrar(Connection conexao, Emprestimo emprestimo) throws SQLException {
        String sql = "INSERT INTO emprestimo (id_livro, id_usuario, data_emprestimo, data_prevista) VALUES (?, ?, ?, ?)";
        try (PreparedStatement declaracao = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            declaracao.setInt(1, emprestimo.getLivro().getId());
            declaracao.setInt(2, emprestimo.getUsuario().getId());
            declaracao.setString(3, emprestimo.getDataEmprestimo().toString());
            declaracao.setString(4, emprestimo.getDataPrevista().toString());
            declaracao.executeUpdate();
            try (ResultSet chavesGeradas = declaracao.getGeneratedKeys()) {
                if (chavesGeradas.next()) {
                    emprestimo.setId(chavesGeradas.getInt(1));
                }
            }
        }
        return emprestimo;
    }

    public static ArrayList<Emprestimo> listar() throws PersistenciaException, RegistroNaoEncontradoException {
        ArrayList<Emprestimo> emprestimos = new ArrayList<>();
        try (Connection conexao = Conexao.conectar();
             PreparedStatement declaracao = conexao.prepareStatement(SELECT);
             ResultSet rs = declaracao.executeQuery()) {
            while (rs.next()) {
                emprestimos.add(montarEmprestimo(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar empréstimos no banco de dados: " + e.getMessage(), e);
        }
        return emprestimos;
    }

    public static Emprestimo buscarPorId(int id) throws PersistenciaException, RegistroNaoEncontradoException {
        try (Connection conexao = Conexao.conectar();
             PreparedStatement declaracao = conexao.prepareStatement(SELECT + " WHERE e.id = ?")) {
            declaracao.setInt(1, id);
            try (ResultSet rs = declaracao.executeQuery()) {
                if (rs.next()) {
                    return montarEmprestimo(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar empréstimo por ID no banco de dados: " + e.getMessage(), e);
        }
        throw new RegistroNaoEncontradoException("Não há nenhum empréstimo com o Id " + id + ".");
    }

    public static void atualizar(Emprestimo emprestimo) throws PersistenciaException {
        try (Connection conexao = Conexao.conectar()) {
            atualizar(conexao, emprestimo);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar empréstimo no banco de dados: " + e.getMessage(), e);
        }
    }

    private static void atualizar(Connection conexao, Emprestimo emprestimo) throws SQLException {
        String sql = "UPDATE emprestimo SET data_devolucao = ?, multa = ? WHERE id = ?";
        try (PreparedStatement declaracao = conexao.prepareStatement(sql)) {
            if (emprestimo.estaAberto()) {
                declaracao.setNull(1, Types.VARCHAR);
                declaracao.setNull(2, Types.REAL);
            } else {
                declaracao.setString(1, emprestimo.getDataDevolucao().toString());
                declaracao.setDouble(2, emprestimo.calcMulta());
            }
            declaracao.setInt(3, emprestimo.getId());
            declaracao.executeUpdate();
        }
    }

    private static Emprestimo montarEmprestimo(ResultSet rs) throws SQLException, PersistenciaException, RegistroNaoEncontradoException {
        Livro livro = LivroDAO.buscarPorId(rs.getInt("id_livro"));
        int limite = rs.getInt("limite");
        double multaPendente = rs.getDouble("multa_pendente");
        Usuario usuario;
        if ("Professor".equalsIgnoreCase(rs.getString("tipo_usuario"))) {
            usuario = new Professor(rs.getInt("id_usuario"), rs.getString("nome"), rs.getString("matricula"), limite, multaPendente);
        } else {
            usuario = new Aluno(rs.getInt("id_usuario"), rs.getString("nome"), rs.getString("matricula"), limite, multaPendente);
        }
        String devolucao = rs.getString("data_devolucao");
        return new Emprestimo(
                rs.getInt("id"),
                usuario,
                livro,
                LocalDate.parse(rs.getString("data_emprestimo")),
                LocalDate.parse(rs.getString("data_prevista")),
                devolucao == null ? null : LocalDate.parse(devolucao)
        );
    }

    public static void remover(int id) throws PersistenciaException {
        String sql = "DELETE FROM emprestimo WHERE id = ?";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement declaracao = conexao.prepareStatement(sql)) {
            declaracao.setInt(1, id);
            declaracao.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover empréstimo no banco de dados: " + e.getMessage(), e);
        }
    }
}