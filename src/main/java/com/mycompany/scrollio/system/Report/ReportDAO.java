package com.mycompany.scrollio.system.Report;

import com.mycompany.scrollio.DBConfig;
import com.mycompany.scrollio.system.Report.Report;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {
    private static final Logger logger = LoggerFactory.getLogger(ReportDAO.class);

    // Create new report
    public Long createReport(Report report) throws  SQLException {
        String sql = "INSERT INTO reports (reporter_id, video_id, report_type, reason, description, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, report.getReporterId());
            stmt.setLong(2, report.getVideoId());
            stmt.setString(3, report.getReportType());
            stmt.setString(4, report.getReason());
            stmt.setString(5, report.getDescription());
            stmt.setString(6, report.getStatus() != null ? report.getStatus() : "PENDING");
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating report failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long reportId = generatedKeys.getLong(1);
                    logger.info("Created report with ID: {} for video: {} by user: {}", 
                              reportId, report.getVideoId(), report.getReporterId());
                    return reportId;
                } else {
                    throw new SQLException("Creating report failed, no ID obtained.");
                }
            }
        }
    }

    // Get report by ID
    public Report getReportById(Long id) throws  SQLException {
        String sql = "SELECT r.*, u.username as reporter_username, v.title as video_title " +
                    "FROM reports r " +
                    "JOIN users u ON r.reporter_id = u.id " +
                    "JOIN videos v ON r.video_id = v.id " +
                    "WHERE r.id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToReport(rs);
                }
            }
        }
        return null;
    }

    // Update report
    public boolean updateReport(Report report) throws  SQLException {
        String sql = "UPDATE reports SET report_type = ?, reason = ?, description = ?, status = ?, " +
                    "moderator_id = ?, moderator_notes = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, report.getReportType());
            stmt.setString(2, report.getReason());
            stmt.setString(3, report.getDescription());
            stmt.setString(4, report.getStatus());
            stmt.setObject(5, report.getModeratorId());
            stmt.setString(6, report.getModeratorNotes());
            stmt.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(8, report.getId());
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Updated report with ID: {}, affected rows: {}", report.getId(), affectedRows);
            return affectedRows > 0;
        }
    }

    // Delete report
    public boolean deleteReport(Long id) throws  SQLException {
        String sql = "DELETE FROM reports WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted report with ID: {}, affected rows: {}", id, affectedRows);
            return affectedRows > 0;
        }
    }

    // Get all reports with pagination
    public List<Report> getAllReports(int limit, int offset) throws  SQLException {
        String sql = "SELECT r.*, u.username as reporter_username, v.title as video_title " +
                    "FROM reports r " +
                    "JOIN users u ON r.reporter_id = u.id " +
                    "JOIN videos v ON r.video_id = v.id " +
                    "ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
        
        List<Report> reports = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reports.add(mapResultSetToReport(rs));
                }
            }
        }
        return reports;
    }

    // Get reports by status
    public List<Report> getReportsByStatus(String status, int limit, int offset) throws  SQLException {
        String sql = "SELECT r.*, u.username as reporter_username, v.title as video_title " +
                    "FROM reports r " +
                    "JOIN users u ON r.reporter_id = u.id " +
                    "JOIN videos v ON r.video_id = v.id " +
                    "WHERE r.status = ? " +
                    "ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
        
        List<Report> reports = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reports.add(mapResultSetToReport(rs));
                }
            }
        }
        return reports;
    }

    // Get reports for a video
    public List<Report> getReportsForVideo(Long videoId, int limit, int offset) throws  SQLException {
        String sql = "SELECT r.*, u.username as reporter_username, v.title as video_title " +
                    "FROM reports r " +
                    "JOIN users u ON r.reporter_id = u.id " +
                    "JOIN videos v ON r.video_id = v.id " +
                    "WHERE r.video_id = ? " +
                    "ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
        
        List<Report> reports = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reports.add(mapResultSetToReport(rs));
                }
            }
        }
        return reports;
    }

    // Get reports by reporter
    public List<Report> getReportsByReporter(Long reporterId, int limit, int offset) throws  SQLException {
        String sql = "SELECT r.*, u.username as reporter_username, v.title as video_title " +
                    "FROM reports r " +
                    "JOIN users u ON r.reporter_id = u.id " +
                    "JOIN videos v ON r.video_id = v.id " +
                    "WHERE r.reporter_id = ? " +
                    "ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
        
        List<Report> reports = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, reporterId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reports.add(mapResultSetToReport(rs));
                }
            }
        }
        return reports;
    }

    // Update report status
    public boolean updateReportStatus(Long reportId, String status, Long moderatorId, String moderatorNotes) throws  SQLException {
        String sql = "UPDATE reports SET status = ?, moderator_id = ?, moderator_notes = ?, " +
                    "updated_at = ?, resolved_at = ? WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setObject(2, moderatorId);
            stmt.setString(3, moderatorNotes);
            stmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            
            if ("RESOLVED".equals(status) || "REJECTED".equals(status)) {
                stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            } else {
                stmt.setNull(5, Types.TIMESTAMP);
            }
            
            stmt.setLong(6, reportId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Updated report ID: {} status to: {} by moderator: {}", reportId, status, moderatorId);
            return affectedRows > 0;
        }
    }

    // Get report statistics
    public int getReportCountByStatus(String status) throws  SQLException {
        String sql = "SELECT COUNT(*) FROM reports WHERE status = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    // Get reports by type
    public List<Report> getReportsByType(String reportType, int limit, int offset) throws  SQLException {
        String sql = "SELECT r.*, u.username as reporter_username, v.title as video_title " +
                    "FROM reports r " +
                    "JOIN users u ON r.reporter_id = u.id " +
                    "JOIN videos v ON r.video_id = v.id " +
                    "WHERE r.report_type = ? " +
                    "ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
        
        List<Report> reports = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, reportType);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reports.add(mapResultSetToReport(rs));
                }
            }
        }
        return reports;
    }

    private Report mapResultSetToReport(ResultSet rs) throws SQLException {
        Report report = new Report();
        report.setId(rs.getLong("id"));
        report.setReporterId(rs.getLong("reporter_id"));
        report.setVideoId(rs.getLong("video_id"));
        report.setReportType(rs.getString("report_type"));
        report.setReason(rs.getString("reason"));
        report.setDescription(rs.getString("description"));
        report.setStatus(rs.getString("status"));
        
        Long moderatorId = rs.getLong("moderator_id");
        if (!rs.wasNull()) {
            report.setModeratorId(moderatorId);
        }
        
        report.setModeratorNotes(rs.getString("moderator_notes"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            report.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            report.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        Timestamp resolvedAt = rs.getTimestamp("resolved_at");
        if (resolvedAt != null) {
            report.setResolvedAt(resolvedAt.toLocalDateTime());
        }
        
        // Additional display fields
        report.setReporterUsername(rs.getString("reporter_username"));
        report.setVideoTitle(rs.getString("video_title"));
        
        return report;
    }
} 