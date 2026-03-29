package snakeplus.extension;

/**
 * Password hashing utility — A3 Issue 9 resolution, UC-01 special requirements.
 *
 * Requirements:
 * - Use SHA-256 via java.security.MessageDigest
 * - Each user gets a unique random salt (16 bytes, stored as Base64 string)
 * - The salt is stored alongside the hash in the users table (see schema.sql)
 * - Never store plaintext passwords
 *
 * Methods to implement:
 *
 *   generateSalt()
 *     → Use java.security.SecureRandom to generate 16 random bytes
 *     → Return as Base64-encoded string (java.util.Base64.getEncoder())
 *     → This value gets stored in the "salt" column of the users table
 *
 *   hash(password, salt)
 *     → Decode the salt from Base64 back to bytes
 *     → Feed salt bytes into MessageDigest.update(), then digest the password bytes
 *     → Return the result as a Base64-encoded string
 *     → This value gets stored in the "password_hash" column
 *
 *   verify(password, salt, storedHash)
 *     → Hash the password with the same salt, compare result to storedHash
 *     → Return true if they match
 *
 * Used by:
 *   Part 2 (Auth Backend) — DatabaseManager.createUser() calls generateSalt() + hash()
 *   Part 3 (User.login flow) — calls verify() to check credentials
 *
 * Test expectations (TC-03, TC-09):
 *   - hash("password", salt) must NOT equal "password"
 *   - hash("password", salt1) must NOT equal hash("password", salt2) for different salts
 *   - verify("password", salt, hash("password", salt)) must return true
 *   - verify("wrongpass", salt, hash("password", salt)) must return false
 */


import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {

    public static String generateSalt() {
        try {
            byte[] salt = new byte[16];
            SecureRandom sr = new SecureRandom();
            sr.nextBytes(salt);
            return Base64.getEncoder().encodeToString(salt);
        } catch (Exception e) {
            throw new RuntimeException("Salt generation failed", e);
        }
    }

    public static String hash(String password, String salt) {
        try {
            byte[] saltBytes = Base64.getDecoder().decode(salt);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(saltBytes);
            byte[] hashed = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hashed);
        } catch (Exception e) {
            throw new RuntimeException("Hashing failed", e);
        }
    }

    public static boolean verify(String password, String salt, String storedHash) {
        return hash(password, salt).equals(storedHash);
    }
}

