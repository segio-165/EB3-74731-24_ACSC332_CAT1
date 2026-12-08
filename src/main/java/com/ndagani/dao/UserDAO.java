
package com.ndagani.dao;

import com.ndagani.config.DBConnection;
import com.ndagani.model.User;
import com.ndagani.security.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class UserDAO {

    private static final List<String> VALID_ROLES =
            List.of("CASHIER", "SUPERVISOR", "ADMIN");

    /**
     * Retrieves a user record by username, including the stored password hash.
     *
     * @param username the username to look up
     * @return the matching user, or {@code null} if no user exists with that username
     * @throws RuntimeException if a database error occurs
     */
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
            throw new RuntimeException(
                    "Database error while loading user.", e
            );
        }

        return null;
    }

    /**
     * Verifies a plain-text password against a stored PBKDF2 hash.
     *
     * @param password the plain-text password to check
     * @param storedHash the stored hash in the format produced by {@link PasswordHasher#hashPassword(String)}
     * @return {@code true} if the password matches the stored hash
     */
    public boolean verifyPassword(String password, String storedHash) {
        return PasswordHasher.verifyPassword(password, storedHash);
    }

    /**
     * Authenticates a user by username and password.
     *
     * @param username the username to authenticate
     * @param password the plain-text password to verify
     * @return the authenticated user with the password hash cleared, or {@code null} if authentication fails
     */
    public User login(String username, String password) {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }

        User user = getUserByUsername(username.trim());

        if (user == null) {
            return null;
        }

        if (PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
            user.setPasswordHash(null);
            return user;
        }

        return null;
    }

    /**
     * Creates a new user account with a salted PBKDF2 password hash.
     *
     * @param username the desired username
     * @param password the plain-text password to hash and store
     * @param role the user's role; must be CASHIER, SUPERVISOR or ADMIN
     * @return {@code true} if the user was created, {@code false} if the input is invalid
     * @throws RuntimeException if a database error occurs
     */
    public boolean createUser(String username, String password, String role) {

        if (username == null || username.isBlank()
                || password == null || password.isEmpty()
                || role == null) {
            return false;
        }

        String normalizedRole = role.trim().toUpperCase(Locale.ROOT);

        if (!VALID_ROLES.contains(normalizedRole)) {
            return false;
        }

        String passwordHash = PasswordHasher.hashPassword(password);

        String sql = """
                INSERT INTO users (username, password_hash, role)
                VALUES (?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, passwordHash);
            ps.setString(3, normalizedRole);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Database error while creating user.", e
            );
        }
    }

    /**
     * Replaces a user's password with a new salted PBKDF2 hash.
     *
     * @param userId the ID of the user whose password is being changed
     * @param newPassword the new plain-text password to hash and store
     * @return {@code true} if the password was updated, {@code false} if the input is invalid
     * @throws RuntimeException if a database error occurs
     */
    public boolean updatePassword(int userId, String newPassword) {

        if (userId <= 0
                || newPassword == null || newPassword.isEmpty()) {
            return false;
        }

        String passwordHash = PasswordHasher.hashPassword(newPassword);

        String sql = """
                UPDATE users
                SET password_hash = ?
                WHERE user_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, passwordHash);
            ps.setInt(2, userId);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Database error while updating password.", e
            );
        }
    }

    /**
     * Changes a user's password after verifying their current password.
     *
     * @param username the username of the account being changed
     * @param currentPassword the current plain-text password, used for verification
     * @param newPassword the new plain-text password to store
     * @return {@code true} if the password was changed, {@code false} if verification fails
     */
    public boolean changePassword(
            String username,
            String currentPassword,
            String newPassword
    ) {

        User user = login(username, currentPassword);

        if (user == null) {
            return false;
        }

        return updatePassword(user.getUserId(), newPassword);
    }
}
