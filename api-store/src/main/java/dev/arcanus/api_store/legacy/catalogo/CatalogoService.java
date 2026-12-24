package dev.arcanus.api_store.legacy.catalogo;

import dev.arcanus.api_store.legacy.auth.TokenService;
import dev.arcanus.api_store.legacy.catalogo.dto.CatalogoRequest;
import dev.arcanus.api_store.legacy.catalogo.dto.CatalogoResponse;
import dev.arcanus.api_store.legacy.catalogo.dto.LinkCatalogoResponse;
import dev.arcanus.api_store.legacy.catalogo.entity.Catalogo;
import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoLink;
import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoStatus;
import dev.arcanus.api_store.legacy.catalogo.repository.CatalogoLinkRepository;
import dev.arcanus.api_store.legacy.catalogo.repository.CatalogoRepository;
import dev.arcanus.api_store.domain.exceptions.ResourceNotFoundCustomException;
import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;
import dev.arcanus.api_store.legacy.fabricante.FabricanteService;
import dev.arcanus.api_store.legacy.fabricante.entity.Fabricante;
import dev.arcanus.api_store.legacy.loja.LojaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class CatalogoService {

    private static final Map<CatalogoStatus, Set<CatalogoStatus>> TRANSICOES = Map.of(
            CatalogoStatus.RASCUNHO, EnumSet.of(CatalogoStatus.ABERTO, CatalogoStatus.CANCELADO),
            CatalogoStatus.ABERTO, EnumSet.of(CatalogoStatus.EM_FECHAMENTO, CatalogoStatus.CANCELADO),
            CatalogoStatus.EM_FECHAMENTO, EnumSet.of(CatalogoStatus.FECHADO, CatalogoStatus.ABERTO,
                    CatalogoStatus.CANCELADO),
            CatalogoStatus.FECHADO, EnumSet.noneOf(CatalogoStatus.class),
            CatalogoStatus.CANCELADO, EnumSet.noneOf(CatalogoStatus.class));

    private static final Set<CatalogoStatus> STATUS_COM_LINK =
            EnumSet.of(CatalogoStatus.ABERTO, CatalogoStatus.EM_FECHAMENTO);

    private final CatalogoRepository catalogos;
    private final CatalogoLinkRepository links;
    private final FabricanteService fabricantes;
    private final LojaService lojas;
    private final TokenService tokens;
    private final SecureRandom aleatorio = new SecureRandom();
    private final String urlSite;

    public CatalogoService(CatalogoRepository catalogos, CatalogoLinkRepository links,
                           FabricanteService fabricantes, LojaService lojas, TokenService tokens,
                           @Value("${app.site.url}") String urlSite) {
        this.catalogos = catalogos;
        this.links = links;
        this.fabricantes = fabricantes;
        this.lojas = lojas;
        this.tokens = tokens;
        this.urlSite = urlSite.endsWith("/") ? urlSite.substring(0, urlSite.length() - 1) : urlSite;
    }

    @Transactional(readOnly = true)
    public Page<CatalogoResponse> listar(UUID lojaId, CatalogoStatus status, Pageable pageable) {
        var pagina = status == null
                ? catalogos.findByLojaId(lojaId, pageable)
                : catalogos.findByLojaIdAndStatus(lojaId, status, pageable);
        return pagina.map(CatalogoResponse::de);
    }

    @Transactional(readOnly = true)
    public CatalogoResponse detalhar(UUID lojaId, UUID id) {
        return CatalogoResponse.de(obrigatorio(lojaId, id));
    }

    @Transactional
    public CatalogoResponse criar(UUID lojaId, CatalogoRequest request) {
        Fabricante fabricante = fabricantes.obrigatorio(lojaId, request.fabricanteId());
        Catalogo catalogo = new Catalogo();
        catalogo.setLoja(lojas.obrigatoria(lojaId));
        catalogo.setFabricante(fabricante);
        aplicar(catalogo, request);
        catalogo.setStatus(CatalogoStatus.RASCUNHO);
        return CatalogoResponse.de(catalogos.save(catalogo));
    }

    @Transactional
    public CatalogoResponse atualizar(UUID lojaId, UUID id, CatalogoRequest request) {
        Catalogo catalogo = obrigatorio(lojaId, id);
        if (catalogo.getStatus() == CatalogoStatus.FECHADO || catalogo.getStatus() == CatalogoStatus.CANCELADO) {
            throw new RegraNegocioException("catalogo-imutavel",
                    "Catálogo fechado ou cancelado não pode ser editado.");
        }
        Fabricante fabricante = fabricantes.obrigatorio(lojaId, request.fabricanteId());
        catalogo.setFabricante(fabricante);
        aplicar(catalogo, request);
        return CatalogoResponse.de(catalogos.save(catalogo));
    }

    @Transactional
    public CatalogoResponse alterarStatus(UUID lojaId, UUID id, CatalogoStatus novo) {
        Catalogo catalogo = obrigatorio(lojaId, id);
        CatalogoStatus atual = catalogo.getStatus();
        if (atual == novo) {
            return CatalogoResponse.de(catalogo);
        }
        if (!TRANSICOES.getOrDefault(atual, Set.of()).contains(novo)) {
            throw new RegraNegocioException("transicao-invalida",
                    "Não é possível mudar o catálogo de %s para %s.".formatted(atual, novo));
        }
        catalogo.setStatus(novo);
        if (novo == CatalogoStatus.CANCELADO) {
            revogarLinksAtivos(catalogo.getId());
        }
        return CatalogoResponse.de(catalogos.save(catalogo));
    }

    /**
     * Gera um novo link do catálogo, revogando o anterior. O token só é devolvido agora.
     */
    @Transactional
    public LinkCatalogoResponse gerarLink(UUID lojaId, UUID id) {
        Catalogo catalogo = obrigatorio(lojaId, id);
        if (!STATUS_COM_LINK.contains(catalogo.getStatus())) {
            throw new RegraNegocioException("catalogo-sem-link",
                    "Publique o catálogo (status ABERTO) antes de gerar o link.");
        }
        revogarLinksAtivos(catalogo.getId());

        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        CatalogoLink link = new CatalogoLink();
        link.setCatalogo(catalogo);
        link.setTokenHash(tokens.hash(token));
        link.setAtivo(true);
        links.save(link);

        return new LinkCatalogoResponse(urlSite + "/catalogo/" + token, token);
    }

    @Transactional
    public void revogarLink(UUID lojaId, UUID id) {
        Catalogo catalogo = obrigatorio(lojaId, id);
        revogarLinksAtivos(catalogo.getId());
    }

    public Catalogo obrigatorio(UUID lojaId, UUID id) {
        return catalogos.findByIdAndLojaId(id, lojaId)
                .orElseThrow(() -> new ResourceNotFoundCustomException("Catálogo", id));
    }

    private void revogarLinksAtivos(UUID catalogoId) {
        links.findFirstByCatalogoIdAndAtivoTrueOrderByCriadoEmDesc(catalogoId).ifPresent(link -> {
            link.setAtivo(false);
            link.setRevogadoEm(Instant.now());
            links.save(link);
        });
    }

    private void aplicar(Catalogo catalogo, CatalogoRequest request) {
        catalogo.setNome(request.nome().trim());
        catalogo.setValidadeInicio(request.validadeInicio());
        catalogo.setValidadeFim(request.validadeFim());
        catalogo.setComissao(request.comissao());
        if (request.minimoPecas() != null) {
            catalogo.setMinimoPecas(request.minimoPecas());
        }
        if (request.prazoConfirmacaoHoras() != null) {
            catalogo.setPrazoConfirmacaoHoras(request.prazoConfirmacaoHoras());
        }
        if (request.prazoEstoqueHoras() != null) {
            catalogo.setPrazoEstoqueHoras(request.prazoEstoqueHoras());
        }
        if (request.prazoPagamentoHoras() != null) {
            catalogo.setPrazoPagamentoHoras(request.prazoPagamentoHoras());
        }
    }
}
