package dev.arcanus.api_store.legacy.arquivo;

/**
 * Abstração de armazenamento de arquivos. A v1 usa disco local; a produção usa Cloudflare R2
 * atrás desta mesma interface.
 */
public interface ArmazenamentoArquivos {

    /**
     * Salva o conteúdo e devolve a chave lógica do arquivo.
     */
    String salvar(byte[] conteudo, String mime, String extensao);

    byte[] ler(String chave);

    void excluir(String chave);

    /**
     * URL de acesso ao arquivo.
     */
    String url(String chave);
}
