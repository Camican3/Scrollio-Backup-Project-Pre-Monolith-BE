package com.mycompany.scrollio.system.Report;

import com.mycompany.scrollio.system.Report.ReportDAO;
import com.mycompany.scrollio.system.Video.VideoDAO;
import com.mycompany.scrollio.system.Report.Report;
import com.mycompany.scrollio.system.Video.Video;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.HashMap;

public class ReportService {
    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);
    private final ReportDAO reportDAO;
    private final VideoDAO videoDAO;

    public ReportService() {
        this.reportDAO = new ReportDAO();
        this.videoDAO = new VideoDAO();
    }

    // Create new report
    public Long createReport(Long reporterId, Long videoId, String reportType, String reason, String description) throws SQLException {
        // Validate inputs
        if (reporterId == null) {
            throw new IllegalArgumentException("Reporter ID cannot be null");
        }
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }
        if (reportType == null || reportType.trim().isEmpty()) {
            throw new IllegalArgumentException("Report type cannot be empty");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Report reason cannot be empty");
        }

        // Validate report type
        if (!isValidReportType(reportType)) {
            throw new IllegalArgumentException("Invalid report type: " + reportType);
        }

        // Check if video exists
        Video video = videoDAO.getVideoById(videoId).orElse(null);
        if (video == null) {
            throw new IllegalArgumentException("Video not found with ID: " + videoId);
        }

        // Check if user is reporting their own video
        if (reporterId.equals(video.getUserId())) {
            throw new IllegalArgumentException("Cannot report your own video");
        }

        // Create report
        Report report = new Report();
        report.setReporterId(reporterId);
        report.setVideoId(videoId);
        report.setReportType(reportType.toUpperCase());
        report.setReason(reason.trim());
        report.setDescription(description != null ? description.trim() : null);
        report.setStatus("PENDING");

        Long reportId = reportDAO.createReport(report);
        logger.info("Created report ID: {} for video: {} by user: {}", reportId, videoId, reporterId);
        return reportId;
    }

    // Get report by ID
    public Report getReportById(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Report ID cannot be null");
        }

        Report report = reportDAO.getReportById(id);
        if (report == null) {
            logger.warn("Report not found with ID: {}", id);
        }
        return report;
    }

    // Update report
    public boolean updateReport(Long id, String reportType, String reason, String description) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Report ID cannot be null");
        }

        Report report = reportDAO.getReportById(id);
        if (report == null) {
            logger.warn("Report not found with ID: {}", id);
            return false;
        }

        if (reportType != null && !reportType.trim().isEmpty()) {
            if (!isValidReportType(reportType)) {
                throw new IllegalArgumentException("Invalid report type: " + reportType);
            }
            report.setReportType(reportType.toUpperCase());
        }

        if (reason != null) {
            report.setReason(reason.trim());
        }

        if (description != null) {
            report.setDescription(description.trim());
        }

        boolean updated = reportDAO.updateReport(report);
        if (updated) {
            logger.info("Updated report with ID: {}", id);
        }
        return updated;
    }

    // Delete report
    public boolean deleteReport(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Report ID cannot be null");
        }

        boolean deleted = reportDAO.deleteReport(id);
        if (deleted) {
            logger.info("Deleted report with ID: {}", id);
        }
        return deleted;
    }

    // Get all reports with pagination
    public List<Report> getAllReports(int limit, int offset) throws SQLException {
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return reportDAO.getAllReports(limit, offset);
    }

    // Get reports by status
    public List<Report> getReportsByStatus(String status, int limit, int offset) throws SQLException {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }

        if (!isValidStatus(status)) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return reportDAO.getReportsByStatus(status.toUpperCase(), limit, offset);
    }

    // Get reports for a video
    public List<Report> getReportsForVideo(Long videoId, int limit, int offset) throws SQLException {
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return reportDAO.getReportsForVideo(videoId, limit, offset);
    }

    // Get reports by reporter
    public List<Report> getReportsByReporter(Long reporterId, int limit, int offset) throws SQLException {
        if (reporterId == null) {
            throw new IllegalArgumentException("Reporter ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return reportDAO.getReportsByReporter(reporterId, limit, offset);
    }

    // Update report status (moderation action)
    public boolean updateReportStatus(Long reportId, String status, Long moderatorId, String moderatorNotes) throws SQLException {
        if (reportId == null) {
            throw new IllegalArgumentException("Report ID cannot be null");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }
        if (!isValidStatus(status)) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }

        Report report = reportDAO.getReportById(reportId);
        if (report == null) {
            logger.warn("Report not found with ID: {}", reportId);
            return false;
        }

        // Update report status
        boolean updated = reportDAO.updateReportStatus(reportId, status.toUpperCase(), moderatorId, moderatorNotes);
        
        if (updated) {
            logger.info("Updated report ID: {} status to: {} by moderator: {}", reportId, status, moderatorId);
            
            // Handle video moderation based on report status
            if ("APPROVED".equals(status.toUpperCase())) {
                handleApprovedReport(report);
            } else if ("REJECTED".equals(status.toUpperCase())) {
                handleRejectedReport(report);
            }
        }
        
        return updated;
    }

    // Get report statistics
    public Map<String, Object> getReportStatistics() throws SQLException {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("pending_count", reportDAO.getReportCountByStatus("PENDING"));
        stats.put("approved_count", reportDAO.getReportCountByStatus("APPROVED"));
        stats.put("rejected_count", reportDAO.getReportCountByStatus("REJECTED"));
        stats.put("resolved_count", reportDAO.getReportCountByStatus("RESOLVED"));
        
        return stats;
    }

    // Get reports by type
    public List<Report> getReportsByType(String reportType, int limit, int offset) throws SQLException {
        if (reportType == null || reportType.trim().isEmpty()) {
            throw new IllegalArgumentException("Report type cannot be empty");
        }

        if (!isValidReportType(reportType)) {
            throw new IllegalArgumentException("Invalid report type: " + reportType);
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return reportDAO.getReportsByType(reportType.toUpperCase(), limit, offset);
    }

    // Handle approved report
    private void handleApprovedReport(Report report) throws SQLException {
        // Business logic for approved reports
        // Could include: hiding video, warning user, etc.
        logger.info("Handling approved report for video: {}", report.getVideoId());
        
        // Example: Hide the video
        Optional<Video> videoOpt = videoDAO.getVideoById(report.getVideoId());
        if (videoOpt.isPresent()) {
            Video video = videoOpt.get();
            video.setStatus("HIDDEN");
            videoDAO.updateVideo(video);
            logger.info("Hidden video: {} due to approved report", report.getVideoId());
        }
    }

    // Handle rejected report
    private void handleRejectedReport(Report report) throws SQLException {
        // Business logic for rejected reports
        // Could include: notifying reporter, etc.
        logger.info("Handling rejected report for video: {}", report.getVideoId());
    }

    // Validate report type
    private boolean isValidReportType(String reportType) {
        if (reportType == null) return false;
        
        String[] validTypes = {
            "INAPPROPRIATE_CONTENT",
            "VIOLENCE",
            "HARASSMENT",
            "COPYRIGHT_VIOLATION",
            "SPAM",
            "MISLEADING",
            "OTHER"
        };
        
        for (String validType : validTypes) {
            if (validType.equalsIgnoreCase(reportType)) {
                return true;
            }
        }
        return false;
    }

    // Validate status
    private boolean isValidStatus(String status) {
        if (status == null) return false;
        
        String[] validStatuses = {
            "PENDING",
            "APPROVED",
            "REJECTED",
            "RESOLVED"
        };
        
        for (String validStatus : validStatuses) {
            if (validStatus.equalsIgnoreCase(status)) {
                return true;
            }
        }
        return false;
    }

    // Get report statistics for dashboard
    public Map<String, Object> getDashboardStatistics() throws SQLException {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Report counts by status
        dashboard.put("pending_reports", reportDAO.getReportCountByStatus("PENDING"));
        dashboard.put("approved_reports", reportDAO.getReportCountByStatus("APPROVED"));
        dashboard.put("rejected_reports", reportDAO.getReportCountByStatus("REJECTED"));
        dashboard.put("resolved_reports", reportDAO.getReportCountByStatus("RESOLVED"));
        
        // Recent reports
        List<Report> recentReports = reportDAO.getAllReports(10, 0);
        dashboard.put("recent_reports", recentReports);
        
        return dashboard;
    }

    public Long createReport(Report report) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createReport'");
    }

    public boolean updateReportStatus(Report report) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateReportStatus'");
    }
} 