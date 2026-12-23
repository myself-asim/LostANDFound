package dao;

import database.DBConnection;
import models.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public String hashPassword(String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    public User authenticate(String email, String plainPassword) throws SQLException {
        String sql = "SELECT User_ID, Name, Email, Password_Hash, Phone, Role, Created_At " +
                     "FROM dbo.USERS WHERE Email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("Password_Hash");
                    String inputHash = hashPassword(plainPassword);
                    if (storedHash != null && storedHash.equalsIgnoreCase(inputHash)) {
                        return mapUser(rs);
                    }
                }
            }
        }
        return null;
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM dbo.USERS WHERE Email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void register(User user, String plainPassword) throws SQLException {
        String sql = "INSERT INTO dbo.USERS (Name, Email, Password_Hash, Phone, Role) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName().trim());
            ps.setString(2, user.getEmail().trim().toLowerCase());
            ps.setString(3, hashPassword(plainPassword));
            ps.setString(4, user.getPhone() == null ? null : user.getPhone().trim());
            ps.setString(5, user.getRole() == null ? "User" : user.getRole());
            ps.executeUpdate();
        }
    }

    public List<User> getAllUsers() throws SQLException {
        String sql = "SELECT User_ID, Name, Email, Password_Hash, Phone, Role, Created_At " +
                     "FROM dbo.USERS ORDER BY Created_At DESC";
        List<User> users = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapUser(rs));
            }
        }
        return users;
    }

    public void updateRole(int userId, String role) throws SQLException {
        String sql = "UPDATE dbo.USERS SET Role = ? WHERE User_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void deleteUser(int userId) throws SQLException {
        // Prevent deleting users who own reports/claims for integrity in this simple app.
        String checkReports = "SELECT COUNT(*) FROM dbo.REPORTS WHERE User_ID = ?";
        String checkClaims = "SELECT COUNT(*) FROM dbo.CLAIMS WHERE User_ID = ?";
        String deleteSql = "DELETE FROM dbo.USERS WHERE User_ID = ?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(checkReports)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException("Cannot delete user: user has existing reports.");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(checkClaims)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException("Cannot delete user: user has existing claims.");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("User_ID"));
        user.setName(rs.getString("Name"));
        user.setEmail(rs.getString("Email"));
        user.setPasswordHash(rs.getString("Password_Hash"));
        user.setPhone(rs.getString("Phone"));
        user.setRole(rs.getString("Role"));
        Timestamp ts = rs.getTimestamp("Created_At");
        user.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
        return user;
    }
}
