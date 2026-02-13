package com.in2it.cats.workstation.component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class CryptoUtil {

    private static final String ALGO = "AES/GCM/NoPadding";
    private static final int IV_SIZE = 12;     // standard for GCM
    private static final int TAG_LENGTH = 128; // 128-bit auth tag

    private final SecretKey secretKey;

    public CryptoUtil(String base64Key) {
        this.secretKey = decodeKey(base64Key);
    }

    private SecretKey decodeKey(String base64Key) {
        byte[] decoded = Base64.getDecoder().decode(base64Key);
        return new SecretKeySpec(decoded, "AES");
    }

    private String encrypt(String plainText) {
        try {
            byte[] iv = new byte[IV_SIZE];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGO);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH, iv));

            byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // IV + ciphertext
            ByteBuffer buffer = ByteBuffer.allocate(iv.length + cipherText.length);
            buffer.put(iv);
            buffer.put(cipherText);

            return Base64.getEncoder().encodeToString(buffer.array());

        } catch (Exception e) {
            throw new RuntimeException("Encryption failed", e);
        }
    }

    private String decrypt(String encrypted) {
        try {
            byte[] decoded = Base64.getDecoder().decode(encrypted);
            ByteBuffer buffer = ByteBuffer.wrap(decoded);

            byte[] iv = new byte[IV_SIZE];
            buffer.get(iv);

            byte[] cipherText = new byte[buffer.remaining()];
            buffer.get(cipherText);

            Cipher cipher = Cipher.getInstance(ALGO);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH, iv));

            return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);

        } catch (Exception e) {
            throw new RuntimeException("Decryption failed", e);
        }
    }

    public Map<String, Object> encryptFields(Map<String, Object> doc, Set<String> fields) {
        Map<String, Object> result = new HashMap<>(doc);

        for (String field : fields) {
            if (result.containsKey(field) && result.get(field) != null) {
                result.put(field, encrypt(result.get(field).toString()));
            }
        }
        return result;
    }

    public Map<String, Object> decryptFields(Map<String, Object> doc, Set<String> fields) {
        Map<String, Object> result = new HashMap<>(doc);

        for (String field : fields) {
            if (result.containsKey(field) && result.get(field) != null) {
                result.put(field, decrypt(result.get(field).toString()));
            }
        }
        return result;
    }
}