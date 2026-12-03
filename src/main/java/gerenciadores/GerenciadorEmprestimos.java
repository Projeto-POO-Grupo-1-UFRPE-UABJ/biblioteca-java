package gerenciadores;

import java.util.ArrayList;
import java.time.LocalDate;

import modelos.*;
import excecoes.*;
import dao.*;

public class GerenciadorEmprestimos {

    public static ArrayList<Emprestimo> getEmprestimos() throws PersistenciaException, RegistroNaoEncontradoException {
        return EmprestimoDAO.listar();
    }

    public static Emprestimo buscarEmprestimo(int id) throws RegistroNaoEncontradoException, PersistenciaException {
        return EmprestimoDAO.buscarPorId(id);
    }

    public static Emprestimo realizarEmprestimo(Usuario usuario, Livro livro)
            throws LivroIndisponivelException, LimiteEmprestimosException, PersistenciaException {
        Emprestimo emprestimo = new Emprestimo(0, usuario, livro);
        return EmprestimoDAO.registrarEmprestimo(emprestimo);
    }

    public static double encerrarEmprestimo(int id)
            throws RegistroNaoEncontradoException, EmprestimoEncerradoException, PersistenciaException {
        return encerrarEmprestimo(id, LocalDate.now());
    }

    public static double encerrarEmprestimo(int id, LocalDate dataDevolucao)
            throws RegistroNaoEncontradoException, EmprestimoEncerradoException, PersistenciaException {
        Emprestimo emprestimo = buscarEmprestimo(id);
        double multa = emprestimo.devolver(dataDevolucao);
        EmprestimoDAO.registrarDevolucao(emprestimo);
        return multa;
    }

    public static void apagarEmprestimo(int id)
            throws PersistenciaException, RegistroNaoEncontradoException, OperacaoInvalidaException {
        Emprestimo emprestimo = buscarEmprestimo(id);

        if (emprestimo.estaAberto()) {
            throw new OperacaoInvalidaException("Não é possível remover um empréstimo que ainda está em aberto.");
        }

        EmprestimoDAO.remover(emprestimo.getId());
    }
}