package dev.arcanus.api_store.modules.auth.value_objects;

public enum Role {
    PLATAFORM_ADMIN,
    STORE_OWNER,
    STORE_STAFF,
    CUSTOMER;

    public boolean requiresStore() {
        return this != PLATAFORM_ADMIN;
    }
}
