package dev.arcanus.api_store.legacy.usuario;

import dev.arcanus.api_store.legacy.comum.CurrentUser;
import dev.arcanus.api_store.legacy.usuario.dto.ResetSenhaRequest;
import dev.arcanus.api_store.legacy.usuario.dto.StatusUsuarioRequest;
import dev.arcanus.api_store.legacy.usuario.dto.UsuarioRequest;
import dev.arcanus.api_store.legacy.usuario.dto.UsuarioResponse;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/eu")
    public UsuarioResponse eu(CurrentUser atual) {
        return usuarios.buscar(atual.id());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UsuarioResponse> listar() {
        return usuarios.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse buscar(@PathVariable UUID id) {
        return usuarios.buscar(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioRequest request, UriComponentsBuilder uri) {
        UsuarioResponse criado = usuarios.criar(request);
        return ResponseEntity.created(uri.path("/api/v1/usuarios/{id}").buildAndExpand(criado.id()).toUri()).body(criado);
    }

    @PutMapping("/{id}/senha")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> redefinirSenha(@PathVariable UUID id, @Valid @RequestBody ResetSenhaRequest request) {
        usuarios.redefinirSenha(id, request.senha());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse alterarStatus(@PathVariable UUID id, @Valid @RequestBody StatusUsuarioRequest request) {
        return usuarios.alterarStatus(id, request.ativo());
    }
}
