package dao;

import database.DBConnection;
import models.Claim;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClaimDAO {

    private static final String BASE_SELECT =
            "SELECT c.Claim_ID, c.Report_ID, c.User_ID, c.Claim_Date, c.Claim_Description, c.Claim_Status, " +
            "r.Item_Name, r.Report_Type, r.Status AS Report_Status, r.User_ID AS Report_Owner_ID, " +
            "u.Name AS Claimant_Name, u.Email AS Claimant_Email " +
            "FROM dbo.CLAIMS c " +
            "INNER JOIN dbo.REPORTS r ON c.Report_ID = r.Report_ID " +
            "INNER JOIN dbo.USERS u ON c.User_ID = u.User_ID ";

    public List<Claim> getAllClaims() throws SQLException {
        return queryClaims(BASE_SELECT + "ORDER BY c.Claim_Date DESC", null);
    }

    public List<Claim> getClaimsByUser(int userId) throws SQLException {
        List<Object> params = new ArrayList<>();
        params.add(userId);
        return queryClaims(BASE_SELECT + "WHERE c.User_ID = ? ORDER BY c.Claim_Date DESC", params);
    }

    public List<Claim> getClaimsRelevantToUser(int userId) throws SQLException {
        // Claims submitted by the user OR claims submitted on reports owned by the user
        List<Object> params = new ArrayList<>();
        params.add(userId);
        params.add(userId);
        return queryClaims(BASE_SELECT + "WHERE c.User_ID = ? OR r.User_ID = ? ORDER BY c.Claim_Date DESC", params);
    }

    public void submitClaim(int reportId, int userId, String description) throws SQLException {
        String checkReport = "SELECT Status, User_ID FROM dbo.REPORTS WHERE Report_ID = ?";
        String checkDuplicate = "SELECT COUNT(*) FROM dbo.CLAIMS WHERE Report_ID = ? AND User_ID = ?";
        String insertSql = "INSERT INTO dbo.CLAIMS (Report_ID, User_ID, Claim_Description, Claim_Status) VALUES (?, ?, ?, 'Pending')";

        try (Connection conn = DBConnection.getConnection()) {
            // Validate report exists and is claimable
            try (PreparedStatement ps = conn.prepareStatement(checkReport)) {
                ps.setInt(1, reportId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Report not found.");
                    }
                    String status = rs.getString("Status");
                    int ownerId = rs.getInt("User_ID");
                    if (ownerId == userId) {
                        throw new SQLException("You cannot submit a claim for your own report.");
                    }
                    if ("Resolved".equalsIgnoreCase(status) || "Closed".equalsIgnoreCase(status)) {
                        throw new SQLException("This report is not open for claims.");
                    }
                }
            }
            // Prevent duplicate
            try (PreparedStatement ps = conn.prepareStatement(checkDuplicate)) {
                ps.setInt(1, reportId);
                ps.setInt(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException("You have already submitted a claim for this report.");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, reportId);
                ps.setInt(2, userId);
                ps.setString(3, description.trim());
                ps.executeUpdate();
            }
        }
    }

    /**
     * Approves a claim using a JDBC transaction.
     * Allowed: admin OR report owner (finder/lost-item poster who owns the report).
     * Steps: verify pending -> approve claim -> update report status -> insert status history -> commit.
     * Rolls back on any failure.
     */
    public void approveClaim(int claimId, int actingUserId, boolean isAdmin) throws SQLException {
        String selectSql = "SELECT c.Claim_ID, c.Report_ID, c.Claim_Status, r.Status AS Report_Status, r.User_ID AS Report_Owner_ID " +
                           "FROM dbo.CLAIMS c INNER JOIN dbo.REPORTS r ON c.Report_ID = r.Report_ID " +
                           "WHERE c.Claim_ID = ?";
        String approveSql = "UPDATE dbo.CLAIMS SET Claim_Status = 'Approved' WHERE Claim_ID = ?";
        String rejectOthersSql = "UPDATE dbo.CLAIMS SET Claim_Status = 'Rejected' " +
                                 "WHERE Report_ID = ? AND Claim_ID <> ? AND Claim_Status = 'Pending'";
        String updateReportSql = "UPDATE dbo.REPORTS SET Status = 'Claimed' WHERE Report_ID = ?";
        String historySql = "INSERT INTO dbo.STATUS_HISTORY (Report_ID, Old_Status, New_Status) VALUES (?, ?, 'Claimed')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int reportId;
                String claimStatus;
                String oldReportStatus;
                int reportOwnerId;

                try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                    ps.setInt(1, claimId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Claim not found.");
                        }
                        claimStatus = rs.getString("Claim_Status");
                        reportId = rs.getInt("Report_ID");
                        oldReportStatus = rs.getString("Report_Status");
                        reportOwnerId = rs.getInt("Report_Owner_ID");
                    }
                }

                if (!isAdmin && actingUserId != reportOwnerId) {
                    throw new SQLException("Only the report owner or an admin can approve this claim.");
                }
                if (!"Pending".equalsIgnoreCase(claimStatus)) {
                    throw new SQLException("Only pending claims can be approved.");
                }

                try (PreparedStatement ps = conn.prepareStatement(approveSql)) {
                    ps.setInt(1, claimId);
                    ps.executeUpdate();
                }

                // Reject other pending claims for the same report to keep workflow consistent
                try (PreparedStatement ps = conn.prepareStatement(rejectOthersSql)) {
                    ps.setInt(1, reportId);
                    ps.setInt(2, claimId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(updateReportSql)) {
                    ps.setInt(1, reportId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(historySql)) {
                    ps.setInt(1, reportId);
                    ps.setString(2, oldReportStatus);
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

    public void rejectClaim(int claimId, int actingUserId, boolean isAdmin) throws SQLException {
        String selectSql = "SELECT c.Claim_Status, r.User_ID AS Report_Owner_ID " +
                           "FROM dbo.CLAIMS c INNER JOIN dbo.REPORTS r ON c.Report_ID = r.Report_ID WHERE c.Claim_ID = ?";
        String updateSql = "UPDATE dbo.CLAIMS SET Claim_Status = 'Rejected' WHERE Claim_ID = ? AND Claim_Status = 'Pending'";
        try (Connection conn = DBConnection.getConnection()) {
            String status;
            int reportOwnerId;
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setInt(1, claimId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Claim not found.");
                    status = rs.getString("Claim_Status");
                    reportOwnerId = rs.getInt("Report_Owner_ID");
                }
            }
            if (!isAdmin && actingUserId != reportOwnerId) {
                throw new SQLException("Only the report owner or an admin can reject this claim.");
            }
            if (!"Pending".equalsIgnoreCase(status)) {
                throw new SQLException("Claim is not pending.");
            }
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setInt(1, claimId);
                ps.executeUpdate();
            }
        }
    }

    private List<Claim> queryClaims(String sql, List<Object> params) throws SQLException {
        List<Claim> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (params != null) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Claim c = new Claim();
                    c.setClaimId(rs.getInt("Claim_ID"));
                    c.setReportId(rs.getInt("Report_ID"));
                    c.setUserId(rs.getInt("User_ID"));
                    Timestamp ts = rs.getTimestamp("Claim_Date");
                    c.setClaimDate(ts == null ? null : ts.toLocalDateTime());
                    c.setClaimDescription(rs.getString("Claim_Description"));
                    c.setClaimStatus(rs.getString("Claim_Status"));
                    c.setItemName(rs.getString("Item_Name"));
                    c.setReportType(rs.getString("Report_Type"));
                    c.setReportStatus(rs.getString("Report_Status"));
                    c.setReportOwnerId(rs.getInt("Report_Owner_ID"));
                    c.setClaimantName(rs.getString("Claimant_Name"));
                    c.setClaimantEmail(rs.getString("Claimant_Email"));
                    list.add(c);
                }
            }
        }
        return list;
    }
}
