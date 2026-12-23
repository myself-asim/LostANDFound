package dao;

import database.DBConnection;
import models.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    public List<Category> getAllCategories() throws SQLException {
        String sql = "SELECT Category_ID, Category_Name, Description FROM dbo.CATEGORIES ORDER BY Category_Name";
        List<Category> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(
                        rs.getInt("Category_ID"),
                        rs.getString("Category_Name"),
                        rs.getString("Description")));
            }
        }
        return list;
    }

    public void addCategory(String name, String description) throws SQLException {
        String sql = "INSERT INTO dbo.CATEGORIES (Category_Name, Description) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, description == null ? null : description.trim());
            ps.executeUpdate();
        }
    }

    public void updateCategory(int id, String name, String description) throws SQLException {
        String sql = "UPDATE dbo.CATEGORIES SET Category_Name = ?, Description = ? WHERE Category_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, description == null ? null : description.trim());
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void deleteCategory(int id) throws SQLException {
        String check = "SELECT COUNT(*) FROM dbo.REPORTS WHERE Category_ID = ?";
        String sql = "DELETE FROM dbo.CATEGORIES WHERE Category_ID = ?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(check)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException("Cannot delete category: it is used by existing reports.");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        }
    }
}
