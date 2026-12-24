package dev.arcanus.api_store.legacy.cliente;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Locale;

/**
 * Gera e confere códigos de acesso pessoais das clientes.
 * O código só existe em claro no momento da criação/reemissão.
 */
@Service
public class CodigoAcessoService {

    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int TAMANHO = 8;

    private final SecureRandom aleatorio = new SecureRandom();
    private final PasswordEncoder encoder;

    public CodigoAcessoService(PasswordEncoder encoder) {
        this.encoder = encoder;
    }

    public String gerar() {
        StringBuilder codigo = new StringBuilder(TAMANHO);
        for (int i = 0; i < TAMANHO; i++) {
            codigo.append(ALFABETO.charAt(aleatorio.nextInt(ALFABETO.length())));
        }
        return codigo.toString();
    }

    public String hash(String codigo) {
        return encoder.encode(normalizar(codigo));
    }

    public boolean confere(String codigo, String hash) {
        if (codigo == null || hash == null) {
            return false;
        }
        return encoder.matches(normalizar(codigo), hash);
    }

    public String normalizar(String codigo) {
        return codigo.trim().replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }
}
