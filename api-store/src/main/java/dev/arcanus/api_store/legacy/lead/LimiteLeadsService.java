package dev.arcanus.api_store.legacy.lead;

import dev.arcanus.api_store.legacy.comum.MuitasRequisicoesException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limite de envios de lead por IP, em memória. Suficiente para a v1 de instância única.
 */
@Component
public class LimiteLeadsService {

    private static final int MAXIMO = 5;
    private static final Duration JANELA = Duration.ofMinutes(10);

    private record Estado(Instant inicio, int contagem) {
    }

    private final Map<String, Estado> estados = new ConcurrentHashMap<>();

    public void verificar(String ip) {
        Instant agora = Instant.now();
        Estado estado = estados.compute(ip == null ? "desconhecido" : ip, (chave, atual) -> {
            if (atual == null || atual.inicio().plus(JANELA).isBefore(agora)) {
                return new Estado(agora, 1);
            }
            return new Estado(atual.inicio(), atual.contagem() + 1);
        });

        if (estado.contagem() > MAXIMO) {
            throw new MuitasRequisicoesException(
                    "Muitos envios deste endereço. Aguarde alguns minutos e tente novamente.");
        }
    }
}
