package dev.arcanus.api_store.legacy.catalogo;

import dev.arcanus.api_store.legacy.arquivo.ArquivoService;
import dev.arcanus.api_store.legacy.catalogo.dto.ArquivoCatalogoResponse;
import dev.arcanus.api_store.legacy.catalogo.dto.CatalogoRequest;
import dev.arcanus.api_store.legacy.catalogo.dto.CatalogoResponse;
import dev.arcanus.api_store.legacy.catalogo.dto.LinkCatalogoResponse;
import dev.arcanus.api_store.legacy.catalogo.dto.StatusCatalogoRequest;
import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoStatus;
import dev.arcanus.api_store.legacy.catalogo.entity.TipoArquivo;
import dev.arcanus.api_store.legacy.comum.CurrentUser;
import dev.arcanus.api_store.legacy.comum.PaginaResponse;
import dev.arcanus.api_store.legacy.peca.PecaService;
import dev.arcanus.api_store.legacy.peca.dto.PecaRequest;
import dev.arcanus.api_store.legacy.peca.dto.PecaResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/catalogos")
public class CatalogoController {

    private final CatalogoService catalogos;
    private final PecaService pecas;
    private final ArquivoService arquivos;

    public CatalogoController(CatalogoService catalogos, PecaService pecas, ArquivoService arquivos) {
        this.catalogos = catalogos;
        this.pecas = pecas;
        this.arquivos = arquivos;
    }

    @GetMapping
    public PaginaResponse<CatalogoResponse> listar(
            @RequestParam(required = false) CatalogoStatus status,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho,
            CurrentUser atual) {
        var pageable = PageRequest.of(Math.max(pagina, 0), Math.clamp(tamanho, 1, 100),
                Sort.by(Sort.Direction.DESC, "criadoEm"));
        return PaginaResponse.de(catalogos.listar(atual.lojaObrigatoria(), status, pageable));
    }

    @GetMapping("/{id}")
    public CatalogoResponse detalhar(@PathVariable UUID id, CurrentUser atual) {
        return catalogos.detalhar(atual.lojaObrigatoria(), id);
    }

    @PostMapping
    public ResponseEntity<CatalogoResponse> criar(@Valid @RequestBody CatalogoRequest request,
                                                  CurrentUser atual, UriComponentsBuilder uri) {
        CatalogoResponse criado = catalogos.criar(atual.lojaObrigatoria(), request);
        return ResponseEntity.created(uri.path("/api/v1/catalogos/{id}").buildAndExpand(criado.id()).toUri())
                .body(criado);
    }

    @PutMapping("/{id}")
    public CatalogoResponse atualizar(@PathVariable UUID id, @Valid @RequestBody CatalogoRequest request,
                                      CurrentUser atual) {
        return catalogos.atualizar(atual.lojaObrigatoria(), id, request);
    }

    @PatchMapping("/{id}/status")
    public CatalogoResponse alterarStatus(@PathVariable UUID id,
                                          @Valid @RequestBody StatusCatalogoRequest request,
                                          CurrentUser atual) {
        return catalogos.alterarStatus(atual.lojaObrigatoria(), id, request.status());
    }

    @PostMapping("/{id}/link")
    public LinkCatalogoResponse gerarLink(@PathVariable UUID id, CurrentUser atual) {
        return catalogos.gerarLink(atual.lojaObrigatoria(), id);
    }

    @DeleteMapping("/{id}/link")
    public ResponseEntity<Void> revogarLink(@PathVariable UUID id, CurrentUser atual) {
        catalogos.revogarLink(atual.lojaObrigatoria(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/arquivos")
    public List<ArquivoCatalogoResponse> listarArquivos(@PathVariable UUID id, CurrentUser atual) {
        return arquivos.listar(atual.lojaObrigatoria(), id);
    }

    @PostMapping(value = "/{id}/arquivos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArquivoCatalogoResponse> anexarArquivo(
            @PathVariable UUID id,
            @RequestPart("arquivo") MultipartFile arquivo,
            @RequestParam(defaultValue = "PDF") TipoArquivo tipo,
            CurrentUser atual,
            UriComponentsBuilder uri) {
        ArquivoCatalogoResponse criado = arquivos.anexarAoCatarogo(atual.lojaObrigatoria(), id, arquivo, tipo);
        return ResponseEntity.created(uri.path("/api/v1/catalogos/{id}/arquivos/{arquivoId}")
                .buildAndExpand(id, criado.id()).toUri()).body(criado);
    }

    @DeleteMapping("/{id}/arquivos/{arquivoId}")
    public ResponseEntity<Void> removerArquivo(@PathVariable UUID id, @PathVariable UUID arquivoId,
                                               CurrentUser atual) {
        arquivos.remover(atual.lojaObrigatoria(), id, arquivoId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/pecas")
    public PaginaResponse<PecaResponse> listarPecas(
            @PathVariable UUID id,
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamanho,
            CurrentUser atual) {
        var pageable = PageRequest.of(Math.max(pagina, 0), Math.clamp(tamanho, 1, 200),
                Sort.by("codigo", "cor", "tamanho"));
        return PaginaResponse.de(pecas.listar(atual.lojaObrigatoria(), id, busca, pageable));
    }

    @PostMapping("/{id}/pecas")
    public ResponseEntity<PecaResponse> criarPeca(@PathVariable UUID id,
                                                  @Valid @RequestBody PecaRequest request,
                                                  CurrentUser atual,
                                                  UriComponentsBuilder uri) {
        PecaResponse criada = pecas.criar(atual.lojaObrigatoria(), id, request, atual.id());
        return ResponseEntity.created(uri.path("/api/v1/pecas/{pecaId}").buildAndExpand(criada.id()).toUri())
                .body(criada);
    }
}
