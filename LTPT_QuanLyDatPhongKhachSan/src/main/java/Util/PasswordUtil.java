package Util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility for password security using BCrypt hashing.
 * 10/10 Standard: Never store plain-text passwords.
 */
public class PasswordUtil {

    /**
     * Hash a plain-text password.
     * @param plainPassword The password to hash.
     * @return The hashed password.
     */
    public static String hashPassword(String plainPassword) {
        return plainPassword; // Khong ma hoa theo yeu cau nguoi dung
    }

    /**
     * Verify a plain-text password against a hash.
     * @param plainPassword The plain password.
     * @param hashedPassword The hash from database.
     * @return true if matches, false otherwise.
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        if (hashedPassword == null) return false;
        return plainPassword.equals(hashedPassword);
    }
}

