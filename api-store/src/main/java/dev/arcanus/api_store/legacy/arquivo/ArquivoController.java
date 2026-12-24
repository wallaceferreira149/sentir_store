package dev.arcanus.api_store.legacy.arquivo;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/arquivos")
public class ArquivoController {

    private final ArmazenamentoArquivos armazenamento;

    public ArquivoController(ArmazenamentoArquivos armazenamento) {
        this.armazenamento = armazenamento;
    }

    @GetMapping("/{chave}")
    public ResponseEntity<Resource> baixar(@PathVariable String chave) {
        byte[] conteudo = armazenamento.ler(chave);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(TiposArquivo.mimeDe(chave)))
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                .body(new ByteArrayResource(conteudo));
    }
}
