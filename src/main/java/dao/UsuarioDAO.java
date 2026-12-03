package dao;

import java.sql.*;
import java.util.ArrayList;
import conexao.Conexao;
import excecoes.*;
import modelos.*;

public class UsuarioDAO {

    public static void cadastrar(Usuario usuario) throws PersistenciaException, OperacaoInvalidaException {
        String sql = "INSERT INTO usuario (nome, matricula, tipo_usuario, limite, multa_pendente) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement declaracao = conexao.prepareStatement(sql)) {
            declaracao.setString(1, usuario.getNome());
            declaracao.setString(2, usuario.getMatricula());
            declaracao.setString(3, usuario.getTipo());
            declaracao.setInt(4, usuario.getLimite());
            declaracao.setDouble(5, usuario.getMultaPendente());
            declaracao.executeUpdate();
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
                throw new OperacaoInvalidaException("Já existe um usuário com a matrícula \"" + usuario.getMatricula() + "\".");
            }
            throw new PersistenciaException("Erro ao cadastrar usuário no banco de dados: " + e.getMessage(), e);
        }
    }

    public static ArrayList<Usuario> listar() throws PersistenciaException {
        ArrayList<Usuario> usuarios = new ArrayList<>();
        try (Connection conexao = Conexao.conectar();
             PreparedStatement declaracao = conexao.prepareStatement("SELECT id, nome, matricula, limite, tipo_usuario, multa_pendente FROM usuario ORDER BY id");
             ResultSet rs = declaracao.executeQuery()) {
            while (rs.next()) {
                usuarios.add(montarUsuario(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar usuários no banco de dados: " + e.getMessage(), e);
        }
        return usuarios;
    }

    public static Usuario buscarPorId(int id) throws PersistenciaException, RegistroNaoEncontradoException {
        try (Connection conexao = Conexao.conectar();
             PreparedStatement declaracao = conexao.prepareStatement("SELECT id, nome, matricula, limite, tipo_usuario, multa_pendente FROM usuario WHERE id = ?")) {
            declaracao.setInt(1, id);
            try (ResultSet rs = declaracao.executeQuery()) {
                if (rs.next()) {
                    return montarUsuario(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar usuário por ID no banco de dados: " + e.getMessage(), e);
        }
        throw new RegistroNaoEncontradoException("Não há nenhum usuário com o Id " + id + ".");
    }

    public static void atualizar(Usuario usuario) throws PersistenciaException, OperacaoInvalidaException {
        try (Connection conexao = Conexao.conectar()) {
            atualizar(conexao, usuario);
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
                throw new OperacaoInvalidaException("Já existe um usuário com a matrícula \"" + usuario.getMatricula() + "\".");
            }
            throw new PersistenciaException("Erro ao atualizar usuário no banco de dados: " + e.getMessage(), e);
        }
    }

    public static void atualizar(Connection conexao, Usuario usuario) throws SQLException {
        String sql = "UPDATE usuario SET nome = ?, matricula = ?, limite = ?, multa_pendente = ? WHERE id = ?";
        try (PreparedStatement declaracao = conexao.prepareStatement(sql)) {
            declaracao.setString(1, usuario.getNome());
            declaracao.setString(2, usuario.getMatricula());
            declaracao.setInt(3, usuario.getLimite());
            declaracao.setDouble(4, usuario.getMultaPendente());
            declaracao.setInt(5, usuario.getId());
            declaracao.executeUpdate();
        }
    }

    public static void remover(int id) throws PersistenciaException, OperacaoInvalidaException {
        String sql = "DELETE FROM usuario WHERE id = ?";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement declaracao = conexao.prepareStatement(sql)) {
            declaracao.setInt(1, id);
            declaracao.executeUpdate();
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("FOREIGN KEY constraint failed")) {
                throw new OperacaoInvalidaException("Não é possível remover um usuário que possui empréstimos registrados.");
            }
            throw new PersistenciaException("Erro ao remover usuário no banco de dados: " + e.getMessage(), e);
        }
    }

    private static Usuario montarUsuario(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nome = rs.getString("nome");
        String matricula = rs.getString("matricula");
        String tipo = rs.getString("tipo_usuario");
        int limite = rs.getInt("limite");
        double multaPendente = rs.getDouble("multa_pendente");
        if ("Professor".equalsIgnoreCase(tipo)) {
            return new Professor(id, nome, matricula, limite, multaPendente);
        }
        return new Aluno(id, nome, matricula, limite, multaPendente);
    }
}