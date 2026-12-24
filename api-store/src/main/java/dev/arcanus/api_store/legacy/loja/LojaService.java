package dev.arcanus.api_store.legacy.loja;

import dev.arcanus.api_store.domain.exceptions.ResourceNotFoundCustomException;
import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;
import dev.arcanus.api_store.legacy.loja.dto.LojaRequest;
import dev.arcanus.api_store.legacy.loja.dto.LojaResponse;
import dev.arcanus.api_store.modules.store.entities.Loja;
import dev.arcanus.api_store.legacy.loja.repository.LojaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class LojaService {

    private final LojaRepository lojas;

    public LojaService(LojaRepository lojas) {
        this.lojas = lojas;
    }

    @Transactional(readOnly = true)
    public List<LojaResponse> listar() {
        return lojas.findAll(Sort.by("nome")).stream().map(LojaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public LojaResponse buscar(UUID id) {
        return LojaResponse.de(obrigatoria(id));
    }

    @Transactional
    public LojaResponse criar(LojaRequest request) {
        Loja loja = new Loja();
        aplicar(loja, request);
        return LojaResponse.de(lojas.save(loja));
    }

    @Transactional
    public LojaResponse atualizar(UUID id, LojaRequest request) {
        Loja loja = obrigatoria(id);
        aplicar(loja, request);
        return LojaResponse.de(lojas.save(loja));
    }

    public Loja obrigatoria(UUID id) {
        return lojas.findById(id).orElseThrow(() -> new ResourceNotFoundCustomException("Loja", id));
    }

    private void aplicar(Loja loja, LojaRequest request) {
        String cnpj = request.cnpj().replaceAll("\\D", "");
        if (cnpj.length() != 14) {
            throw new RegraNegocioException("cnpj-invalido", "CNPJ deve conter 14 dígitos.");
        }
        loja.setNome(request.nome().trim());
        loja.setCnpj(cnpj);
        loja.setEndereco(request.endereco());
        loja.setTelefone(request.telefone());
        loja.setChavePix(request.chavePix());
    }
}
