package dev.arcanus.api_store.legacy.peca;

import dev.arcanus.api_store.legacy.arquivo.ArquivoService;
import dev.arcanus.api_store.legacy.comum.CurrentUser;
import dev.arcanus.api_store.legacy.peca.dto.PecaRequest;
import dev.arcanus.api_store.legacy.peca.dto.PecaResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pecas")
public class PecaController {

    private final PecaService pecas;
    private final ArquivoService arquivos;

    public PecaController(PecaService pecas, ArquivoService arquivos) {
        this.pecas = pecas;
        this.arquivos = arquivos;
    }

    @PutMapping("/{id}")
    public PecaResponse atualizar(@PathVariable UUID id, @Valid @RequestBody PecaRequest request,
                                  CurrentUser atual) {
        return pecas.atualizar(atual.lojaObrigatoria(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable UUID id, CurrentUser atual) {
        pecas.remover(atual.lojaObrigatoria(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PecaResponse enviarFoto(@PathVariable UUID id,
                                   @RequestPart("arquivo") MultipartFile arquivo,
                                   CurrentUser atual) {
        return arquivos.definirFotoDaPeca(atual.lojaObrigatoria(), id, arquivo);
    }
}
