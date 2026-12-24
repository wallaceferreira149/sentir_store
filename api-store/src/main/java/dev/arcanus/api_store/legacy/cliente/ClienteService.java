package dev.arcanus.api_store.legacy.cliente;

import dev.arcanus.api_store.legacy.cliente.dto.ClienteAtualizacaoRequest;
import dev.arcanus.api_store.legacy.cliente.dto.ClienteDetalheResponse;
import dev.arcanus.api_store.legacy.cliente.dto.ClienteRequest;
import dev.arcanus.api_store.legacy.cliente.dto.ClienteResponse;
import dev.arcanus.api_store.legacy.cliente.dto.CodigoAcessoResponse;
import dev.arcanus.api_store.legacy.cliente.dto.EnderecoRequest;
import dev.arcanus.api_store.legacy.cliente.dto.EnderecoResponse;
import dev.arcanus.api_store.modules.store.entities.Cliente;
import dev.arcanus.api_store.legacy.cliente.entity.EnderecoCliente;
import dev.arcanus.api_store.legacy.cliente.repository.ClienteRepository;
import dev.arcanus.api_store.legacy.cliente.repository.EnderecoClienteRepository;
import dev.arcanus.api_store.domain.exceptions.ResourceNotFoundCustomException;
import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;
import dev.arcanus.api_store.legacy.loja.LojaService;
import dev.arcanus.api_store.modules.store.entities.Loja;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ClienteService {

    static final String TEXTO_CONSENTIMENTO_PADRAO =
            "Aceito o tratamento dos meus dados pessoais para registro de pedidos, cobrança e entrega, "
                    + "conforme a Política de Privacidade.";

    private final ClienteRepository clientes;
    private final EnderecoClienteRepository enderecos;
    private final CodigoAcessoService codigos;
    private final LojaService lojas;

    public ClienteService(ClienteRepository clientes, EnderecoClienteRepository enderecos,
                          CodigoAcessoService codigos, LojaService lojas) {
        this.clientes = clientes;
        this.enderecos = enderecos;
        this.codigos = codigos;
        this.lojas = lojas;
    }

    @Transactional(readOnly = true)
    public Page<ClienteResponse> listar(UUID lojaId, String busca, Pageable pageable) {
        if (busca == null || busca.isBlank()) {
            return clientes.findByLojaId(lojaId, pageable).map(ClienteResponse::de);
        }
        return clientes.findByLojaIdAndNomeContainingIgnoreCase(lojaId, busca.trim(), pageable)
                .map(ClienteResponse::de);
    }

    @Transactional(readOnly = true)
    public ClienteDetalheResponse detalhar(UUID lojaId, UUID id) {
        Cliente cliente = obrigatoria(lojaId, id);
        return detalhe(cliente, null);
    }

    @Transactional
    public ClienteDetalheResponse criar(UUID lojaId, ClienteRequest request) {
        String telefone = Telefone.normalizar(request.telefone());
        if (clientes.existsByLojaIdAndTelefone(lojaId, telefone)) {
            throw new RegraNegocioException("telefone-duplicado",
                    "Já existe uma cliente com este telefone nesta loja.");
        }

        Loja loja = lojas.obrigatoria(lojaId);
        String codigo = codigos.gerar();

        Cliente cliente = new Cliente();
        cliente.setLoja(loja);
        cliente.setNome(request.nome().trim());
        cliente.setTelefone(telefone);
        cliente.setCodigoAcessoHash(codigos.hash(codigo));
        cliente.setConsentimentoEm(Instant.now());
        cliente.setConsentimentoTexto(
                request.consentimentoTexto() == null || request.consentimentoTexto().isBlank()
                        ? TEXTO_CONSENTIMENTO_PADRAO
                        : request.consentimentoTexto().trim());
        cliente.setAtivo(true);
        clientes.save(cliente);

        if (request.endereco() != null) {
            criarEnderecoInterno(cliente, request.endereco());
        }

        return detalhe(cliente, codigo);
    }

    @Transactional
    public ClienteDetalheResponse atualizar(UUID lojaId, UUID id, ClienteAtualizacaoRequest request) {
        Cliente cliente = obrigatoria(lojaId, id);
        String telefone = Telefone.normalizar(request.telefone());
        if (!telefone.equals(cliente.getTelefone()) && clientes.existsByLojaIdAndTelefone(lojaId, telefone)) {
            throw new RegraNegocioException("telefone-duplicado",
                    "Já existe uma cliente com este telefone nesta loja.");
        }
        cliente.setNome(request.nome().trim());
        cliente.setTelefone(telefone);
        clientes.save(cliente);
        return detalhe(cliente, null);
    }

    /**
     * Reemite o código de acesso. O código anterior deixa de funcionar imediatamente.
     */
    @Transactional
    public CodigoAcessoResponse reemitirCodigo(UUID lojaId, UUID id) {
        Cliente cliente = obrigatoria(lojaId, id);
        String codigo = codigos.gerar();
        cliente.setCodigoAcessoHash(codigos.hash(codigo));
        clientes.save(cliente);
        return new CodigoAcessoResponse(codigo);
    }

    @Transactional(readOnly = true)
    public List<EnderecoResponse> listarEnderecos(UUID lojaId, UUID clienteId) {
        obrigatoria(lojaId, clienteId);
        return enderecos.findByClienteIdOrderByPadraoDescCriadoEmAsc(clienteId)
                .stream().map(EnderecoResponse::de).toList();
    }

    @Transactional
    public EnderecoResponse criarEndereco(UUID lojaId, UUID clienteId, EnderecoRequest request) {
        Cliente cliente = obrigatoria(lojaId, clienteId);
        return criarEnderecoInterno(cliente, request);
    }

    @Transactional
    public EnderecoResponse atualizarEndereco(UUID lojaId, UUID clienteId, UUID enderecoId,
                                              EnderecoRequest request) {
        obrigatoria(lojaId, clienteId);
        EnderecoCliente endereco = enderecos.findByIdAndClienteId(enderecoId, clienteId)
                .orElseThrow(() -> new ResourceNotFoundCustomException("Endereço", enderecoId));

        endereco.setCep(request.cep().replaceAll("\\D", ""));
        endereco.setLogradouro(request.logradouro().trim());
        endereco.setNumero(request.numero().trim());
        endereco.setComplemento(request.complemento());
        endereco.setBairro(request.bairro().trim());
        endereco.setCidade(request.cidade().trim());
        endereco.setUf(request.uf().toUpperCase());

        if (request.padrao() && !endereco.isPadrao()) {
            desmarcarPadroes(clienteId);
            endereco.setPadrao(true);
        }
        return EnderecoResponse.de(enderecos.save(endereco));
    }

    @Transactional
    public void removerEndereco(UUID lojaId, UUID clienteId, UUID enderecoId) {
        obrigatoria(lojaId, clienteId);
        EnderecoCliente endereco = enderecos.findByIdAndClienteId(enderecoId, clienteId)
                .orElseThrow(() -> new ResourceNotFoundCustomException("Endereço", enderecoId));
        boolean eraPadrao = endereco.isPadrao();
        enderecos.delete(endereco);
        if (eraPadrao) {
            enderecos.findByClienteIdOrderByPadraoDescCriadoEmAsc(clienteId).stream()
                    .findFirst()
                    .ifPresent(restante -> {
                        restante.setPadrao(true);
                        enderecos.save(restante);
                    });
        }
    }

    public Cliente obrigatoria(UUID lojaId, UUID id) {
        return clientes.findByIdAndLojaId(id, lojaId)
                .orElseThrow(() -> new ResourceNotFoundCustomException("Cliente", id));
    }

    private EnderecoResponse criarEnderecoInterno(Cliente cliente,
                                                  EnderecoRequest request) {
        EnderecoCliente endereco = new EnderecoCliente();
        endereco.setCliente(cliente);
        endereco.setCep(request.cep().replaceAll("\\D", ""));
        endereco.setLogradouro(request.logradouro().trim());
        endereco.setNumero(request.numero().trim());
        endereco.setComplemento(request.complemento());
        endereco.setBairro(request.bairro().trim());
        endereco.setCidade(request.cidade().trim());
        endereco.setUf(request.uf().toUpperCase());

        boolean primeiro = enderecos.findByClienteId(cliente.getId()).isEmpty();
        if (request.padrao() || primeiro) {
            desmarcarPadroes(cliente.getId());
            endereco.setPadrao(true);
        }
        return EnderecoResponse.de(enderecos.save(endereco));
    }

    private void desmarcarPadroes(UUID clienteId) {
        for (EnderecoCliente existente : enderecos.findByClienteId(clienteId)) {
            if (existente.isPadrao()) {
                existente.setPadrao(false);
                enderecos.save(existente);
            }
        }
    }

    private ClienteDetalheResponse detalhe(Cliente cliente, String codigoAcesso) {
        List<EnderecoResponse> lista = enderecos
                .findByClienteIdOrderByPadraoDescCriadoEmAsc(cliente.getId())
                .stream().map(EnderecoResponse::de).toList();
        return new ClienteDetalheResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTelefone(),
                cliente.isAtivo(),
                cliente.getConsentimentoEm(),
                cliente.getCriadoEm(),
                lista,
                codigoAcesso);
    }
}
