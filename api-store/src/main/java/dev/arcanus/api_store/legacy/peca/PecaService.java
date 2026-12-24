package dev.arcanus.api_store.legacy.peca;

import dev.arcanus.api_store.legacy.arquivo.ArmazenamentoArquivos;
import dev.arcanus.api_store.legacy.catalogo.CatalogoService;
import dev.arcanus.api_store.legacy.catalogo.entity.Catalogo;
import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoStatus;
import dev.arcanus.api_store.legacy.categoria.CategoriaService;
import dev.arcanus.api_store.legacy.categoria.entity.Categoria;
import dev.arcanus.api_store.domain.exceptions.ResourceNotFoundCustomException;
import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;
import dev.arcanus.api_store.legacy.peca.dto.PecaRequest;
import dev.arcanus.api_store.legacy.peca.dto.PecaResponse;
import dev.arcanus.api_store.legacy.peca.entity.Peca;
import dev.arcanus.api_store.legacy.peca.repository.PecaRepository;
import dev.arcanus.api_store.legacy.usuario.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PecaService {

    private final PecaRepository pecas;
    private final CatalogoService catalogos;
    private final CategoriaService categorias;
    private final UsuarioRepository usuarios;
    private final ArmazenamentoArquivos armazenamento;

    public PecaService(PecaRepository pecas, CatalogoService catalogos, CategoriaService categorias,
                       UsuarioRepository usuarios, ArmazenamentoArquivos armazenamento) {
        this.pecas = pecas;
        this.catalogos = catalogos;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.armazenamento = armazenamento;
    }

    @Transactional(readOnly = true)
    public Page<PecaResponse> listar(UUID lojaId, UUID catalogoId, String busca, Pageable pageable) {
        catalogos.obrigatorio(lojaId, catalogoId);
        var pagina = busca == null || busca.isBlank()
                ? pecas.findByCatalogoId(catalogoId, pageable)
                : pecas.findByCatalogoIdAndCodigoContainingIgnoreCase(catalogoId, busca.trim(), pageable);
        return pagina.map(this::resposta);
    }

    @Transactional
    public PecaResponse criar(UUID lojaId, UUID catalogoId, PecaRequest request, UUID usuarioId) {
        Catalogo catalogo = catalogos.obrigatorio(lojaId, catalogoId);
        if (catalogo.getStatus() == CatalogoStatus.FECHADO || catalogo.getStatus() == CatalogoStatus.CANCELADO) {
            throw new RegraNegocioException("catalogo-imutavel",
                    "Catálogo fechado ou cancelado não aceita novas peças.");
        }
        Categoria categoria = categorias.obrigatoria(lojaId, request.categoriaId());

        String codigo = normalizarCodigo(request.codigo());
        String cor = request.cor().trim();
        String tamanho = normalizarCodigo(request.tamanho());

        pecas.findByCatalogoIdAndCodigoIgnoreCaseAndCorIgnoreCaseAndTamanhoIgnoreCase(
                        catalogoId, codigo, cor, tamanho)
                .ifPresent(existente -> {
                    throw new RegraNegocioException("peca-duplicada",
                            "Já existe uma peça com este código, cor e tamanho neste catálogo.");
                });

        Peca peca = new Peca();
        peca.setCatalogo(catalogo);
        peca.setCategoria(categoria);
        peca.setCodigo(codigo);
        peca.setCor(cor);
        peca.setTamanho(tamanho);
        peca.setCusto(request.custo());
        peca.setCriadoPor(usuarios.getReferenceById(usuarioId));
        return resposta(pecas.save(peca));
    }

    @Transactional
    public PecaResponse atualizar(UUID lojaId, UUID pecaId, PecaRequest request) {
        Peca peca = obrigatoria(lojaId, pecaId);
        Categoria categoria = categorias.obrigatoria(lojaId, request.categoriaId());
        peca.setCategoria(categoria);
        peca.setCodigo(normalizarCodigo(request.codigo()));
        peca.setCor(request.cor().trim());
        peca.setTamanho(normalizarCodigo(request.tamanho()));
        peca.setCusto(request.custo());
        return resposta(pecas.save(peca));
    }

    @Transactional
    public void remover(UUID lojaId, UUID pecaId) {
        Peca peca = obrigatoria(lojaId, pecaId);
        if (peca.getFotoChave() != null) {
            armazenamento.excluir(peca.getFotoChave());
        }
        pecas.delete(peca);
    }

    @Transactional
    public PecaResponse definirFoto(UUID lojaId, UUID pecaId, String chave) {
        Peca peca = obrigatoria(lojaId, pecaId);
        if (peca.getFotoChave() != null) {
            armazenamento.excluir(peca.getFotoChave());
        }
        peca.setFotoChave(chave);
        return resposta(pecas.save(peca));
    }

    public Peca obrigatoria(UUID lojaId, UUID pecaId) {
        return pecas.findByIdAndCatalogoLojaId(pecaId, lojaId)
                .orElseThrow(() -> new ResourceNotFoundCustomException("Peça", pecaId));
    }

    public PecaResponse resposta(Peca peca) {
        String fotoUrl = peca.getFotoChave() == null ? null : armazenamento.url(peca.getFotoChave());
        return PecaResponse.de(peca, fotoUrl);
    }

    private String normalizarCodigo(String valor) {
        return valor.trim().toUpperCase();
    }
}
