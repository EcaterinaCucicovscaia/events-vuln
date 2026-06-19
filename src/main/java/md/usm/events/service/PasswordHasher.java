package md.usm.events.service;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * УЯЗВИМО: используется MD5 без соли (CWE-916, CWE-327, OWASP A02:2025 Cryptographic Failures
 * + A07:2025 Identification and Authentication Failures).
 * MD5 криптографически слаб и не предназначен для хеширования паролей.
 * Отсутствие соли позволяет применять предвычисленные радужные таблицы.
 *
 * В защищённой версии заменяется на BCryptPasswordEncoder с фактором 12.
 */
@Component
public class PasswordHasher {

    public String hash(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 not available", e);
        }
    }

    public boolean matches(String raw, String storedHash) {
        return hash(raw).equals(storedHash);
    }
}
