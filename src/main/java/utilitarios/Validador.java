package utilitarios;

import excecoes.OperacaoInvalidaException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class Validador {

    private static final DateTimeFormatter FORMATO_DATA_ESTRITO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static String validarTextoObrigatorio(String valor, String nomeCampo) throws OperacaoInvalidaException {
        if (valor == null || valor.isBlank()) {
            throw new OperacaoInvalidaException("O campo " + nomeCampo + " é obrigatório.");
        }
        return valor.trim().replaceAll("\\s+", " ");
    }

    public static String validarNomePessoa(String nome, String nomeCampo) throws OperacaoInvalidaException {
        String limpo = validarTextoObrigatorio(nome, nomeCampo);

        if (limpo.matches(".*\\d.*")) {
            throw new OperacaoInvalidaException("O campo " + nomeCampo + " não pode conter números.");
        }

        if (!limpo.matches("^[\\p{L} .'-]+$")) {
            throw new OperacaoInvalidaException("O campo " + nomeCampo + " contém caracteres inválidos.");
        }

        int qtdLetras = 0;
        for (int i = 0; i < limpo.length(); i++) {
            if (Character.isLetter(limpo.charAt(i))) {
                qtdLetras++;
            }
        }
        if (qtdLetras < 2) {
            throw new OperacaoInvalidaException("O campo " + nomeCampo + " deve conter pelo menos 2 letras.");
        }

        return limpo;
    }

    public static String validarNomePessoaOpcional(String nome, String nomeCampo) throws OperacaoInvalidaException {
        if (nome == null || nome.isBlank()) {
            return null;
        }

        String limpo = nome.trim().replaceAll("\\s+", " ");

        if (limpo.matches(".*\\d.*")) {
            throw new OperacaoInvalidaException("O campo " + nomeCampo + " não pode conter números.");
        }

        if (!limpo.matches("^[\\p{L} .'-]+$")) {
            throw new OperacaoInvalidaException("O campo " + nomeCampo + " contém caracteres inválidos.");
        }

        return limpo;
    }

    public static String validarTituloLivro(String titulo) throws OperacaoInvalidaException {
        String limpo = validarTextoObrigatorio(titulo, "Título");

        if (!limpo.matches(".*[\\p{L}\\d].*")) {
            throw new OperacaoInvalidaException("O Título deve conter letras ou números.");
        }

        return limpo;
    }

    public static String validarMatricula(String matricula) throws OperacaoInvalidaException {
        String limpo = validarTextoObrigatorio(matricula, "Matrícula");

        if (!limpo.matches("^[A-Za-z0-9-]+$") || limpo.startsWith("-") || limpo.endsWith("-")) {
            throw new OperacaoInvalidaException("A Matrícula deve conter apenas letras, números e hífen (sem espaços ou símbolos).");
        }

        if (limpo.length() < 3 || limpo.length() > 20) {
            throw new OperacaoInvalidaException("A Matrícula deve ter entre 3 e 20 caracteres.");
        }

        return limpo;
    }

    public static String validarMatriculaBusca(String matricula) throws OperacaoInvalidaException {
        if (matricula == null || matricula.isBlank()) {
            return null;
        }

        String limpo = matricula.trim();
        if (!limpo.matches("^[A-Za-z0-9-]+$")) {
            throw new OperacaoInvalidaException("A Matrícula na busca deve conter apenas letras, números e hífen.");
        }

        return limpo;
    }

    public static String validarTipoUsuario(String tipo) throws OperacaoInvalidaException {
        if (tipo == null
                || (!tipo.trim().equalsIgnoreCase("Aluno")
                && !tipo.trim().equalsIgnoreCase("Professor"))) {
            throw new OperacaoInvalidaException("Selecione o tipo de usuário: Aluno ou Professor.");
        }

        return tipo.trim().equalsIgnoreCase("Professor") ? "Professor" : "Aluno";
    }

    public static String validarIsbn(String isbn) throws OperacaoInvalidaException {
        String original = validarTextoObrigatorio(isbn, "ISBN");

        if (!original.matches("^[0-9Xx -]+$")) {
            throw new OperacaoInvalidaException("O ISBN contém caracteres inválidos.");
        }

        String limpo = original.replace("-", "").replace(" ", "").toUpperCase();

        if (limpo.length() == 10) {
            if (!isIsbn10Valido(limpo)) {
                throw new OperacaoInvalidaException("ISBN-10 inválido. Verifique os dígitos informados.");
            }
            return original;
        }

        if (limpo.length() == 13) {
            if (!isIsbn13Valido(limpo)) {
                throw new OperacaoInvalidaException("ISBN-13 inválido. Verifique os dígitos informados.");
            }
            return original;
        }

        throw new OperacaoInvalidaException("ISBN inválido. Informe um ISBN-10 (10 dígitos) ou ISBN-13 (13 dígitos) válido.");
    }

    public static String validarIsbnBusca(String isbn) throws OperacaoInvalidaException {
        if (isbn == null || isbn.isBlank()) {
            return null;
        }

        String original = isbn.trim();
        if (!original.matches("^[0-9Xx -]+$")) {
            throw new OperacaoInvalidaException("O ISBN na busca contém caracteres inválidos.");
        }

        String limpo = original.replace("-", "").replace(" ", "");
        if (limpo.isEmpty() || limpo.length() > 13) {
            throw new OperacaoInvalidaException("O ISBN na busca deve ter no máximo 13 dígitos.");
        }

        return limpo;
    }

    private static boolean isIsbn10Valido(String isbn10) {
        if (isbn10.equals("0000000000")) {
            return false;
        }

        int soma = 0;
        for (int i = 0; i < 10; i++) {
            char c = isbn10.charAt(i);
            int valor;

            if (i == 9 && c == 'X') {
                valor = 10;
            } else if (Character.isDigit(c)) {
                valor = c - '0';
            } else {
                return false;
            }

            soma += (10 - i) * valor;
        }

        return soma % 11 == 0;
    }

    private static boolean isIsbn13Valido(String isbn13) {
        if (!isbn13.startsWith("978") && !isbn13.startsWith("979")) {
            return false;
        }

        int soma = 0;
        for (int i = 0; i < 13; i++) {
            char c = isbn13.charAt(i);
            if (!Character.isDigit(c)) {
                return false;
            }

            int digito = c - '0';
            int peso = (i % 2 == 0) ? 1 : 3;
            soma += digito * peso;
        }

        return soma % 10 == 0;
    }

    public static int validarIdPositivo(String textoId, String nomeCampo) throws OperacaoInvalidaException {
        String limpo = validarTextoObrigatorio(textoId, nomeCampo);
        try {
            int id = Integer.parseInt(limpo);
            if (id < 1) {
                throw new OperacaoInvalidaException("O campo " + nomeCampo + " deve ser um número inteiro maior que zero.");
            }
            return id;
        } catch (NumberFormatException e) {
            throw new OperacaoInvalidaException("O campo " + nomeCampo + " deve ser um número inteiro maior que zero.");
        }
    }

    public static Integer validarIdOpcional(String textoId, String nomeCampo) throws OperacaoInvalidaException {
        if (textoId == null || textoId.isBlank()) {
            return null;
        }
        return validarIdPositivo(textoId, nomeCampo);
    }

    public static int validarEstoque(int quantidade) throws OperacaoInvalidaException {
        if (quantidade < 0) {
            throw new OperacaoInvalidaException("O estoque não pode ser negativo.");
        }
        return quantidade;
    }

    public static LocalDate validarData(String textoData, String nomeCampo) throws OperacaoInvalidaException {
        String limpo = validarTextoObrigatorio(textoData, nomeCampo);
        try {
            return LocalDate.parse(limpo, FORMATO_DATA_ESTRITO);
        } catch (DateTimeParseException e) {
            throw new OperacaoInvalidaException("Data inválida em " + nomeCampo + ". Use o formato dd/mm/aaaa (ex: 03/12/2026).");
        }
    }

    public static void validarPeriodo(LocalDate inicio, LocalDate fim) throws OperacaoInvalidaException {
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new OperacaoInvalidaException("A data inicial não pode ser maior que a data final.");
        }
    }
}