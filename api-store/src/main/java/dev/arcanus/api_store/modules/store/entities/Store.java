package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.store.utils.PhoneConverter;
import dev.arcanus.api_store.modules.store.value_objects.Address;
import dev.arcanus.api_store.modules.store.value_objects.Phone;
import dev.arcanus.api_store.modules.store.value_objects.PixKey;
import jakarta.persistence.*;
import org.hibernate.validator.constraints.br.CNPJ;

import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "stores")
public class Store extends BaseEntity {

    @Column(nullable = false, length = 160)
    private String name;

    // levar o @cnpj para o DTO
    @CNPJ(format = CNPJ.Format.ALPHANUMERIC, message = "CNPJ inválido")
    @Column(nullable = false, length = 14, unique = true)
    private String cnpj;

    @Embedded
    private Address address;

    @Convert(converter = PhoneConverter.class)
    @Column(length = 20)
    private Phone phone;

    @Column(name = "pix_key", length = 77)
    private String pixKey;

    @Column(nullable = false)
    private long lastOrderNumber;

    protected Store(){}

    public Store(String name, String cnpj, String phone, String pixKey) {
        rename(name);
        changeCnpj(cnpj);
        changePhone(phone);
        changePixKey(pixKey);
    }

    public String getName() {
        return this.name;
    }

    public void rename(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessStoreException("O nome da loja é obrigatório");
        }
        this.name = normalizeText(name);
    }

    public String getCnpj() {
        return cnpj;
    }

    public void changeCnpj(String cnpj)
    {
        if (cnpj == null || cnpj.isBlank()) {
            throw new BusinessStoreException("O CNPJ da loja é obrigatório");
        }

        String cnpjNormalized = cnpj.replaceAll("[^0-9A-Za-z]", "").toUpperCase(Locale.ROOT);
        if (cnpjNormalized.length() != 14) {
            throw new BusinessStoreException("O CNPJ deve conter 14 digitos");
        }
        this.cnpj = cnpjNormalized;
    }

    public String getAddress() {
        return this.address.format();
    }

    public void changeAddress(Address newAddress) {
        this.address = Objects.requireNonNull(newAddress, "Endereço é obrigatório");

    }

    public String getPhone() {
        return this.phone.formatted();
    }

    public void changePhone(String phone) {
        this.phone = Phone.ofNullable(phone);
    }

    public String getWhatsappLink() {
        if (this.phone == null) {
            return null;
        }
        return "https://wa.me/" + this.phone;
    }

    public String getPixKey() {
        return this.pixKey;
    }

    public void changePixKey(String pixKey) {
        this.pixKey = PixKey.normalizeOrNull(pixKey);
    }

    private static String normalizeText(String text) {
        return text.strip().replaceAll("\\s+", " ");
    }

    public long nextOrderNumber() {
        return ++lastOrderNumber;
    }


}
