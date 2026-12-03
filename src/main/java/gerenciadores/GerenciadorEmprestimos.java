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
            throws LivroIndisponivelException, LimiteEmprestimosException, MultaPendenteException, PersistenciaException, RegistroNaoEncontradoException {
        if (usuario.temMulta()) {
            throw new MultaPendenteException(String.format(
                    "O usuário possui multa pendente de R$ %.2f e não pode pegar outro livro.",
                    usuario.getMultaPendente()
            ));
        }

        for (Emprestimo e : EmprestimoDAO.listar()) {
            if (e.getUsuario().getId() == usuario.getId() && e.estaAberto() && e.estaAtrasado()) {
                throw new MultaPendenteException(String.format(
                        "O usuário possui um empréstimo em atraso (ID %d) com multa acumulada de R$ %.2f.",
                        e.getId(), e.calcMulta()
                ));
            }
        }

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

        public static ArrayList<Emprestimo> buscarPorPeriodo(LocalDate dataInicio, LocalDate dataFim)
            throws PersistenciaException, RegistroNaoEncontradoException {
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            throw new IllegalArgumentException("A data inicial não pode ser maior que a data final.");
        }

        ArrayList<Emprestimo> resultado = new ArrayList<>();
        for (Emprestimo emprestimo : getEmprestimos()) {
            LocalDate data = emprestimo.getDataEmprestimo();
            boolean aposInicio = (dataInicio == null) || !data.isBefore(dataInicio);
            boolean antesFim = (dataFim == null) || !data.isAfter(dataFim);

            if (aposInicio && antesFim) {
                resultado.add(emprestimo);
            }
        }
        return resultado;
    }
}