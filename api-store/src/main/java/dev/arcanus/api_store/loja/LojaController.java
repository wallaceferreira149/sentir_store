package dev.arcanus.api_store.loja;

import dev.arcanus.api_store.loja.dto.LojaRequest;
import dev.arcanus.api_store.loja.dto.LojaResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/v1/lojas")
@PreAuthorize("hasRole('ADMIN')")
public class LojaController {

    private final LojaService lojas;

    public LojaController(LojaService lojas) {
        this.lojas = lojas;
    }

    @GetMapping
    public List<LojaResponse> listar() {
        return lojas.listar();
    }

    @GetMapping("/{id}")
    public LojaResponse buscar(@PathVariable UUID id) {
        return lojas.buscar(id);
    }

    @PostMapping
    public ResponseEntity<LojaResponse> criar(@Valid @RequestBody LojaRequest request, UriComponentsBuilder uri) {
        LojaResponse criada = lojas.criar(request);
        return ResponseEntity.created(uri.path("/api/v1/lojas/{id}").buildAndExpand(criada.id()).toUri()).body(criada);
    }

    @PutMapping("/{id}")
    public LojaResponse atualizar(@PathVariable UUID id, @Valid @RequestBody LojaRequest request) {
        return lojas.atualizar(id, request);
    }
}
