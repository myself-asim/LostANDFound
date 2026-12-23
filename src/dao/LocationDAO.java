package dao;

import database.DBConnection;
import models.Location;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LocationDAO {

    public List<Location> getAllLocations() throws SQLException {
        String sql = "SELECT Location_ID, Location_Name, Description FROM dbo.LOCATIONS ORDER BY Location_Name";
        List<Location> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Location(
                        rs.getInt("Location_ID"),
                        rs.getString("Location_Name"),
                        rs.getString("Description")));
            }
        }
        return list;
    }

    public void addLocation(String name, String description) throws SQLException {
        String sql = "INSERT INTO dbo.LOCATIONS (Location_Name, Description) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, description == null ? null : description.trim());
            ps.executeUpdate();
        }
    }

    public void updateLocation(int id, String name, String description) throws SQLException {
        String sql = "UPDATE dbo.LOCATIONS SET Location_Name = ?, Description = ? WHERE Location_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, description == null ? null : description.trim());
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void deleteLocation(int id) throws SQLException {
        String check = "SELECT COUNT(*) FROM dbo.REPORTS WHERE Location_ID = ?";
        String sql = "DELETE FROM dbo.LOCATIONS WHERE Location_ID = ?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(check)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException("Cannot delete location: it is used by existing reports.");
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
