package snakeplus.extension;

/**
 * Signup input validation — A3 Issue 3 resolution.
 *
 * Validation rules (defined in A3 Section 14.1, User.register()):
 *
 *   Username:
 *     - Must be 3-20 characters long
 *     - Must contain only alphanumeric characters (a-z, A-Z, 0-9)
 *     - Uniqueness is checked via DatabaseManager.checkUsernameExists(), not here
 *
 *   Password:
 *     - Must be at least 8 characters long
 *     - Must contain at least one uppercase letter
 *     - Must contain at least one lowercase letter
 *     - Must contain at least one digit
 *
 * Methods to implement:
 *
 *   isValidUsername(username)
 *     → Return true if username matches the rules above
 *     → Return false for null input
 *
 *   isValidPassword(password)
 *     → Return true if password matches the rules above
 *     → Return false for null input
 *
 *   getUsernameError(username)
 *     → Return a specific error message string for the first rule violated
 *     → Return null if valid (null = no error)
 *     → e.g. "Username must be 3-20 characters." or "Username must be alphanumeric only."
 *
 *   getPasswordError(password)
 *     → Return a specific error message string for the first rule violated
 *     → Return null if valid
 *     → e.g. "Password must be at least 8 characters."
 *            "Password must contain uppercase, lowercase, and digit."
 *
 * Used by:
 *   Part 3 — User.register() calls these before calling DatabaseManager.createUser()
 *   Part 4 — SignUpPanel displays the error messages returned by getXxxError()
 *
 * Test expectations (TC-03):
 *   - isValidUsername("ab") → false (too short)
 *   - isValidUsername("abc") → true (minimum valid)
 *   - isValidUsername("a".repeat(20)) → true (maximum valid)
 *   - isValidUsername("a".repeat(21)) → false (too long)
 *   - isValidUsername("user!name") → false (special character)
 *   - isValidPassword("Short1A") → false (only 7 chars)
 *   - isValidPassword("alllowercase1") → false (no uppercase)
 *   - isValidPassword("ALLUPPERCASE1") → false (no lowercase)
 *   - isValidPassword("NoDigitsHere") → false (no digit)
 *   - isValidPassword("SecureP1") → true (meets all rules)
 */
public class InputValidator {

    public static boolean isValidUsername(String username) {
        // TODO: implement
        return false;
    }

    public static boolean isValidPassword(String password) {
        // TODO: implement
        return false;
    }

    public static String getUsernameError(String username) {
        // TODO: implement — return error message string, or null if valid
        return null;
    }

    public static String getPasswordError(String password) {
        // TODO: implement — return error message string, or null if valid
        return null;
    }
}
