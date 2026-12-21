package dev.arcanus.api_store.modules.auth.entites;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.auth.value_objects.Role;
import dev.arcanus.api_store.modules.store.entities.Store;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.Email;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "users",
    uniqueConstraints = @UniqueConstraint(
            name = "uk_user_email", columnNames = "email"
    )
)
public class User extends BaseEntity {

    public static final int NAME_MAX = 160;
    public static final int EMAIL_MAX = 160;
    public static final int PASSWORD_HASH_MAX = 255;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    private Store store;

    @Column(nullable = false, length = NAME_MAX)
    private String name;

    @Column(nullable = false, length = EMAIL_MAX)
    private Email email;

    @Column(nullable = false, length = PASSWORD_HASH_MAX)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private boolean mustChangePassword;

    protected User() {}

    // ---------- Criação ----------

    public static User register(Store store, String name, String email, String passwordHash, Role role) {
        var user = new User();
        user.role = Objects.requireNonNull(role, "O papel do usuário é obrigatório");
        user.assignStore(store);
        user.changeName(name);
        user.changeEmail(email);
        user.passwordHash = requiredHash(passwordHash);
        user.mustChangePassword = true;
        return user;
    }

    // ---------- consultas ----------

    public boolean belongsTo(Store store) {
        return this.store != null && this.store.equals(store);
    }

    public boolean hasRole(Role role) {
        return this.role == role;
    }

    public boolean canAuthenticate() {
        return active;
    }

    // ---------- comportamento ----------

    public void changeName(String name) {
        this.name = TextNormalizer.requiredText(name, "Nome", NAME_MAX);
    }

    public void changeEmail(String email) {
        this.email = Email.of(email);
    }

    public void changePasswordHash(String passwordHash) {
        this.passwordHash = requiredHash(passwordHash);
        this.mustChangePassword = false;
    }

    public void resetPassword(String temporaryPasswordHash) {
        this.passwordHash = requiredHash(temporaryPasswordHash);
        this.mustChangePassword = true;
    }

    public void changeRole(Role role) {
        Objects.requireNonNull(role, "O papel do usuário é obrigatório");
        if (role.requiresStore() && store == null) {
            throw new BusinessStoreException("O papel " + role + " exige um usuário vinculado a uma loja");
        }
        this.role = role;
    }

    public void assignStore(Store store) {
        if (store == null && role.requiresStore()) {
            throw new BusinessStoreException("O papel " + role + " exige um usuário vinculado a uma loja");
        }
        this.store = store;
    }

    public void activate() { this.active = true; }
    public void deactivate() { this.active = false; }

    // ---------- métodos internos ----------
    private static String requiredHash(String hash) {
        if (hash == null || hash.isBlank()) {
            throw new BusinessStoreException("A senha é obrigatória");
        }

        if (hash.length() > PASSWORD_HASH_MAX) {
            throw new BusinessStoreException("Hash de senha inválido");
        }
        return hash;
    }

    // ---------- getters ----------
    public Store getStore() { return this.store; }
    public String getName() { return this.name; }
    public String getEmail() { return email.toString(); }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public boolean isActive() { return active; }
    public boolean isMustChangePassword() { return mustChangePassword; }
}
