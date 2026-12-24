package dev.arcanus.api_store.legacy.lead;

import dev.arcanus.api_store.legacy.comum.CurrentUser;
import dev.arcanus.api_store.legacy.comum.PaginaResponse;
import dev.arcanus.api_store.legacy.lead.dto.LeadRequest;
import dev.arcanus.api_store.legacy.lead.dto.LeadResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/leads")
public class LeadController {

    private final LeadService leads;

    public LeadController(LeadService leads) {
        this.leads = leads;
    }

    @PostMapping
    public ResponseEntity<LeadResponse> criar(@Valid @RequestBody LeadRequest request,
                                              HttpServletRequest http,
                                              UriComponentsBuilder uri) {
        LeadResponse criado = leads.criar(request, http.getRemoteAddr());
        if (criado == null) {
            // Honeypot acionado: resposta de sucesso sem persistir nada.
            return ResponseEntity.created(uri.path("/api/v1/leads").build().toUri()).build();
        }
        return ResponseEntity.created(uri.path("/api/v1/leads/{id}").buildAndExpand(criado.id()).toUri())
                .body(criado);
    }

    @GetMapping
    public PaginaResponse<LeadResponse> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho,
            CurrentUser atual) {
        var pageable = PageRequest.of(Math.max(pagina, 0), Math.clamp(tamanho, 1, 100));
        return PaginaResponse.de(leads.listar(atual.lojaObrigatoria(), busca, pageable));
    }
}
