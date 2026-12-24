package dev.arcanus.api_store.legacy.publico;

import dev.arcanus.api_store.legacy.arquivo.ArmazenamentoArquivos;
import dev.arcanus.api_store.legacy.auth.TentativasLoginService;
import dev.arcanus.api_store.legacy.auth.TokenService;
import dev.arcanus.api_store.legacy.catalogo.entity.Catalogo;
import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoLink;
import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoStatus;
import dev.arcanus.api_store.legacy.catalogo.repository.CatalogoArquivoRepository;
import dev.arcanus.api_store.legacy.catalogo.repository.CatalogoLinkRepository;
import dev.arcanus.api_store.legacy.cliente.CodigoAcessoService;
import dev.arcanus.api_store.legacy.cliente.Telefone;
import dev.arcanus.api_store.modules.store.entities.Cliente;
import dev.arcanus.api_store.legacy.cliente.repository.ClienteRepository;
import dev.arcanus.api_store.legacy.comum.Preco;
import dev.arcanus.api_store.domain.exceptions.ResourceNotFoundCustomException;
import dev.arcanus.api_store.legacy.peca.entity.Peca;
import dev.arcanus.api_store.legacy.peca.repository.PecaRepository;
import dev.arcanus.api_store.legacy.publico.dto.ArquivoPublicoResponse;
import dev.arcanus.api_store.legacy.publico.dto.CatalogoPublicoResponse;
import dev.arcanus.api_store.legacy.publico.dto.PecaPublicaResponse;
import dev.arcanus.api_store.legacy.publico.dto.SessaoClienteResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PublicoService {

    /**
     * Resultado da identificação: o token da sessão vai para o cookie e nunca para o corpo.
     */
    public record Identificacao(String tokenSessao, SessaoClienteResponse sessao) {
    }

    private final CatalogoLinkRepository links;
    private final CatalogoArquivoRepository arquivos;
    private final PecaRepository pecas;
    private final ClienteRepository clientes;
    private final CodigoAcessoService codigos;
    private final SessaoClienteService sessoes;
    private final TentativasLoginService tentativas;
    private final ArmazenamentoArquivos armazenamento;
    private final TokenService tokens;

    public PublicoService(CatalogoLinkRepository links, CatalogoArquivoRepository arquivos,
                          PecaRepository pecas, ClienteRepository clientes, CodigoAcessoService codigos,
                          SessaoClienteService sessoes, TentativasLoginService tentativas,
                          ArmazenamentoArquivos armazenamento, TokenService tokens) {
        this.links = links;
        this.arquivos = arquivos;
        this.pecas = pecas;
        this.clientes = clientes;
        this.codigos = codigos;
        this.sessoes = sessoes;
        this.tentativas = tentativas;
        this.armazenamento = armazenamento;
        this.tokens = tokens;
    }

    @Transactional(readOnly = true)
    public CatalogoPublicoResponse catalogo(String token) {
        Catalogo catalogo = catalogoDoLink(token);

        List<ArquivoPublicoResponse> listaArquivos = arquivos
                .findByCatalogoIdOrderByCriadoEmAsc(catalogo.getId()).stream()
                .map(a -> new ArquivoPublicoResponse(a.getTipo(), a.getMime(),
                        armazenamento.url(a.getChaveArmazenamento())))
                .toList();

        List<PecaPublicaResponse> listaPecas = pecas
                .findByCatalogoId(catalogo.getId(),
                        PageRequest.of(0, 500, Sort.by("codigo", "cor", "tamanho")))
                .getContent().stream()
                .map(p -> paraPublica(p, catalogo))
                .toList();

        return new CatalogoPublicoResponse(
                catalogo.getId(),
                catalogo.getNome(),
                catalogo.getFabricante().getNome(),
                catalogo.getValidadeInicio(),
                catalogo.getValidadeFim(),
                catalogo.getStatus().name(),
                catalogo.getStatus() == CatalogoStatus.ABERTO,
                listaArquivos,
                listaPecas);
    }

    @Transactional
    public Identificacao identificar(String token, String telefone, String codigo, String ip) {
        Catalogo catalogo = catalogoDoLink(token);
        String telefoneNormalizado = Telefone.normalizar(telefone);
        String chave = "cliente:%s:%s".formatted(telefoneNormalizado, ip);

        tentativas.verificarBloqueio(chave);

        Cliente cliente = clientes.findByLojaIdAndTelefone(catalogo.getLoja().getId(), telefoneNormalizado)
                .filter(Cliente::isAtivo)
                .orElse(null);

        if (cliente == null || !codigos.confere(codigo, cliente.getCodigoAcessoHash())) {
            tentativas.registrarFalha(chave);
            throw new BadCredentialsException("Telefone ou código de acesso inválidos.");
        }

        tentativas.limpar(chave);
        String tokenSessao = sessoes.criar(cliente);
        return new Identificacao(tokenSessao,
                new SessaoClienteResponse(cliente.getId(), cliente.getNome(), cliente.getLoja().getId()));
    }

    @Transactional
    public SessaoClienteResponse sessao(String tokenSessao) {
        Cliente cliente = sessoes.validar(tokenSessao);
        return new SessaoClienteResponse(cliente.getId(), cliente.getNome(), cliente.getLoja().getId());
    }

    @Transactional
    public void sair(String tokenSessao) {
        sessoes.encerrar(tokenSessao);
    }

    private Catalogo catalogoDoLink(String token) {
        if (token == null || token.isBlank()) {
            throw new ResourceNotFoundCustomException("Link do catálogo não encontrado.");
        }
        CatalogoLink link = links.findByTokenHashAndAtivoTrue(tokens.hash(token))
                .orElseThrow(() -> new ResourceNotFoundCustomException("Link do catálogo não encontrado."));
        Catalogo catalogo = link.getCatalogo();
        if (catalogo.getStatus() == CatalogoStatus.CANCELADO) {
            throw new ResourceNotFoundCustomException("Link do catálogo não encontrado.");
        }
        return catalogo;
    }

    private PecaPublicaResponse paraPublica(Peca peca, Catalogo catalogo) {
        Long preco = peca.getCusto() == null ? null : Preco.comComissao(peca.getCusto(), catalogo.getComissao());
        String foto = peca.getFotoChave() == null ? null : armazenamento.url(peca.getFotoChave());
        return new PecaPublicaResponse(
                peca.getId(),
                peca.getCodigo(),
                peca.getCor(),
                peca.getTamanho(),
                peca.getCategoria().getNome(),
                preco,
                foto);
    }
}
