package model;

import java.util.Locale;

/*
 * Os valores ficam em double (como no começo do projeto), mas toda soma e divisão é feita em
 * centavos, com long. Somar double direto dá erro de arredondamento: 0.1 + 0.2 dá
 * 0.30000000000000004, e a divisão de R$ 100,00 por 3 não fecharia em R$ 100,00.
 */
public class Moeda {

    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");

    private Moeda() {
    }

    public static long centavos(double valor) {
        return Math.round(valor * 100);
    }

    public static double reais(long centavos) {
        return centavos / 100.0;
    }

    // 1234.5 -> "R$ 1.234,50"
    public static String formatar(double valor) {
        return "R$ " + formatarSemSimbolo(valor);
    }

    // 1234.5 -> "1.234,50"
    public static String formatarSemSimbolo(double valor) {
        return String.format(BRASIL, "%,.2f", reais(centavos(valor)));
    }

    // Converte o que foi digitado na tela. Aceita "70", "70,5", "70.50" e "1.234,56".
    // O campo é usado na mensagem de erro (ex.: "orçamento", "valor da despesa").
    public static double converter(String texto, String campo) throws DadosInvalidosException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new DadosInvalidosException("Informe o " + campo + ".");
        }
        String numero = texto.trim().replace("R$", "").trim();
        if (numero.contains(",")) {
            numero = numero.replace(".", "").replace(",", ".");
        }
        if (!numero.matches("-?\\d+(\\.\\d+)?")) {
            throw new DadosInvalidosException("O " + campo + " precisa ser um número, por exemplo 70,00.");
        }
        int ponto = numero.indexOf('.');
        if (ponto >= 0 && numero.length() - ponto - 1 > 2) {
            throw new DadosInvalidosException("O " + campo + " pode ter no máximo duas casas decimais.");
        }
        return Double.parseDouble(numero);
    }
}
