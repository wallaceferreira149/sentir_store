package dev.arcanus.api_store.legacy.categoria;

import dev.arcanus.api_store.legacy.categoria.dto.CategoriaRequest;
import dev.arcanus.api_store.legacy.categoria.dto.CategoriaResponse;
import dev.arcanus.api_store.legacy.categoria.dto.StatusCategoriaRequest;
import dev.arcanus.api_store.legacy.comum.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {

    private final CategoriaService categorias;

    public CategoriaController(CategoriaService categorias) {
        this.categorias = categorias;
    }

    @GetMapping
    public List<CategoriaResponse> listar(CurrentUser atual) {
        return categorias.listar(atual.lojaObrigatoria());
    }

    @PostMapping
    public ResponseEntity<CategoriaResponse> criar(@Valid @RequestBody CategoriaRequest request,
                                                   CurrentUser atual, UriComponentsBuilder uri) {
        CategoriaResponse criada = categorias.criar(atual.lojaObrigatoria(), request);
        return ResponseEntity.created(uri.path("/api/v1/categorias/{id}").buildAndExpand(criada.id()).toUri())
                .body(criada);
    }

    @PutMapping("/{id}")
    public CategoriaResponse renomear(@PathVariable UUID id, @Valid @RequestBody CategoriaRequest request,
                                      CurrentUser atual) {
        return categorias.renomear(atual.lojaObrigatoria(), id, request);
    }

    @PatchMapping("/{id}/status")
    public CategoriaResponse alterarStatus(@PathVariable UUID id,
                                           @Valid @RequestBody StatusCategoriaRequest request,
                                           CurrentUser atual) {
        return categorias.alterarStatus(atual.lojaObrigatoria(), id, request.ativo());
    }
}
