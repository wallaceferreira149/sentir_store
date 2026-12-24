package dev.arcanus.api_store.legacy.comum;

import java.util.List;

/**
 * Contrato padrão de listagem paginada.
 */
public record PaginaResponse<T>(List<T> itens, int pagina, int tamanho, long total) {

    public static <T> PaginaResponse<T> de(org.springframework.data.domain.Page<T> page) {
        return new PaginaResponse<>(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements());
    }
}
