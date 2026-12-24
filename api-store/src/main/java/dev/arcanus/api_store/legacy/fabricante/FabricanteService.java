package dev.arcanus.api_store.legacy.fabricante;

import dev.arcanus.api_store.domain.exceptions.ResourceNotFoundCustomException;
import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;
import dev.arcanus.api_store.legacy.fabricante.dto.FabricanteRequest;
import dev.arcanus.api_store.legacy.fabricante.dto.FabricanteResponse;
import dev.arcanus.api_store.legacy.fabricante.dto.RepresentanteRequest;
import dev.arcanus.api_store.legacy.fabricante.dto.RepresentanteResponse;
import dev.arcanus.api_store.legacy.fabricante.entity.Fabricante;
import dev.arcanus.api_store.legacy.fabricante.entity.Representante;
import dev.arcanus.api_store.legacy.fabricante.repository.FabricanteRepository;
import dev.arcanus.api_store.legacy.fabricante.repository.RepresentanteRepository;
import dev.arcanus.api_store.legacy.loja.LojaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class FabricanteService {

    private final FabricanteRepository fabricantes;
    private final RepresentanteRepository representantes;
    private final LojaService lojas;

    public FabricanteService(FabricanteRepository fabricantes, RepresentanteRepository representantes,
                             LojaService lojas) {
        this.fabricantes = fabricantes;
        this.representantes = representantes;
        this.lojas = lojas;
    }

    @Transactional(readOnly = true)
    public List<FabricanteResponse> listar(UUID lojaId) {
        return fabricantes.findByLojaIdOrderByNomeAsc(lojaId).stream().map(FabricanteResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public FabricanteResponse buscar(UUID lojaId, UUID id) {
        return FabricanteResponse.de(obrigatorio(lojaId, id));
    }

    @Transactional
    public FabricanteResponse criar(UUID lojaId, FabricanteRequest request) {
        if (fabricantes.existsByLojaIdAndNomeIgnoreCase(lojaId, request.nome().trim())) {
            throw new RegraNegocioException("fabricante-duplicado", "Já existe um fabricante com este nome.");
        }
        Fabricante fabricante = new Fabricante();
        fabricante.setLoja(lojas.obrigatoria(lojaId));
        aplicar(fabricante, request);
        return FabricanteResponse.de(fabricantes.save(fabricante));
    }

    @Transactional
    public FabricanteResponse atualizar(UUID lojaId, UUID id, FabricanteRequest request) {
        Fabricante fabricante = obrigatorio(lojaId, id);
        aplicar(fabricante, request);
        return FabricanteResponse.de(fabricantes.save(fabricante));
    }

    @Transactional(readOnly = true)
    public List<RepresentanteResponse> listarRepresentantes(UUID lojaId, UUID fabricanteId) {
        obrigatorio(lojaId, fabricanteId);
        return representantes.findByLojaIdAndFabricanteIdOrderByNomeAsc(lojaId, fabricanteId)
                .stream().map(RepresentanteResponse::de).toList();
    }

    @Transactional
    public RepresentanteResponse criarRepresentante(UUID lojaId, UUID fabricanteId, RepresentanteRequest request) {
        Fabricante fabricante = obrigatorio(lojaId, fabricanteId);
        Representante representante = new Representante();
        representante.setLoja(fabricante.getLoja());
        representante.setFabricante(fabricante);
        representante.setNome(request.nome().trim());
        representante.setTelefone(request.telefone());
        return RepresentanteResponse.de(representantes.save(representante));
    }

    @Transactional
    public RepresentanteResponse atualizarRepresentante(UUID lojaId, UUID fabricanteId, UUID representanteId,
                                                        RepresentanteRequest request) {
        obrigatorio(lojaId, fabricanteId);
        Representante representante = representantes.findByIdAndLojaId(representanteId, lojaId)
                .orElseThrow(() -> new ResourceNotFoundCustomException("Representante", representanteId));
        representante.setNome(request.nome().trim());
        representante.setTelefone(request.telefone());
        return RepresentanteResponse.de(representantes.save(representante));
    }

    @Transactional
    public void removerRepresentante(UUID lojaId, UUID fabricanteId, UUID representanteId) {
        obrigatorio(lojaId, fabricanteId);
        Representante representante = representantes.findByIdAndLojaId(representanteId, lojaId)
                .orElseThrow(() -> new ResourceNotFoundCustomException("Representante", representanteId));
        representantes.delete(representante);
    }

    public Fabricante obrigatorio(UUID lojaId, UUID id) {
        return fabricantes.findByIdAndLojaId(id, lojaId)
                .orElseThrow(() -> new ResourceNotFoundCustomException("Fabricante", id));
    }

    private void aplicar(Fabricante fabricante, FabricanteRequest request) {
        fabricante.setNome(request.nome().trim());
        fabricante.setContato(request.contato());
        if (request.minimoPadrao() != null) {
            fabricante.setMinimoPadrao(request.minimoPadrao());
        }
    }
}
