package dev.arcanus.api_store.legacy.arquivo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "app.armazenamento.tipo", havingValue = "local", matchIfMissing = true)
public class ArmazenamentoLocal implements ArmazenamentoArquivos {

    private final Path raiz;

    public ArmazenamentoLocal(@Value("${app.armazenamento.diretorio}") String diretorio) {
        this.raiz = Path.of(diretorio).toAbsolutePath().normalize();
        try {
            Files.createDirectories(raiz);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível criar o diretório de arquivos", e);
        }
    }

    @Override
    public String salvar(byte[] conteudo, String mime, String extensao) {
        String chave = UUID.randomUUID() + "." + extensao;
        try {
            Files.write(raiz.resolve(chave), conteudo, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao gravar arquivo", e);
        }
        return chave;
    }

    @Override
    public byte[] ler(String chave) {
        try {
            return Files.readAllBytes(raiz.resolve(chave).normalize());
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler arquivo", e);
        }
    }

    @Override
    public void excluir(String chave) {
        try {
            Files.deleteIfExists(raiz.resolve(chave).normalize());
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao excluir arquivo", e);
        }
    }

    @Override
    public String url(String chave) {
        return "/api/v1/arquivos/" + chave;
    }
}
