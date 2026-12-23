package dao;

import database.DBConnection;
import models.Report;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportDAO {

    private static final String BASE_SELECT =
            "SELECT r.Report_ID, r.User_ID, r.Category_ID, r.Location_ID, r.Item_Name, r.Description, " +
            "r.Report_Type, r.Report_Date, r.Status, " +
            "u.Name AS Reporter_Name, c.Category_Name, l.Location_Name " +
            "FROM dbo.REPORTS r " +
            "INNER JOIN dbo.USERS u ON r.User_ID = u.User_ID " +
            "INNER JOIN dbo.CATEGORIES c ON r.Category_ID = c.Category_ID " +
            "INNER JOIN dbo.LOCATIONS l ON r.Location_ID = l.Location_ID ";

    public List<Report> getAllReports() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY r.Report_Date DESC";
        return queryReports(sql, null);
    }

    public List<Report> searchReports(String keyword, String type, Integer categoryId, Integer locationId) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        sql.append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (r.Item_Name LIKE ? OR r.Description LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (type != null && !type.trim().isEmpty() && !"All".equalsIgnoreCase(type)) {
            sql.append("AND r.Report_Type = ? ");
            params.add(type.trim());
        }
        if (categoryId != null && categoryId > 0) {
            sql.append("AND r.Category_ID = ? ");
            params.add(categoryId);
        }
        if (locationId != null && locationId > 0) {
            sql.append("AND r.Location_ID = ? ");
            params.add(locationId);
        }
        sql.append("ORDER BY r.Report_Date DESC");
        return queryReports(sql.toString(), params);
    }

    public List<Report> getRecentReports(int limit) throws SQLException {
        String sql = "SELECT TOP (?) " +
                "r.Report_ID, r.User_ID, r.Category_ID, r.Location_ID, r.Item_Name, r.Description, " +
                "r.Report_Type, r.Report_Date, r.Status, " +
                "u.Name AS Reporter_Name, c.Category_Name, l.Location_Name " +
                "FROM dbo.REPORTS r " +
                "INNER JOIN dbo.USERS u ON r.User_ID = u.User_ID " +
                "INNER JOIN dbo.CATEGORIES c ON r.Category_ID = c.Category_ID " +
                "INNER JOIN dbo.LOCATIONS l ON r.Location_ID = l.Location_ID " +
                "ORDER BY r.Report_Date DESC";
        List<Object> params = new ArrayList<>();
        params.add(limit);
        return queryReports(sql, params);
    }

    public void createReport(Report report) throws SQLException {
        String insertSql = "INSERT INTO dbo.REPORTS " +
                "(User_ID, Category_ID, Location_ID, Item_Name, Description, Report_Type, Status) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'Open')";
        String historySql = "INSERT INTO dbo.STATUS_HISTORY (Report_ID, Old_Status, New_Status) VALUES (?, NULL, 'Open')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newId;
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, report.getUserId());
                    ps.setInt(2, report.getCategoryId());
                    ps.setInt(3, report.getLocationId());
                    ps.setString(4, report.getItemName().trim());
                    ps.setString(5, report.getDescription().trim());
                    ps.setString(6, report.getReportType());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            newId = keys.getInt(1);
                        } else {
                            throw new SQLException("Failed to retrieve new report ID.");
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(historySql)) {
                    ps.setInt(1, newId);
                    ps.executeUpdate();
                }
                conn.commit();
                report.setReportId(newId);
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void updateReport(Report report) throws SQLException {
        String sql = "UPDATE dbo.REPORTS SET Category_ID = ?, Location_ID = ?, Item_Name = ?, " +
                     "Description = ?, Report_Type = ?, Status = ? WHERE Report_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, report.getCategoryId());
            ps.setInt(2, report.getLocationId());
            ps.setString(3, report.getItemName().trim());
            ps.setString(4, report.getDescription().trim());
            ps.setString(5, report.getReportType());
            ps.setString(6, report.getStatus());
            ps.setInt(7, report.getReportId());
            ps.executeUpdate();
        }
    }

    public void deleteReport(int reportId) throws SQLException {
        String deletePhotos = "DELETE FROM dbo.REPORT_PHOTOS WHERE Report_ID = ?";
        String deleteClaims = "DELETE FROM dbo.CLAIMS WHERE Report_ID = ?";
        String deleteHistory = "DELETE FROM dbo.STATUS_HISTORY WHERE Report_ID = ?";
        String deleteReport = "DELETE FROM dbo.REPORTS WHERE Report_ID = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(deletePhotos);
                 PreparedStatement ps2 = conn.prepareStatement(deleteClaims);
                 PreparedStatement ps3 = conn.prepareStatement(deleteHistory);
                 PreparedStatement ps4 = conn.prepareStatement(deleteReport)) {

                ps1.setInt(1, reportId);
                ps1.executeUpdate();

                ps2.setInt(1, reportId);
                ps2.executeUpdate();

                ps3.setInt(1, reportId);
                ps3.executeUpdate();

                ps4.setInt(1, reportId);
                int affected = ps4.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Report not found.");
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void updateStatus(int reportId, String newStatus) throws SQLException {
        String selectSql = "SELECT Status FROM dbo.REPORTS WHERE Report_ID = ?";
        String updateSql = "UPDATE dbo.REPORTS SET Status = ? WHERE Report_ID = ?";
        String historySql = "INSERT INTO dbo.STATUS_HISTORY (Report_ID, Old_Status, New_Status) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String oldStatus = null;
                try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                    ps.setInt(1, reportId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            oldStatus = rs.getString("Status");
                        } else {
                            throw new SQLException("Report not found.");
                        }
                    }
                }

                if (oldStatus != null && oldStatus.equalsIgnoreCase(newStatus)) {
                    conn.commit(); // no-op
                    return;
                }

                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, newStatus);
                    ps.setInt(2, reportId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(historySql)) {
                    ps.setInt(1, reportId);
                    ps.setString(2, oldStatus);
                    ps.setString(3, newStatus);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Map<String, Integer> getDashboardStats() throws SQLException {
        String sql = "SELECT " +
                "COUNT(CASE WHEN Report_Type = 'Lost' THEN 1 END) AS LostCount, " +
                "COUNT(CASE WHEN Report_Type = 'Found' THEN 1 END) AS FoundCount, " +
                "COUNT(CASE WHEN Status = 'Resolved' THEN 1 END) AS ResolvedCount " +
                "FROM dbo.REPORTS";
        String pendingClaimsSql = "SELECT COUNT(*) AS PendingClaims FROM dbo.CLAIMS WHERE Claim_Status = 'Pending'";

        Map<String, Integer> stats = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("lost", rs.getInt("LostCount"));
                    stats.put("found", rs.getInt("FoundCount"));
                    stats.put("resolved", rs.getInt("ResolvedCount"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(pendingClaimsSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("pendingClaims", rs.getInt("PendingClaims"));
                }
            }
        }
        return stats;
    }

    private List<Report> queryReports(String sql, List<Object> params) throws SQLException {
        List<Report> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (params != null) {
                for (int i = 0; i < params.size(); i++) {
                    Object p = params.get(i);
                    int idx = i + 1;
                    if (p instanceof Integer) {
                        ps.setInt(idx, (Integer) p);
                    } else {
                        ps.setString(idx, p.toString());
                    }
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapReport(rs));
                }
            }
        }
        return list;
    }

    private Report mapReport(ResultSet rs) throws SQLException {
        Report r = new Report();
        r.setReportId(rs.getInt("Report_ID"));
        r.setUserId(rs.getInt("User_ID"));
        r.setCategoryId(rs.getInt("Category_ID"));
        r.setLocationId(rs.getInt("Location_ID"));
        r.setItemName(rs.getString("Item_Name"));
        r.setDescription(rs.getString("Description"));
        r.setReportType(rs.getString("Report_Type"));
        Timestamp ts = rs.getTimestamp("Report_Date");
        r.setReportDate(ts == null ? null : ts.toLocalDateTime());
        r.setStatus(rs.getString("Status"));
        r.setReporterName(rs.getString("Reporter_Name"));
        r.setCategoryName(rs.getString("Category_Name"));
        r.setLocationName(rs.getString("Location_Name"));
        return r;
    }
}
