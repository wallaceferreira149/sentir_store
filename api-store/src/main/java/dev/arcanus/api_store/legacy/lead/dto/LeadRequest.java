package dev.arcanus.api_store.legacy.lead.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LeadRequest(
        @NotBlank @Size(max = 160) String nome,
        @NotBlank @Size(max = 20) String telefone,
        @Size(max = 80) String cidade,
        @AssertTrue(message = "É necessário registrar o consentimento LGPD") boolean consentimento,
        @Size(max = 500) String consentimentoTexto,
        /**
         * Honeypot antispam: deve chegar sempre vazio. Quando preenchido, o envio é descartado.
         */
        String website) {
}
