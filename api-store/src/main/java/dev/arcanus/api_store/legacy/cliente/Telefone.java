package dev.arcanus.api_store.legacy.cliente;

import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;

import java.util.Set;

/**
 * Normalização e validação de telefone celular brasileiro.
 */
public final class Telefone {

    private static final Set<Integer> DDDS = Set.of(
            11, 12, 13, 14, 15, 16, 17, 18, 19,
            21, 22, 24, 27, 28,
            31, 32, 33, 34, 35, 37, 38,
            41, 42, 43, 44, 45, 46, 47, 48, 49,
            51, 53, 54, 55,
            61, 62, 63, 64, 65, 66, 67, 68, 69,
            71, 73, 74, 75, 77, 79,
            81, 82, 83, 84, 86, 87, 88, 89,
            91, 92, 93, 94, 95, 96, 97, 98, 99);

    private Telefone() {
    }

    /**
     * Aceita formatos como {@code (61) 99999-0000} ou {@code +55 61 99999-0000}
     * e devolve o formato E.164 {@code +5561999990000}.
     */
    public static String normalizar(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            throw new RegraNegocioException("telefone-invalido", "Informe um telefone celular.");
        }
        String digitos = entrada.replaceAll("\\D", "");
        if (digitos.length() > 11 && digitos.startsWith("55")) {
            digitos = digitos.substring(2);
        }
        if (digitos.length() != 11) {
            throw new RegraNegocioException("telefone-invalido",
                    "Informe um celular com DDD e 9 dígitos. Exemplo: (61) 99999-0000.");
        }
        int ddd = Integer.parseInt(digitos.substring(0, 2));
        if (!DDDS.contains(ddd)) {
            throw new RegraNegocioException("telefone-invalido", "DDD inválido: " + ddd + ".");
        }
        if (digitos.charAt(2) != '9') {
            throw new RegraNegocioException("telefone-invalido",
                    "Informe um celular (o número deve começar com 9).");
        }
        return "+55" + digitos;
    }

    public static String formatar(String e164) {
        if (e164 == null || e164.length() != 14 || !e164.startsWith("+55")) {
            return e164;
        }
        String d = e164.substring(3);
        return "(%s) %s-%s".formatted(d.substring(0, 2), d.substring(2, 7), d.substring(7));
    }
}
