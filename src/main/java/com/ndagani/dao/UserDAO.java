
package com.ndagani.dao;

import com.ndagani.config.DBConnection;
import com.ndagani.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;

public class UserDAO {

    // Find a user using their username
    public User getUserByUsername(String username) {

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("role")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Verify a password stored using PBKDF2
    public boolean verifyPassword(String password, String storedHash) {

        try {
            String[] parts = storedHash.split("\\$");

            if (parts.length != 4 || !parts[0].equals("pbkdf2")) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations <= 0 || iterations > 1000000) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            char[] passwordChars = password.toCharArray();
            PBEKeySpec spec = new PBEKeySpec(
                    passwordChars, salt, iterations,
                    expectedHash.length * 8
            );

            try {
                SecretKeyFactory factory =
                        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

                byte[] actualHash =
                        factory.generateSecret(spec).getEncoded();

                return MessageDigest.isEqual(expectedHash, actualHash);

            } finally {
                spec.clearPassword();
                java.util.Arrays.fill(passwordChars, '\0');
            }

        } catch (GeneralSecurityException |
                 IllegalArgumentException e) {
            return false;
        }
    }

    // Authenticate a user
    public User login(String username, String password) {

        User user = getUserByUsername(username);

        if (user == null) {
            return null;
        }

        if (verifyPassword(password, user.getPasswordHash())) {
            return user;
        }

        return null;
    }
}
