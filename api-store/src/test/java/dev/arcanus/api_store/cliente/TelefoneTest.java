package dev.arcanus.api_store.cliente;

import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;
import dev.arcanus.api_store.legacy.cliente.Telefone;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TelefoneTest {

    @Test
    void normalizaCelularComMascara() {
        assertThat(Telefone.normalizar("(61) 99999-0000")).isEqualTo("+5561999990000");
    }

    @Test
    void normalizaCelularComCodigoDoPais() {
        assertThat(Telefone.normalizar("+55 61 99999-0000")).isEqualTo("+5561999990000");
        assertThat(Telefone.normalizar("5561999990000")).isEqualTo("+5561999990000");
    }

    @Test
    void normalizaApenasDigitos() {
        assertThat(Telefone.normalizar("61999990000")).isEqualTo("+5561999990000");
    }

    @Test
    void rejeitaTelefoneFixo() {
        assertThatThrownBy(() -> Telefone.normalizar("(61) 3333-4444"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("celular");
    }

    @Test
    void rejeitaNumeroCurto() {
        assertThatThrownBy(() -> Telefone.normalizar("99999-0000"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("DDD");
    }

    @Test
    void rejeitaDddInexistente() {
        assertThatThrownBy(() -> Telefone.normalizar("(20) 99999-0000"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("DDD inválido");
    }

    @Test
    void formataParaExibicao() {
        assertThat(Telefone.formatar("+5561999990000")).isEqualTo("(61) 99999-0000");
    }
}
