package dev.arcanus.api_store.legacy.usuario;

import dev.arcanus.api_store.domain.exceptions.ResourceNotFoundCustomException;
import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;
import dev.arcanus.api_store.legacy.loja.LojaService;
import dev.arcanus.api_store.modules.store.entities.Loja;
import dev.arcanus.api_store.legacy.usuario.dto.UsuarioRequest;
import dev.arcanus.api_store.legacy.usuario.dto.UsuarioResponse;
import dev.arcanus.api_store.modules.auth.value_objects.Role;
import dev.arcanus.api_store.legacy.usuario.entity.Usuario;
import dev.arcanus.api_store.legacy.usuario.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final LojaService lojas;
    private final PasswordEncoder senhas;

    public UsuarioService(UsuarioRepository usuarios, LojaService lojas, PasswordEncoder senhas) {
        this.usuarios = usuarios;
        this.lojas = lojas;
        this.senhas = senhas;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarios.findAll(Sort.by("nome")).stream().map(this::resposta).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(UUID id) {
        return resposta(obrigatorio(id));
    }

    @Transactional
    public UsuarioResponse criar(UsuarioRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new RegraNegocioException("email-duplicado", "Já existe um usuário com este e-mail.");
        }
        if (request.papel() == Role.LOJISTA && request.lojaId() == null) {
            throw new RegraNegocioException("loja-obrigatoria", "Usuário LOJISTA exige uma loja.");
        }

        Loja loja = request.lojaId() == null ? null : lojas.obrigatoria(request.lojaId());

        Usuario usuario = new Usuario();
        usuario.setNome(request.nome().trim());
        usuario.setEmail(email);
        usuario.setSenhaHash(senhas.encode(request.senha()));
        usuario.setPapel(request.papel());
        usuario.setLoja(loja);
        usuario.setAtivo(true);
        return resposta(usuarios.save(usuario));
    }

    @Transactional
    public void redefinirSenha(UUID id, String senha) {
        Usuario usuario = obrigatorio(id);
        usuario.setSenhaHash(senhas.encode(senha));
        usuario.setTrocaSenhaObrigatoria(false);
        usuarios.save(usuario);
    }

    @Transactional
    public UsuarioResponse alterarStatus(UUID id, boolean ativo) {
        Usuario usuario = obrigatorio(id);
        usuario.setAtivo(ativo);
        return resposta(usuarios.save(usuario));
    }

    public Usuario obrigatorio(UUID id) {
        return usuarios.findById(id).orElseThrow(() -> new ResourceNotFoundCustomException("Usuário", id));
    }

    public UsuarioResponse resposta(Usuario usuario) {
        Loja loja = usuario.getLoja();
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPapel(),
                usuario.isAtivo(),
                loja == null ? null : loja.getId(),
                loja == null ? null : loja.getNome(),
                usuario.getCriadoEm());
    }
}
