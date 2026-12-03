package gerenciadores;

import java.util.ArrayList;
import modelos.*;
import excecoes.*;
import dao.*;

public class GerenciadorUsuarios {

    public static ArrayList<Usuario> getUsuarios() throws PersistenciaException {
        return UsuarioDAO.listar();
    }

    public static Usuario buscarUsuario(int id) throws RegistroNaoEncontradoException, PersistenciaException {
        return UsuarioDAO.buscarPorId(id);
    }

    public static ArrayList<Usuario> buscarUsuarios(Integer id, String nome, String matricula, String tipo) throws PersistenciaException {
        String nomeBusca = nome == null ? "" : nome.trim().toLowerCase();
        String matriculaBusca = matricula == null ? "" : matricula.trim().toLowerCase();
        boolean qualquerTipo = tipo == null || tipo.isBlank() || "Todos".equalsIgnoreCase(tipo.trim());

        ArrayList<Usuario> usuariosEncontrados = new ArrayList<>();

        for (Usuario usuario : UsuarioDAO.listar()) {
            if ((id == null || usuario.getId() == id) &&
                usuario.getNome().toLowerCase().contains(nomeBusca) &&
                usuario.getMatricula().toLowerCase().contains(matriculaBusca) &&
                (qualquerTipo || usuario.getTipo().equalsIgnoreCase(tipo.trim()))) {

                usuariosEncontrados.add(usuario);
            }
        }

        return usuariosEncontrados;
    }

    public static void cadastrarUsuario(String nome, String matricula, String tipo)
            throws OperacaoInvalidaException, PersistenciaException {

        validarDados(nome, matricula);
        validarTipo(tipo);
        validarMatriculaLivre(matricula, -1);

        Usuario usuario;

        if ("Professor".equalsIgnoreCase(tipo.trim())) {
            usuario = new Professor(0, nome.trim(), matricula.trim());
        } else {
            usuario = new Aluno(0, nome.trim(), matricula.trim());
        }

        UsuarioDAO.cadastrar(usuario);
    }

    public static void editarUsuario(int id, String nome, String matricula)
            throws RegistroNaoEncontradoException, OperacaoInvalidaException, PersistenciaException {

        Usuario usuario = buscarUsuario(id);

        validarDados(nome, matricula);
        validarMatriculaLivre(matricula, id);

        usuario.setNome(nome.trim());
        usuario.setMatricula(matricula.trim());

        UsuarioDAO.atualizar(usuario);
    }

    public static void removerUsuario(int id)
            throws RegistroNaoEncontradoException, OperacaoInvalidaException, PersistenciaException {

        Usuario usuario = buscarUsuario(id);

        if (usuario.getLimite() > 0) {
            throw new OperacaoInvalidaException(
                "Não é possível remover um usuário que possui empréstimos ativos."
            );
        }

        if (usuario.temMulta()) {
            throw new OperacaoInvalidaException("Não é possível remover um usuário que possui multa pendente.");
        }

        UsuarioDAO.remover(id);
    }

    private static void validarDados(String nome, String matricula)
            throws OperacaoInvalidaException {

        if (nome == null || nome.isBlank() ||
            matricula == null || matricula.isBlank()) {

            throw new OperacaoInvalidaException(
                "Nome e matrícula são obrigatórios."
            );
        }
    }

    private static void validarTipo(String tipo)
            throws OperacaoInvalidaException {

        if (tipo == null ||
            (!tipo.trim().equalsIgnoreCase("Aluno") &&
             !tipo.trim().equalsIgnoreCase("Professor"))) {

            throw new OperacaoInvalidaException(
                "O tipo de usuário deve ser Aluno ou Professor."
            );
        }
    }

    private static void validarMatriculaLivre(String matricula, int idIgnorado)
            throws OperacaoInvalidaException, PersistenciaException {

        for (Usuario usuario : UsuarioDAO.listar()) {
            if (usuario.getId() != idIgnorado &&
                usuario.getMatricula().equalsIgnoreCase(matricula.trim())) {

                throw new OperacaoInvalidaException(
                    "Já existe um usuário cadastrado com a matrícula " +
                    matricula.trim() + "."
                );
            }
        }
    }

    public static ArrayList<Usuario> filtrarUsuarios(ArrayList<Usuario> todos, FiltroUsuarios filtro) throws PersistenciaException {
        if (todos == null) {
            todos = getUsuarios();
        }

        if (filtro == null || filtro == FiltroUsuarios.TODOS) {
            return todos;
        }

        ArrayList<Usuario> usuarios = new ArrayList<>();

        switch (filtro) {
            case COM_EMPRESTIMOS:
                for (Usuario usuario : todos) {
                    if (usuario.getLimite() > 0) {
                        usuarios.add(usuario);
                    }
                }
                return usuarios;

            case SEM_EMPRESTIMOS:
                for (Usuario usuario : todos) {
                    if (usuario.getLimite() == 0) {
                        usuarios.add(usuario);
                    }
                }
                return usuarios;

            case NO_LIMITE:
                for (Usuario usuario : todos) {
                    if (!usuario.temLimite()) {
                        usuarios.add(usuario);
                    }
                }
                return usuarios;

            case COM_MULTA:
                for (Usuario usuario : todos) {
                    if (usuario.temMulta()) {
                        usuarios.add(usuario);
                    }
                }
                return usuarios;
        }

        return usuarios;
    }

    public static void quitarMulta(int id)
            throws RegistroNaoEncontradoException, OperacaoInvalidaException, PersistenciaException {
        Usuario usuario = buscarUsuario(id);

        if (!usuario.temMulta()) {
            throw new OperacaoInvalidaException("Este usuário não possui multa pendente.");
        }

        usuario.quitarMulta();
        UsuarioDAO.atualizar(usuario);
    }
}