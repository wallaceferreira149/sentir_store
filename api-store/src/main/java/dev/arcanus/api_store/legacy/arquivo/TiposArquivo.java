package dev.arcanus.api_store.legacy.arquivo;

import java.util.Map;

/**
 * Restringe os tipos aceitos no upload e resolve o content-type na entrega.
 */
public final class TiposArquivo {

    private static final Map<String, String> MIME_POR_EXTENSAO = Map.of(
            "pdf", "application/pdf",
            "png", "image/png",
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "webp", "image/webp");

    private TiposArquivo() {
    }

    public static String extensaoDe(String mime) {
        return MIME_POR_EXTENSAO.entrySet().stream()
                .filter(e -> e.getValue().equalsIgnoreCase(mime))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Tipo de arquivo não permitido: " + mime));
    }

    public static String mimeDe(String chave) {
        int ponto = chave.lastIndexOf('.');
        if (ponto < 0) {
            return "application/octet-stream";
        }
        return MIME_POR_EXTENSAO.getOrDefault(chave.substring(ponto + 1).toLowerCase(), "application/octet-stream");
    }

    public static boolean permitido(String mime) {
        return MIME_POR_EXTENSAO.containsValue(mime);
    }
}
