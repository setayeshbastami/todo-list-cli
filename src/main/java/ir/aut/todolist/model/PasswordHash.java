package ir.aut.todolist.model;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public record PasswordHash(String salt, String hash) {
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA512";
    private static final int ITERATIONS = 210_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;

    public static PasswordHash of(String password) {
        requireValidPassword(password);
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return new PasswordHash(encode(salt), encode(derive(password, salt)));
    }

    public boolean matches(String password) {
        byte[] expected = decode(hash);
        byte[] actual = derive(password, decode(salt));
        return MessageDigest.isEqual(expected, actual);
    }

    private static void requireValidPassword(String password) {
        if (password.isEmpty()) {
            throw new RejectedException(Rejection.CREDENTIALS_REQUIRED);
        }
        if (TextLength.of(password) < MIN_PASSWORD_LENGTH) {
            throw new RejectedException(Rejection.PASSWORD_TOO_SHORT);
        }
    }

    private static byte[] derive(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, HASH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }

    private static String encode(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static byte[] decode(String text) {
        return Base64.getDecoder().decode(text);
    }
}
