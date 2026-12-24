package dev.arcanus.api_store.comum;

import dev.arcanus.api_store.legacy.comum.Preco;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PrecoTest {

    @Test
    void aplicaComissaoEArredondaParaCimaTerminandoEm90() {
        assertThat(Preco.comComissao(5000, new BigDecimal("15.00"))).isEqualTo(5790);
        assertThat(Preco.comComissao(1000, new BigDecimal("0.00"))).isEqualTo(1090);
        assertThat(Preco.comComissao(3333, new BigDecimal("12.50"))).isEqualTo(3790);
    }

    @Test
    void mantemValorQueJaTerminaEm90() {
        assertThat(Preco.comComissao(190, new BigDecimal("0.00"))).isEqualTo(190);
    }
}
