package dev.arcanus.api_store.legacy.cliente;

import dev.arcanus.api_store.legacy.cliente.dto.ClienteAtualizacaoRequest;
import dev.arcanus.api_store.legacy.cliente.dto.ClienteDetalheResponse;
import dev.arcanus.api_store.legacy.cliente.dto.ClienteRequest;
import dev.arcanus.api_store.legacy.cliente.dto.ClienteResponse;
import dev.arcanus.api_store.legacy.cliente.dto.CodigoAcessoResponse;
import dev.arcanus.api_store.legacy.cliente.dto.EnderecoRequest;
import dev.arcanus.api_store.legacy.cliente.dto.EnderecoResponse;
import dev.arcanus.api_store.legacy.comum.CurrentUser;
import dev.arcanus.api_store.legacy.comum.PaginaResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/clientes")
public class ClienteController {

    private final ClienteService clientes;

    public ClienteController(ClienteService clientes) {
        this.clientes = clientes;
    }

    @GetMapping
    public PaginaResponse<ClienteResponse> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho,
            CurrentUser atual) {
        var pageable = PageRequest.of(Math.max(pagina, 0), Math.clamp(tamanho, 1, 100), Sort.by("nome"));
        return PaginaResponse.de(clientes.listar(atual.lojaObrigatoria(), busca, pageable));
    }

    @GetMapping("/{id}")
    public ClienteDetalheResponse detalhar(@PathVariable UUID id, CurrentUser atual) {
        return clientes.detalhar(atual.lojaObrigatoria(), id);
    }

    @PostMapping
    public ResponseEntity<ClienteDetalheResponse> criar(@Valid @RequestBody ClienteRequest request,
                                                        CurrentUser atual,
                                                        UriComponentsBuilder uri) {
        ClienteDetalheResponse criada = clientes.criar(atual.lojaObrigatoria(), request);
        return ResponseEntity.created(uri.path("/api/v1/clientes/{id}").buildAndExpand(criada.id()).toUri())
                .body(criada);
    }

    @PutMapping("/{id}")
    public ClienteDetalheResponse atualizar(@PathVariable UUID id,
                                            @Valid @RequestBody ClienteAtualizacaoRequest request,
                                            CurrentUser atual) {
        return clientes.atualizar(atual.lojaObrigatoria(), id, request);
    }

    @PostMapping("/{id}/codigo-acesso")
    public CodigoAcessoResponse reemitirCodigo(@PathVariable UUID id, CurrentUser atual) {
        return clientes.reemitirCodigo(atual.lojaObrigatoria(), id);
    }

    @GetMapping("/{id}/enderecos")
    public List<EnderecoResponse> listarEnderecos(@PathVariable UUID id, CurrentUser atual) {
        return clientes.listarEnderecos(atual.lojaObrigatoria(), id);
    }

    @PostMapping("/{id}/enderecos")
    public ResponseEntity<EnderecoResponse> criarEndereco(@PathVariable UUID id,
                                                          @Valid @RequestBody EnderecoRequest request,
                                                          CurrentUser atual,
                                                          UriComponentsBuilder uri) {
        EnderecoResponse criado = clientes.criarEndereco(atual.lojaObrigatoria(), id, request);
        return ResponseEntity
                .created(uri.path("/api/v1/clientes/{id}/enderecos/{enderecoId}")
                        .buildAndExpand(id, criado.id()).toUri())
                .body(criado);
    }

    @PutMapping("/{id}/enderecos/{enderecoId}")
    public EnderecoResponse atualizarEndereco(@PathVariable UUID id,
                                              @PathVariable UUID enderecoId,
                                              @Valid @RequestBody EnderecoRequest request,
                                              CurrentUser atual) {
        return clientes.atualizarEndereco(atual.lojaObrigatoria(), id, enderecoId, request);
    }

    @DeleteMapping("/{id}/enderecos/{enderecoId}")
    public ResponseEntity<Void> removerEndereco(@PathVariable UUID id,
                                                @PathVariable UUID enderecoId,
                                                CurrentUser atual) {
        clientes.removerEndereco(atual.lojaObrigatoria(), id, enderecoId);
        return ResponseEntity.noContent().build();
    }
}
