package dev.arcanus.api_store.modules.store.utils;

import dev.arcanus.api_store.modules.store.value_objects.Phone;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PhoneConverter implements AttributeConverter<Phone, String> {

    @Override
    public String convertToDatabaseColumn(Phone phone) {
        return phone == null ? null : phone.getE164();
    }

    @Override
    public Phone convertToEntityAttribute(String value) {
        return value == null ? null : Phone.of(value);
    }
}
