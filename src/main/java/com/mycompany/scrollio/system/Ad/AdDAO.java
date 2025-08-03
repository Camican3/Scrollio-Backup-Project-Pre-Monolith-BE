package com.mycompany.scrollio.system.Ad;

import com.mycompany.scrollio.DBConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AdDAO {
    private static final Logger logger = LoggerFactory.getLogger(AdDAO.class);
    

    // Create new ad
    public Long createAd(Ad ad) throws  SQLException {
        String sql = "INSERT INTO ads (advertiser_id, title, description, image_url, video_url, target_url, " +
                    "ad_type, placement, budget, daily_budget, status, start_date, end_date) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, ad.getAdvertiserId());
            stmt.setString(2, ad.getTitle());
            stmt.setString(3, ad.getDescription());
            stmt.setString(4, ad.getImageUrl());
            stmt.setString(5, ad.getVideoUrl());
            stmt.setString(6, ad.getTargetUrl());
            stmt.setString(7, ad.getAdType());
            stmt.setString(8, ad.getPlacement());
            stmt.setObject(9, ad.getBudget());
            stmt.setObject(10, ad.getDailyBudget());
            stmt.setString(11, ad.getStatus() != null ? ad.getStatus() : "ACTIVE");
            stmt.setObject(12, ad.getStartDate());
            stmt.setObject(13, ad.getEndDate());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating ad failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long adId = generatedKeys.getLong(1);
                    logger.info("Created ad with ID: {} for advertiser: {}", adId, ad.getAdvertiserId());
                    return adId;
                } else {
                    throw new SQLException("Creating ad failed, no ID obtained.");
                }
            }
        }
    }

    // Get ad by ID
    public Ad getAdById(Long id) throws  SQLException {
        String sql = "SELECT a.*, u.username as advertiser_name, u.profile_picture_url as advertiser_logo_url " +
                    "FROM ads a " +
                    "JOIN users u ON a.advertiser_id = u.id " +
                    "WHERE a.id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAd(rs);
                }
            }
        }
        return null;
    }

    // Update ad
    public boolean updateAd(Ad ad) throws  SQLException {
        String sql = "UPDATE ads SET title = ?, description = ?, image_url = ?, video_url = ?, " +
                    "target_url = ?, ad_type = ?, placement = ?, budget = ?, daily_budget = ?, " +
                    "status = ?, start_date = ?, end_date = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, ad.getTitle());
            stmt.setString(2, ad.getDescription());
            stmt.setString(3, ad.getImageUrl());
            stmt.setString(4, ad.getVideoUrl());
            stmt.setString(5, ad.getTargetUrl());
            stmt.setString(6, ad.getAdType());
            stmt.setString(7, ad.getPlacement());
            stmt.setObject(8, ad.getBudget());
            stmt.setObject(9, ad.getDailyBudget());
            stmt.setString(10, ad.getStatus());
            stmt.setObject(11, ad.getStartDate());
            stmt.setObject(12, ad.getEndDate());
            stmt.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(14, ad.getId());
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Updated ad with ID: {}, affected rows: {}", ad.getId(), affectedRows);
            return affectedRows > 0;
        }
    }

    // Delete ad
    public boolean deleteAd(Long id) throws  SQLException {
        String sql = "DELETE FROM ads WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted ad with ID: {}, affected rows: {}", id, affectedRows);
            return affectedRows > 0;
        }
    }

    // Get active ads for placement
    public List<Ad> getActiveAdsByPlacement(String placement, int limit) throws  SQLException {
        String sql = "SELECT a.*, u.username as advertiser_name, u.profile_picture_url as advertiser_logo_url " +
                    "FROM ads a " +
                    "JOIN users u ON a.advertiser_id = u.id " +
                    "WHERE a.placement = ? AND a.status = 'ACTIVE' " +
                    "AND (a.start_date IS NULL OR a.start_date <= NOW()) " +
                    "AND (a.end_date IS NULL OR a.end_date >= NOW()) " +
                    "ORDER BY a.impression_count ASC LIMIT ?";
        
        List<Ad> ads = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, placement);
            stmt.setInt(2, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ads.add(mapResultSetToAd(rs));
                }
            }
        }
        return ads;
    }

    // Get ads by advertiser
    public List<Ad> getAdsByAdvertiser(Long advertiserId, int limit, int offset) throws  SQLException {
        String sql = "SELECT a.*, u.username as advertiser_name, u.profile_picture_url as advertiser_logo_url " +
                    "FROM ads a " +
                    "JOIN users u ON a.advertiser_id = u.id " +
                    "WHERE a.advertiser_id = ? " +
                    "ORDER BY a.created_at DESC LIMIT ? OFFSET ?";
        
        List<Ad> ads = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, advertiserId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ads.add(mapResultSetToAd(rs));
                }
            }
        }
        return ads;
    }

    // Update ad impression count
    public boolean incrementImpressionCount(Long adId) throws  SQLException {
        String sql = "UPDATE ads SET impression_count = impression_count + 1, updated_at = ? WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(2, adId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Incremented impression count for ad ID: {}", adId);
            return affectedRows > 0;
        }
    }

    // Update ad click count
    public boolean incrementClickCount(Long adId) throws  SQLException {
        String sql = "UPDATE ads SET click_count = click_count + 1, updated_at = ? WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(2, adId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Incremented click count for ad ID: {}", adId);
            return affectedRows > 0;
        }
    }

    // Get ad statistics
    public Ad getAdStatistics(Long adId) throws  SQLException {
        String sql = "SELECT a.*, u.username as advertiser_name, u.profile_picture_url as advertiser_logo_url " +
                    "FROM ads a " +
                    "JOIN users u ON a.advertiser_id = u.id " +
                    "WHERE a.id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, adId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAd(rs);
                }
            }
        }
        return null;
    }

    // Get ads by status
    public List<Ad> getAdsByStatus(String status, int limit, int offset) throws  SQLException {
        String sql = "SELECT a.*, u.username as advertiser_name, u.profile_picture_url as advertiser_logo_url " +
                    "FROM ads a " +
                    "JOIN users u ON a.advertiser_id = u.id " +
                    "WHERE a.status = ? " +
                    "ORDER BY a.created_at DESC LIMIT ? OFFSET ?";
        
        List<Ad> ads = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ads.add(mapResultSetToAd(rs));
                }
            }
        }
        return ads;
    }

    private Ad mapResultSetToAd(ResultSet rs) throws SQLException {
        Ad ad = new Ad();
        ad.setId(rs.getLong("id"));
        ad.setAdvertiserId(rs.getLong("advertiser_id"));
        ad.setTitle(rs.getString("title"));
        ad.setDescription(rs.getString("description"));
        ad.setImageUrl(rs.getString("image_url"));
        ad.setVideoUrl(rs.getString("video_url"));
        ad.setTargetUrl(rs.getString("target_url"));
        ad.setAdType(rs.getString("ad_type"));
        ad.setPlacement(rs.getString("placement"));
        
        Double budget = rs.getDouble("budget");
        if (!rs.wasNull()) {
            ad.setBudget(budget);
        }
        
        Double dailyBudget = rs.getDouble("daily_budget");
        if (!rs.wasNull()) {
            ad.setDailyBudget(dailyBudget);
        }
        
        ad.setImpressionCount(rs.getInt("impression_count"));
        ad.setClickCount(rs.getInt("click_count"));
        ad.setStatus(rs.getString("status"));
        
        Timestamp startDate = rs.getTimestamp("start_date");
        if (startDate != null) {
            ad.setStartDate(startDate.toLocalDateTime());
        }
        
        Timestamp endDate = rs.getTimestamp("end_date");
        if (endDate != null) {
            ad.setEndDate(endDate.toLocalDateTime());
        }
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            ad.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            ad.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        // Additional display fields
        ad.setAdvertiserName(rs.getString("advertiser_name"));
        ad.setAdvertiserLogoUrl(rs.getString("advertiser_logo_url"));
        
        return ad;
    }

    public List<Ad> getAllAds(int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAllAds'");
    }

    public List<Ad> getActiveAds(int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getActiveAds'");
    }

    public boolean recordImpression(Long adId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'recordImpression'");
    }

    public boolean recordClick(Long adId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'recordClick'");
    }

    public boolean updateAdBudget(Long adId, Double spent) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateAdBudget'");
    }

    public boolean updateAdStatus(Long adId, String string) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateAdStatus'");
    }

    public List<Ad> getAdsByBudgetRange(Double minBudget, Double maxBudget, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAdsByBudgetRange'");
    }

    public List<Ad> getTopPerformingAds(int limit) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTopPerformingAds'");
    }
} 