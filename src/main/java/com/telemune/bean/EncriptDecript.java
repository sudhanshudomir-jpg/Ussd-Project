package com.telemune.bean;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class EncriptDecript {

    // Encrypt method
    public static String encript(String data) {
        if (data == null || data.isEmpty()) {
            return data;
        }
        // Simple example: Base64 encoding
        return Base64.getEncoder().encodeToString(data.getBytes(StandardCharsets.UTF_8));
    }

    // Decrypt method
    public static String decript(String encryptedData) {
        if (encryptedData == null || encryptedData.isEmpty()) {
            return encryptedData;
        }
        // Simple example: Base64 decoding
        byte[] decodedBytes = Base64.getDecoder().decode(encryptedData);
        return new String(decodedBytes, StandardCharsets.UTF_8);
    }
}