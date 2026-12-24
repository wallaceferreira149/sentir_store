package dev.arcanus.api_store.legacy.lead;

import dev.arcanus.api_store.legacy.cliente.Telefone;
import dev.arcanus.api_store.domain.exceptions.ResourceNotFoundCustomException;
import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;
import dev.arcanus.api_store.legacy.lead.dto.LeadRequest;
import dev.arcanus.api_store.legacy.lead.dto.LeadResponse;
import dev.arcanus.api_store.legacy.lead.entity.Lead;
import dev.arcanus.api_store.legacy.lead.repository.LeadRepository;
import dev.arcanus.api_store.modules.store.entities.Loja;
import dev.arcanus.api_store.legacy.loja.repository.LojaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class LeadService {

    static final String TEXTO_CONSENTIMENTO_PADRAO =
            "Aceito receber catálogos e contato da loja pelo WhatsApp, conforme a Política de Privacidade.";

    private static final String ORIGEM_LANDING = "landing";
    private static final Duration JANELA_DUPLICIDADE = Duration.ofHours(24);

    private final LeadRepository leads;
    private final LojaRepository lojas;
    private final LimiteLeadsService limite;

    public LeadService(LeadRepository leads, LojaRepository lojas, LimiteLeadsService limite) {
        this.leads = leads;
        this.lojas = lojas;
        this.limite = limite;
    }

    /**
     * Registra um lead da landing pública. Retorna {@code null} quando o honeypot é acionado:
     * o envio é descartado em silêncio para não dar pistas a robôs.
     */
    @Transactional
    public LeadResponse criar(LeadRequest request, String ip) {
        if (request.website() != null && !request.website().isBlank()) {
            return null;
        }

        limite.verificar(ip);

        String telefone = Telefone.normalizar(request.telefone());
        Loja loja = lojas.findFirstByOrderByCriadoEmAsc()
                .orElseThrow(() -> new ResourceNotFoundCustomException("Nenhuma loja configurada."));

        if (leads.existsByLojaIdAndTelefoneAndCriadoEmAfter(loja.getId(), telefone,
                Instant.now().minus(JANELA_DUPLICIDADE))) {
            throw new RegraNegocioException("lead-duplicado",
                    "Já recebemos seu contato nas últimas 24 horas. Em breve falaremos com você.");
        }

        Lead lead = new Lead();
        lead.setLoja(loja);
        lead.setNome(request.nome().trim());
        lead.setTelefone(telefone);
        lead.setCidade(request.cidade() == null || request.cidade().isBlank()
                ? null
                : request.cidade().trim());
        lead.setConsentimentoEm(Instant.now());
        lead.setConsentimentoTexto(request.consentimentoTexto() == null
                || request.consentimentoTexto().isBlank()
                ? TEXTO_CONSENTIMENTO_PADRAO
                : request.consentimentoTexto().trim());
        lead.setOrigem(ORIGEM_LANDING);

        return LeadResponse.de(leads.save(lead));
    }

    @Transactional(readOnly = true)
    public Page<LeadResponse> listar(UUID lojaId, String busca, Pageable pageable) {
        Page<Lead> pagina = busca == null || busca.isBlank()
                ? leads.findByLojaIdOrderByCriadoEmDesc(lojaId, pageable)
                : leads.findByLojaIdAndNomeContainingIgnoreCaseOrderByCriadoEmDesc(lojaId, busca.trim(), pageable);
        return pagina.map(LeadResponse::de);
    }
}
