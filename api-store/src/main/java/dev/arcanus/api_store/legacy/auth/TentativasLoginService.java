package dev.arcanus.api_store.legacy.auth;

import dev.arcanus.api_store.legacy.comum.ContaBloqueadaException;
import dev.arcanus.api_store.application.config.SegurancaProperties;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Contador de tentativas de login em memória. Suficiente para a v1 de instância única.
 */
@Component
public class TentativasLoginService {

    private record Estado(int falhas, Instant ultimaFalha, Instant bloqueadoAte) {
    }

    private final Map<String, Estado> estados = new ConcurrentHashMap<>();
    private final SegurancaProperties propriedades;

    public TentativasLoginService(SegurancaProperties propriedades) {
        this.propriedades = propriedades;
    }

    public void verificarBloqueio(String chave) {
        Estado estado = estados.get(chave);
        if (estado != null && estado.bloqueadoAte() != null && estado.bloqueadoAte().isAfter(Instant.now())) {
            throw new ContaBloqueadaException(
                    "Muitas tentativas de acesso. Tente novamente em alguns minutos.");
        }
    }

    public void registrarFalha(String chave) {
        Instant agora = Instant.now();
        estados.compute(chave, (k, atual) -> {
            if (atual == null
                    || (atual.bloqueadoAte() != null && !atual.bloqueadoAte().isAfter(agora))
                    || atual.ultimaFalha().plus(propriedades.janelaTentativas()).isBefore(agora)) {
                atual = new Estado(0, agora, null);
            }
            int falhas = atual.falhas() + 1;
            Instant bloqueadoAte = falhas >= propriedades.tentativasLogin()
                    ? agora.plus(propriedades.bloqueio())
                    : null;
            return new Estado(falhas, agora, bloqueadoAte);
        });
    }

    public void limpar(String chave) {
        estados.remove(chave);
    }
}
