package com.motherland.eventplanner;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Uses established platform password APIs; no passwords are logged or stored as text. */
final class PasswordHasher {
  private static final int ITERATIONS = 600000;
  private static final SecureRandom RANDOM = new SecureRandom();

  private PasswordHasher() {}

  static String hash(String password) {
    Validation.newPassword(password);
    byte[] salt = new byte[16];
    RANDOM.nextBytes(salt);
    return "pbkdf2-sha256$"
        + ITERATIONS
        + "$"
        + Base64.getEncoder().encodeToString(salt)
        + "$"
        + Base64.getEncoder().encodeToString(derive(password, salt));
  }

  static boolean verify(String password, String encoded) {
    if (password == null || password.length() > 128 || encoded == null) return false;
    try {
      String[] fields = encoded.split("\\$", -1);
      if (fields.length != 4
          || !fields[0].equals("pbkdf2-sha256")
          || !fields[1].equals(String.valueOf(ITERATIONS))) return false;
      byte[] salt = Base64.getDecoder().decode(fields[2]),
          expected = Base64.getDecoder().decode(fields[3]);
      return salt.length == 16
          && expected.length == 32
          && MessageDigest.isEqual(expected, derive(password, salt));
    } catch (IllegalArgumentException error) {
      return false;
    }
  }

  private static byte[] derive(String password, byte[] salt) {
    PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
    try {
      return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    } catch (GeneralSecurityException error) {
      throw new IllegalStateException("Password service is unavailable.", error);
    } finally {
      spec.clearPassword();
    }
  }
}
