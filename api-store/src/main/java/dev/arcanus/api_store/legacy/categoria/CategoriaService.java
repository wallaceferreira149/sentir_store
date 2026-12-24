package dev.arcanus.api_store.legacy.categoria;

import dev.arcanus.api_store.legacy.categoria.dto.CategoriaRequest;
import dev.arcanus.api_store.legacy.categoria.dto.CategoriaResponse;
import dev.arcanus.api_store.legacy.categoria.entity.Categoria;
import dev.arcanus.api_store.legacy.categoria.repository.CategoriaRepository;
import dev.arcanus.api_store.domain.exceptions.ResourceNotFoundCustomException;
import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;
import dev.arcanus.api_store.legacy.loja.LojaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CategoriaService {

    static final List<String> PADRAO = List.of(
            "Blusa", "Camisa", "Calça", "Vestido", "Saia",
            "Short", "Conjunto", "Macacão", "Casaco", "Acessório");

    private final CategoriaRepository categorias;
    private final LojaService lojas;

    public CategoriaService(CategoriaRepository categorias, LojaService lojas) {
        this.categorias = categorias;
        this.lojas = lojas;
    }

    /**
     * Lista as categorias da loja. Na primeira consulta, cria a lista padrão.
     */
    @Transactional
    public List<CategoriaResponse> listar(UUID lojaId) {
        List<Categoria> existentes = categorias.findByLojaIdOrderByNomeAsc(lojaId);
        if (existentes.isEmpty()) {
            var loja = lojas.obrigatoria(lojaId);
            for (String nome : PADRAO) {
                Categoria categoria = new Categoria();
                categoria.setLoja(loja);
                categoria.setNome(nome);
                categorias.save(categoria);
            }
            existentes = categorias.findByLojaIdOrderByNomeAsc(lojaId);
        }
        return existentes.stream().map(CategoriaResponse::de).toList();
    }

    @Transactional
    public CategoriaResponse criar(UUID lojaId, CategoriaRequest request) {
        String nome = request.nome().trim();
        if (categorias.existsByLojaIdAndNomeIgnoreCase(lojaId, nome)) {
            throw new RegraNegocioException("categoria-duplicada", "Já existe uma categoria com este nome.");
        }
        Categoria categoria = new Categoria();
        categoria.setLoja(lojas.obrigatoria(lojaId));
        categoria.setNome(nome);
        return CategoriaResponse.de(categorias.save(categoria));
    }

    @Transactional
    public CategoriaResponse renomear(UUID lojaId, UUID id, CategoriaRequest request) {
        Categoria categoria = obrigatoria(lojaId, id);
        String nome = request.nome().trim();
        if (!nome.equalsIgnoreCase(categoria.getNome())
                && categorias.existsByLojaIdAndNomeIgnoreCase(lojaId, nome)) {
            throw new RegraNegocioException("categoria-duplicada", "Já existe uma categoria com este nome.");
        }
        categoria.setNome(nome);
        return CategoriaResponse.de(categorias.save(categoria));
    }

    @Transactional
    public CategoriaResponse alterarStatus(UUID lojaId, UUID id, boolean ativo) {
        Categoria categoria = obrigatoria(lojaId, id);
        categoria.setAtivo(ativo);
        return CategoriaResponse.de(categorias.save(categoria));
    }

    public Categoria obrigatoria(UUID lojaId, UUID id) {
        return categorias.findByIdAndLojaId(id, lojaId)
                .orElseThrow(() -> new ResourceNotFoundCustomException("Categoria", id));
    }
}
