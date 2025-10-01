package com.reto.backend.commonstarter.util;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class AESUtil {

    private static final String SECRET_KEY = System.getenv("AES_SECRET_KEY");
    private static final String ALGORITHM = "AES/ECB/PKCS5Padding";

    public static String encrypt(String plainCode) {
        try {
            SecretKeySpec secretKey = new SecretKeySpec(SECRET_KEY.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            return Base64.getUrlEncoder().encodeToString(cipher.doFinal(plainCode.getBytes()));
        } catch (Exception e) {
            throw new RuntimeException("Error encriptando: " + e.getMessage(), e);
        }
    }

    public static String decrypt(String encryptedCode) {
        try {
            SecretKeySpec secretKey = new SecretKeySpec(SECRET_KEY.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decoded = Base64.getUrlDecoder().decode(encryptedCode);
            return new String(cipher.doFinal(decoded));
        } catch (Exception e) {
            throw new RuntimeException("Error desencriptando: " + e.getMessage(), e);
        }
    }
}
