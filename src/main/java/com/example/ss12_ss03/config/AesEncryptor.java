package com.example.ss12_ss03.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Converter
@Component
public class AesEncryptor implements AttributeConverter<String, String> {

    private static CryptoUtils cryptoUtils;

    @Autowired
    public void setCryptoUtils(CryptoUtils cryptoUtils) {
        AesEncryptor.cryptoUtils = cryptoUtils;
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null) {
            return null;
        }
        if (cryptoUtils == null) {
            return attribute;
        }
        return cryptoUtils.encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        if (cryptoUtils == null) {
            return dbData;
        }
        return cryptoUtils.decrypt(dbData);
    }
}
