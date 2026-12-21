package dev.arcanus.api_store.modules.store.value_objects;

import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;

import java.util.Locale;

public enum BrazilianState {

    AC("Acre"),
    AL("Alagoas"),
    AP("Amapá"),
    AM("Amazonas"),
    BA("Bahia"),
    CE("Ceará"),
    DF("Distrito Federal"),
    ES("Espírito Santo"),
    GO("Goiás"),
    MA("Maranhão"),
    MT("Mato Grosso"),
    MS("Mato Grosso do Sul"),
    MG("Minas Gerais"),
    PA("Pará"),
    PB("Paraíba"),
    PR("Paraná"),
    PE("Pernambuco"),
    PI("Piauí"),
    RJ("Rio de Janeiro"),
    RN("Rio Grande do Norte"),
    RS("Rio Grande do Sul"),
    RO("Rondônia"),
    RR("Roraima"),
    SC("Santa Catarina"),
    SP("São Paulo"),
    SE("Sergipe"),
    TO("Tocantins");

    private final String fullName;

    BrazilianState(String fullName) {
        this.fullName = fullName;
    }

    public String getFullName() {return this.fullName;}

    public static BrazilianState fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new BusinessStoreException("UF é obrigatória");
        }
        try {
            return valueOf(code.strip().toLowerCase(Locale.ROOT));
        } catch (BusinessStoreException e) {
            throw new BusinessStoreException("UF inválida: " + code);
        }
    }
}
