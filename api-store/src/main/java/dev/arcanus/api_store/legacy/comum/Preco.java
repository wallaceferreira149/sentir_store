package dev.arcanus.api_store.legacy.comum;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Regras de preço da loja. Ver ADR 0003.
 */
public final class Preco {

    private Preco() {
    }

    /**
     * Aplica a comissão sobre o custo e arredonda para cima até o próximo valor terminado em 90 centavos.
     * Exemplo: custo 50,00 e comissão 15% → 57,90.
     */
    public static long comComissao(long custoCentavos, BigDecimal comissaoPercentual) {
        if (custoCentavos < 0) {
            throw new IllegalArgumentException("Custo não pode ser negativo");
        }
        BigDecimal fator = BigDecimal.ONE.add(comissaoPercentual.divide(BigDecimal.valueOf(100)));
        long centavos = BigDecimal.valueOf(custoCentavos)
                .multiply(fator)
                .setScale(0, RoundingMode.CEILING)
                .longValueExact();
        long resto = centavos % 100;
        return resto <= 90 ? centavos - resto + 90 : centavos - resto + 190;
    }
}
