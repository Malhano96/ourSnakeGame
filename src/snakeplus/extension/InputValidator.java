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
        // is the username empty or null?
        if (username == null || username.isEmpty())
            return false;
        // does the username match the regex for 3-20 alphanumeric characters?
        return username.matches("^[a-zA-Z0-9]{3,20}$");
    }

    public static boolean isValidPassword(String password) {
        // is the password empty or null?
        if (password == null || password.isEmpty()) {
            return false;
        }
        // does the password fail any criteria?
        return password.length() >= 8
            && password.matches(".*[A-Z].*")
            && password.matches(".*[a-z].*")
            && password.matches(".*[0-9].*");
    }

    public static String getUsernameError(String username) {
        if (username == null || username.isEmpty()) {
            return "Username cannot be empty.";
        }
        if (!username.matches("^[a-zA-Z0-9]{3,20}$")) {
            if (username.length() < 3 || username.length() > 20) {
                return "Username must be 3-20 characters.";
            } else {
                return "Username must be alphanumeric only.";
            }
        }
        return null; // valid
        
    }

    public static String getPasswordError(String password) {
        if (password == null || password.isEmpty()) {
            return "Password cannot be empty.";
        }
        if (password.length() < 8) {
            return "Password must be at least 8 characters.";
        }
        if (!password.matches(".*[A-Z].*"))
            return "Password must contain at least one uppercase letter.";
        if (!password.matches(".*[a-z].*"))
            return "Password must contain at least one lowercase letter.";
        if (!password.matches(".*[0-9].*"))
            return "Password must contain at least one digit.";
        if (!password.matches("^[a-zA-Z0-9]+$")) {
            return "Password can only contain letters and numbers (no symbols like !@#$%^&*)";
        }
        return null; // valid
    }
}
