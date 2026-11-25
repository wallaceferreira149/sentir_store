package dev.arcanus.api_sgcc.modules.ops_logs.value_objects;

import dev.arcanus.api_sgcc.domain.exceptions.SGCCInvalidRequestException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.time.Instant;
import java.util.Base64;

@Embeddable
public class Cursor implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final String SEPARATOR = "|";

    @Column(name = "cursor_id")
    private Long id;

    @Column(name = "cursor_created_at")
    private Instant createdAt;

    protected Cursor() {}

    private Cursor(Long id, Instant createdAt) {
        this.id = id;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public static Cursor of(Long id, Instant createdAt) {
        return new Cursor(id, createdAt);
    }

    public static Cursor decode(String cursorString) {
        if (cursorString == null || cursorString.isBlank()) {
            throw new SGCCInvalidRequestException("O Cursor não pode ser nulo ou em branco.");
        }

        String[] parts = cursorString.split(SEPARATOR, 2);
        if (parts.length != 2) {
            throw new SGCCInvalidRequestException("Formato do cursor inválido. Esperado: id|createdAt");
        }

        Long id = Long.parseLong(parts[0]);
        Instant createdAt = Instant.parse(parts[1]);

        return new Cursor(id, createdAt);
    }

    public String encode() {
        if (id == null || createdAt == null) {
            throw new IllegalStateException("Cursor id and createdAt must not be null.");
        }
        return id + SEPARATOR + Base64.getEncoder().encodeToString(createdAt.toString().getBytes());
    }

    public static Cursor decodeFromEncoded(String encodedCursor) {
        if (encodedCursor == null || encodedCursor.isBlank()) {
            throw new IllegalArgumentException("Encoded cursor cannot be null or blank.");
        }

        String[] parts = encodedCursor.split(SEPARATOR, 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid encoded cursor format.");
        }

        Long id = Long.parseLong(parts[0]);
        String base64Timestamp = parts[1];
        byte[] decodedBytes = Base64.getDecoder().decode(base64Timestamp);
        String decodedTimestamp = new String(decodedBytes);
        Instant createdAt = Instant.parse(decodedTimestamp);

        return new Cursor(id, createdAt);
    }
}
