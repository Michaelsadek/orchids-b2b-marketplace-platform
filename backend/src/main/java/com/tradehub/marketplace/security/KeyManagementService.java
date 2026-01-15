package com.tradehub.marketplace.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Enterprise-grade Key Management Service
 * Implements NIST SP 800-57 Key Management Recommendations
 * 
 * Features:
 * - Versioned encryption keys
 * - Backward-compatible decryption
 * - Key rotation support
 * - Environment-based key sourcing
 * 
 * Compliance: OWASP ASVS 6.2, ISO 27001 A.10.1, NIST SP 800-57
 */
@Service
public class KeyManagementService {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    private static final int GCM_IV_LENGTH = 12;
    private static final int KEY_SIZE = 256;

    // Key version format: "v{version}:{base64_key}"
    private final Map<Integer, SecretKey> keyCache = new ConcurrentHashMap<>();
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${encryption.key.current.version:1}")
    private int currentKeyVersion;

    @Value("${encryption.key.v1:#{null}}")
    private String keyV1;

    @Value("${encryption.key.v2:#{null}}")
    private String keyV2;

    @Value("${encryption.key.v3:#{null}}")
    private String keyV3;

    /**
     * Encrypt data with current key version
     * 
     * @param plaintext Data to encrypt
     * @return Versioned encrypted data: "v{version}:{iv}:{ciphertext}"
     */
    public String encrypt(String plaintext) {
        if (plaintext == null || plaintext.isEmpty()) {
            return null;
        }

        try {
            SecretKey key = getCurrentKey();
            byte[] iv = new byte[GCM_IV_LENGTH];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, parameterSpec);

            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            // Format: v{version}:{base64_iv}:{base64_ciphertext}
            return String.format("v%d:%s:%s",
                    currentKeyVersion,
                    Base64.getEncoder().encodeToString(iv),
                    Base64.getEncoder().encodeToString(ciphertext));

        } catch (Exception e) {
            throw new RuntimeException("Encryption failed", e);
        }
    }

    /**
     * Decrypt data with backward compatibility for all key versions
     * 
     * @param encryptedData Versioned encrypted data
     * @return Decrypted plaintext
     */
    public String decrypt(String encryptedData) {
        if (encryptedData == null || encryptedData.isEmpty()) {
            return null;
        }

        try {
            // Parse versioned format: v{version}:{iv}:{ciphertext}
            String[] parts = encryptedData.split(":", 3);
            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid encrypted data format");
            }

            int version = Integer.parseInt(parts[0].substring(1)); // Remove 'v' prefix
            byte[] iv = Base64.getDecoder().decode(parts[1]);
            byte[] ciphertext = Base64.getDecoder().decode(parts[2]);

            SecretKey key = getKeyByVersion(version);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, parameterSpec);

            byte[] plaintext = cipher.doFinal(ciphertext);
            return new String(plaintext, StandardCharsets.UTF_8);

        } catch (Exception e) {
            throw new RuntimeException("Decryption failed", e);
        }
    }

    /**
     * Re-encrypt data with current key version
     * Used during key rotation
     * 
     * @param oldEncryptedData Data encrypted with old key
     * @return Data encrypted with current key
     */
    public String reEncrypt(String oldEncryptedData) {
        String plaintext = decrypt(oldEncryptedData);
        return encrypt(plaintext);
    }

    /**
     * Extract key version from encrypted data
     * 
     * @param encryptedData Versioned encrypted data
     * @return Key version number
     */
    public int getKeyVersion(String encryptedData) {
        if (encryptedData == null || !encryptedData.startsWith("v")) {
            return 0; // Legacy unversioned data
        }

        int colonIndex = encryptedData.indexOf(':');
        if (colonIndex == -1) {
            return 0;
        }

        return Integer.parseInt(encryptedData.substring(1, colonIndex));
    }

    /**
     * Check if data needs re-encryption
     * 
     * @param encryptedData Versioned encrypted data
     * @return true if data is encrypted with old key version
     */
    public boolean needsReEncryption(String encryptedData) {
        return getKeyVersion(encryptedData) < currentKeyVersion;
    }

    /**
     * Get current active encryption key
     */
    private SecretKey getCurrentKey() {
        return getKeyByVersion(currentKeyVersion);
    }

    /**
     * Get encryption key by version with caching
     * 
     * @param version Key version
     * @return Secret key for specified version
     */
    private SecretKey getKeyByVersion(int version) {
        return keyCache.computeIfAbsent(version, v -> {
            String keyString = getKeyStringByVersion(v);
            if (keyString == null) {
                throw new IllegalStateException("Encryption key v" + v + " not configured");
            }

            byte[] keyBytes = Base64.getDecoder().decode(keyString);
            return new SecretKeySpec(keyBytes, ALGORITHM);
        });
    }

    /**
     * Get key string from environment by version
     */
    private String getKeyStringByVersion(int version) {
        switch (version) {
            case 1:
                return keyV1;
            case 2:
                return keyV2;
            case 3:
                return keyV3;
            default:
                throw new IllegalArgumentException("Unsupported key version: " + version);
        }
    }

    /**
     * Generate new encryption key (for key rotation)
     * 
     * @return Base64-encoded key suitable for environment variable
     */
    public static String generateNewKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
            keyGen.init(KEY_SIZE, new SecureRandom());
            SecretKey secretKey = keyGen.generateKey();
            return Base64.getEncoder().encodeToString(secretKey.getEncoded());
        } catch (Exception e) {
            throw new RuntimeException("Key generation failed", e);
        }
    }

    /**
     * Get current key version
     */
    public int getCurrentKeyVersion() {
        return currentKeyVersion;
    }

    /**
     * Clear key cache (use after key rotation)
     */
    public void clearKeyCache() {
        keyCache.clear();
    }
}
