package dev.arcanus.api_store.legacy.fabricante;

import dev.arcanus.api_store.legacy.comum.CurrentUser;
import dev.arcanus.api_store.legacy.fabricante.dto.FabricanteRequest;
import dev.arcanus.api_store.legacy.fabricante.dto.FabricanteResponse;
import dev.arcanus.api_store.legacy.fabricante.dto.RepresentanteRequest;
import dev.arcanus.api_store.legacy.fabricante.dto.RepresentanteResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/fabricantes")
public class FabricanteController {

    private final FabricanteService fabricantes;

    public FabricanteController(FabricanteService fabricantes) {
        this.fabricantes = fabricantes;
    }

    @GetMapping
    public List<FabricanteResponse> listar(CurrentUser atual) {
        return fabricantes.listar(atual.lojaObrigatoria());
    }

    @GetMapping("/{id}")
    public FabricanteResponse buscar(@PathVariable UUID id, CurrentUser atual) {
        return fabricantes.buscar(atual.lojaObrigatoria(), id);
    }

    @PostMapping
    public ResponseEntity<FabricanteResponse> criar(@Valid @RequestBody FabricanteRequest request,
                                                    CurrentUser atual, UriComponentsBuilder uri) {
        FabricanteResponse criado = fabricantes.criar(atual.lojaObrigatoria(), request);
        return ResponseEntity.created(uri.path("/api/v1/fabricantes/{id}").buildAndExpand(criado.id()).toUri())
                .body(criado);
    }

    @PutMapping("/{id}")
    public FabricanteResponse atualizar(@PathVariable UUID id, @Valid @RequestBody FabricanteRequest request,
                                        CurrentUser atual) {
        return fabricantes.atualizar(atual.lojaObrigatoria(), id, request);
    }

    @GetMapping("/{id}/representantes")
    public List<RepresentanteResponse> listarRepresentantes(@PathVariable UUID id, CurrentUser atual) {
        return fabricantes.listarRepresentantes(atual.lojaObrigatoria(), id);
    }

    @PostMapping("/{id}/representantes")
    public ResponseEntity<RepresentanteResponse> criarRepresentante(@PathVariable UUID id,
                                                                   @Valid @RequestBody RepresentanteRequest request,
                                                                   CurrentUser atual,
                                                                   UriComponentsBuilder uri) {
        RepresentanteResponse criado = fabricantes.criarRepresentante(atual.lojaObrigatoria(), id, request);
        return ResponseEntity.created(uri.path("/api/v1/fabricantes/{id}/representantes/{repId}")
                .buildAndExpand(id, criado.id()).toUri()).body(criado);
    }

    @PutMapping("/{id}/representantes/{representanteId}")
    public RepresentanteResponse atualizarRepresentante(@PathVariable UUID id,
                                                        @PathVariable UUID representanteId,
                                                        @Valid @RequestBody RepresentanteRequest request,
                                                        CurrentUser atual) {
        return fabricantes.atualizarRepresentante(atual.lojaObrigatoria(), id, representanteId, request);
    }

    @DeleteMapping("/{id}/representantes/{representanteId}")
    public ResponseEntity<Void> removerRepresentante(@PathVariable UUID id,
                                                     @PathVariable UUID representanteId,
                                                     CurrentUser atual) {
        fabricantes.removerRepresentante(atual.lojaObrigatoria(), id, representanteId);
        return ResponseEntity.noContent().build();
    }
}
