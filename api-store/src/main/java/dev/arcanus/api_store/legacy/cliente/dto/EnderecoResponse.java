package dev.arcanus.api_store.legacy.cliente.dto;

import dev.arcanus.api_store.legacy.cliente.entity.EnderecoCliente;

import java.util.UUID;

public record EnderecoResponse(
        UUID id,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String uf,
        boolean padrao) {

    public static EnderecoResponse de(EnderecoCliente endereco) {
        return new EnderecoResponse(
                endereco.getId(),
                endereco.getCep(),
                endereco.getLogradouro(),
                endereco.getNumero(),
                endereco.getComplemento(),
                endereco.getBairro(),
                endereco.getCidade(),
                endereco.getUf(),
                endereco.isPadrao());
    }
}
