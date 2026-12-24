package dev.arcanus.api_store.legacy.catalogo.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CatalogoRequest(
        @NotBlank @Size(max = 160) String nome,
        @NotNull UUID fabricanteId,
        @NotNull LocalDate validadeInicio,
        @NotNull LocalDate validadeFim,
        @NotNull @DecimalMin(value = "0.00", message = "A comissão deve ser no mínimo 0%")
        @DecimalMax(value = "100.00", message = "A comissão deve ser no máximo 100%") BigDecimal comissao,
        @Min(value = 1, message = "O mínimo deve ser ao menos 1 peça") Integer minimoPecas,
        @Min(value = 1, message = "O prazo deve ser ao menos 1 hora") Integer prazoConfirmacaoHoras,
        @Min(value = 1, message = "O prazo deve ser ao menos 1 hora") Integer prazoEstoqueHoras,
        @Min(value = 1, message = "O prazo deve ser ao menos 1 hora") Integer prazoPagamentoHoras) {

    @AssertTrue(message = "A validade final deve ser igual ou posterior à inicial")
    public boolean isPeriodoValido() {
        return validadeInicio == null || validadeFim == null || !validadeFim.isBefore(validadeInicio);
    }
}
