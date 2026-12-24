package dev.arcanus.api_store.legacy.arquivo;

import dev.arcanus.api_store.legacy.catalogo.CatalogoService;
import dev.arcanus.api_store.legacy.catalogo.dto.ArquivoCatalogoResponse;
import dev.arcanus.api_store.legacy.catalogo.entity.Catalogo;
import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoArquivo;
import dev.arcanus.api_store.legacy.catalogo.entity.TipoArquivo;
import dev.arcanus.api_store.legacy.catalogo.repository.CatalogoArquivoRepository;
import dev.arcanus.api_store.domain.exceptions.ResourceNotFoundCustomException;
import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;
import dev.arcanus.api_store.legacy.peca.PecaService;
import dev.arcanus.api_store.legacy.peca.dto.PecaResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.UUID;

@Service
public class ArquivoService {

    private static final long LIMITE_BYTES = 20L * 1024 * 1024;

    private final ArmazenamentoArquivos armazenamento;
    private final CatalogoService catalogos;
    private final CatalogoArquivoRepository arquivos;
    private final PecaService pecas;

    public ArquivoService(ArmazenamentoArquivos armazenamento, CatalogoService catalogos,
                          CatalogoArquivoRepository arquivos, PecaService pecas) {
        this.armazenamento = armazenamento;
        this.catalogos = catalogos;
        this.arquivos = arquivos;
        this.pecas = pecas;
    }

    @Transactional
    public ArquivoCatalogoResponse anexarAoCatarogo(UUID lojaId, UUID catalogoId, MultipartFile arquivo,
                                                    TipoArquivo tipo) {
        Catalogo catalogo = catalogos.obrigatorio(lojaId, catalogoId);
        String mime = validar(arquivo, tipo);

        String chave = armazenamento.salvar(bytes(arquivo), mime, TiposArquivo.extensaoDe(mime));

        CatalogoArquivo registro = new CatalogoArquivo();
        registro.setCatalogo(catalogo);
        registro.setChaveArmazenamento(chave);
        registro.setTipo(tipo);
        registro.setMime(mime);
        registro.setTamanho(arquivo.getSize());
        arquivos.save(registro);

        return ArquivoCatalogoResponse.de(registro, armazenamento.url(chave));
    }

    @Transactional(readOnly = true)
    public List<ArquivoCatalogoResponse> listar(UUID lojaId, UUID catalogoId) {
        catalogos.obrigatorio(lojaId, catalogoId);
        return arquivos.findByCatalogoIdOrderByCriadoEmAsc(catalogoId).stream()
                .map(a -> ArquivoCatalogoResponse.de(a, armazenamento.url(a.getChaveArmazenamento())))
                .toList();
    }

    @Transactional
    public void remover(UUID lojaId, UUID catalogoId, UUID arquivoId) {
        catalogos.obrigatorio(lojaId, catalogoId);
        CatalogoArquivo registro = arquivos.findByIdAndCatalogoId(arquivoId, catalogoId)
                .orElseThrow(() -> new ResourceNotFoundCustomException("Arquivo", arquivoId));
        arquivos.delete(registro);
        armazenamento.excluir(registro.getChaveArmazenamento());
    }

    @Transactional
    public PecaResponse definirFotoDaPeca(UUID lojaId, UUID pecaId, MultipartFile arquivo) {
        pecas.obrigatoria(lojaId, pecaId);
        String mime = validar(arquivo, TipoArquivo.FOTO);
        String chave = armazenamento.salvar(bytes(arquivo), mime, TiposArquivo.extensaoDe(mime));
        return pecas.definirFoto(lojaId, pecaId, chave);
    }

    private String validar(MultipartFile arquivo, TipoArquivo tipo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraNegocioException("arquivo-vazio", "Envie um arquivo.");
        }
        if (arquivo.getSize() > LIMITE_BYTES) {
            throw new RegraNegocioException("arquivo-grande", "O arquivo deve ter no máximo 20 MB.");
        }
        String mime = arquivo.getContentType() == null ? "" : arquivo.getContentType().toLowerCase();
        if (!TiposArquivo.permitido(mime)) {
            throw new RegraNegocioException("arquivo-tipo-invalido",
                    "Formato não aceito. Use PDF, PNG, JPG ou WEBP.");
        }
        if (tipo == TipoArquivo.PDF && !mime.equals("application/pdf")) {
            throw new RegraNegocioException("arquivo-tipo-invalido", "Este anexo deve ser um PDF.");
        }
        if ((tipo == TipoArquivo.IMAGEM || tipo == TipoArquivo.FOTO) && !mime.startsWith("image/")) {
            throw new RegraNegocioException("arquivo-tipo-invalido", "Este anexo deve ser uma imagem.");
        }
        return mime;
    }

    private byte[] bytes(MultipartFile arquivo) {
        try {
            return arquivo.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler o arquivo enviado", e);
        }
    }
}
