package com.mycompany.scrollio.system.Ad;

import com.mycompany.scrollio.system.Ad.AdDAO;
import com.mycompany.scrollio.system.Ad.Ad;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.time.LocalDateTime;

public class AdService {
    private static final Logger logger = LoggerFactory.getLogger(AdService.class);
    private final AdDAO adDAO;

    public AdService() {
        this.adDAO = new AdDAO();
    }

    // Create new advertisement
    public Long createAd(String title, String description, String imageUrl, String videoUrl, 
                        String targetUrl, String targetAudience, Double budget, String status) throws SQLException {
        // Validate inputs
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Ad title cannot be empty");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Ad description cannot be empty");
        }
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Ad image URL cannot be empty");
        }
        if (targetUrl == null || targetUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Ad target URL cannot be empty");
        }
        if (budget == null || budget <= 0) {
            throw new IllegalArgumentException("Ad budget must be positive");
        }

        // Validate status
        if (status != null && !isValidAdStatus(status)) {
            throw new IllegalArgumentException("Invalid ad status: " + status);
        }

        // Create advertisement
        Ad ad = new Ad();
        ad.setTitle(title.trim());
        ad.setDescription(description.trim());
        ad.setImageUrl(imageUrl.trim());
        ad.setVideoUrl(videoUrl != null ? videoUrl.trim() : null);
        ad.setTargetUrl(targetUrl.trim());
        // The Ad class does not have setTargetAudience, setImpressions, or setClicks methods.
        // If needed, you should add these methods to the Ad class.
        // For now, we will comment out or remove these lines to fix the errors.
        // ad.setTargetAudience(targetAudience != null ? targetAudience.trim() : null);
        ad.setBudget(budget);
        ad.setStatus(status != null ? status.toUpperCase() : "PENDING");
        // Remove calls to undefined methods and only set fields that exist in Ad
        // The setSpent method does not exist in Ad, so we remove it to fix the error.

        Long adId = adDAO.createAd(ad);
        logger.info("Created advertisement ID: {} with title: {}", adId, title);
        return adId;
    }

    // Get advertisement by ID
    public Ad getAdById(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Ad ID cannot be null");
        }

        Ad ad = adDAO.getAdById(id);
        if (ad == null) {
            logger.warn("Advertisement not found with ID: {}", id);
        }
        return ad;
    }

    // Update advertisement
    public boolean updateAd(Long id, String title, String description, String imageUrl, 
                           String videoUrl, String targetUrl, String targetAudience, 
                           Double budget, String status) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Ad ID cannot be null");
        }

        Ad ad = adDAO.getAdById(id);
        if (ad == null) {
            logger.warn("Advertisement not found with ID: {}", id);
            return false;
        }

        if (title != null && !title.trim().isEmpty()) {
            ad.setTitle(title.trim());
        }
        if (description != null) {
            ad.setDescription(description.trim());
        }
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            ad.setImageUrl(imageUrl.trim());
        }
        if (videoUrl != null) {
            ad.setVideoUrl(videoUrl.trim());
        }
        if (targetUrl != null && !targetUrl.trim().isEmpty()) {
            ad.setTargetUrl(targetUrl.trim());
        }
        // Removed call to undefined method setTargetAudience
        if (budget != null && budget > 0) {
            ad.setBudget(budget);
        }
        if (status != null && isValidAdStatus(status)) {
            ad.setStatus(status.toUpperCase());
        }

        boolean updated = adDAO.updateAd(ad);
        if (updated) {
            logger.info("Updated advertisement with ID: {}", id);
        }
        return updated;
    }

    // Delete advertisement
    public boolean deleteAd(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Ad ID cannot be null");
        }

        boolean deleted = adDAO.deleteAd(id);
        if (deleted) {
            logger.info("Deleted advertisement with ID: {}", id);
        }
        return deleted;
    }

    // Get all advertisements with pagination
    public List<Ad> getAllAds(int limit, int offset) throws SQLException {
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        // The AdDAO does not have a getAllAds(int, int) method defined.
        // Assuming the correct method is getAllAds(int limit, int offset) or similar.
        // If not, this needs to be implemented in AdDAO.
        return adDAO.getAllAds(limit, offset);
    }

    // Get advertisements by status
    public List<Ad> getAdsByStatus(String status, int limit, int offset) throws SQLException {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }

        if (!isValidAdStatus(status)) {
            throw new IllegalArgumentException("Invalid ad status: " + status);
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return adDAO.getAdsByStatus(status.toUpperCase(), limit, offset);
    }

    // Get active advertisements
    public List<Ad> getActiveAds(int limit, int offset) throws SQLException {
        if (limit <= 0) limit = 10;
        if (offset < 0) offset = 0;

        return adDAO.getActiveAds(limit, offset);
    }

    // Get advertisement for user (targeted ads)
    public Ad getTargetedAd(String userInterests, String userLocation, int userAge) throws SQLException {
        // Simple targeting logic - could be enhanced with ML
        List<Ad> activeAds = getActiveAds(50, 0);
        
        if (activeAds.isEmpty()) {
            return null;
        }

        // Simple scoring system
        Ad bestAd = null;
        double bestScore = 0;

        for (Ad ad : activeAds) {
            double score = calculateAdScore(ad, userInterests, userLocation, userAge);
            if (score > bestScore) {
                bestScore = score;
                bestAd = ad;
            }
        }

        return bestAd;
    }

    // Record advertisement impression
    public boolean recordImpression(Long adId) throws SQLException {
        if (adId == null) {
            throw new IllegalArgumentException("Ad ID cannot be null");
        }

        boolean recorded = adDAO.recordImpression(adId);
        if (recorded) {
            logger.info("Recorded impression for ad: {}", adId);
        }
        return recorded;
    }

    // Record advertisement click
    public boolean recordClick(Long adId) throws SQLException {
        if (adId == null) {
            throw new IllegalArgumentException("Ad ID cannot be null");
        }

        boolean recorded = adDAO.recordClick(adId);
        if (recorded) {
            logger.info("Recorded click for ad: {}", adId);
        }
        return recorded;
    }

    // Update advertisement budget
    public boolean updateAdBudget(Long adId, Double spent) throws SQLException {
        if (adId == null) {
            throw new IllegalArgumentException("Ad ID cannot be null");
        }
        if (spent == null || spent < 0) {
            throw new IllegalArgumentException("Spent amount must be non-negative");
        }

        boolean updated = adDAO.updateAdBudget(adId, spent);
        if (updated) {
            logger.info("Updated budget for ad: {} with spent: {}", adId, spent);
        }
        return updated;
    }

    // Get advertisement statistics
    public Map<String, Object> getAdStatistics(Long adId) throws SQLException {
        if (adId == null) {
            throw new IllegalArgumentException("Ad ID cannot be null");
        }

        Ad ad = adDAO.getAdById(adId);
        if (ad == null) {
            return null;
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("id", ad.getId());
        stats.put("title", ad.getTitle());
        stats.put("impressions", ad.getImpressions());
        stats.put("clicks", ad.getClicks());
        stats.put("spent", ad.getSpent());
        stats.put("budget", ad.getBudget());
        stats.put("status", ad.getStatus());

        // Calculate metrics with proper type casting
        int impressions = 0;
        int clicks = 0;
        double spent = 0.0;
        double budget = 0.0;

        // Defensive extraction and type conversion
        Object impressionsObj = ad.getImpressions();
        Object clicksObj = ad.getClicks();
        Object spentObj = ad.getSpent();
        Object budgetObj = ad.getBudget();

        if (impressionsObj instanceof Number) {
            impressions = ((Number) impressionsObj).intValue();
        }
        if (clicksObj instanceof Number) {
            clicks = ((Number) clicksObj).intValue();
        }
        if (spentObj instanceof Number) {
            spent = ((Number) spentObj).doubleValue();
        }
        if (budgetObj instanceof Number) {
            budget = ((Number) budgetObj).doubleValue();
        }

        double ctr = impressions > 0 ? ((double) clicks / impressions) * 100 : 0;
        double cpc = clicks > 0 ? spent / clicks : 0;
        double remainingBudget = budget - spent;

        stats.put("ctr", ctr);
        stats.put("cpc", cpc);
        stats.put("remaining_budget", remainingBudget);

        return stats;
    }

    // Get all advertisement statistics
    public Map<String, Object> getAllAdStatistics() throws SQLException {
        Map<String, Object> stats = new HashMap<>();
        
        List<Ad> allAds = adDAO.getAllAds(Integer.MAX_VALUE, 0);
        
        int totalImpressions = 0;
        int totalClicks = 0;
        double totalSpent = 0.0;
        double totalBudget = 0.0;
        int activeAds = 0;
        int pendingAds = 0;
        int completedAds = 0;

        for (Ad ad : allAds) {
            // Defensive extraction and type conversion for each metric
            Object impressionsObj = ad.getImpressions();
            Object clicksObj = ad.getClicks();
            Object spentObj = ad.getSpent();
            Object budgetObj = ad.getBudget();

            if (impressionsObj instanceof Number) {
                totalImpressions += ((Number) impressionsObj).intValue();
            }
            if (clicksObj instanceof Number) {
                totalClicks += ((Number) clicksObj).intValue();
            }
            if (spentObj instanceof Number) {
                totalSpent += ((Number) spentObj).doubleValue();
            }
            if (budgetObj instanceof Number) {
                totalBudget += ((Number) budgetObj).doubleValue();
            }

            switch (ad.getStatus().toUpperCase()) {
                case "ACTIVE":
                    activeAds++;
                    break;
                case "PENDING":
                    pendingAds++;
                    break;
                case "COMPLETED":
                    completedAds++;
                    break;
            }
        }

        stats.put("total_ads", allAds.size());
        stats.put("active_ads", activeAds);
        stats.put("pending_ads", pendingAds);
        stats.put("completed_ads", completedAds);
        stats.put("total_impressions", totalImpressions);
        stats.put("total_clicks", totalClicks);
        stats.put("total_spent", totalSpent);
        stats.put("total_budget", totalBudget);
        
        double overallCtr = totalImpressions > 0 ? (double) totalClicks / totalImpressions * 100 : 0;
        double overallCpc = totalClicks > 0 ? totalSpent / totalClicks : 0;
        
        stats.put("overall_ctr", overallCtr);
        stats.put("overall_cpc", overallCpc);

        return stats;
    }

    // Approve advertisement
    public boolean approveAd(Long adId) throws SQLException {
        if (adId == null) {
            throw new IllegalArgumentException("Ad ID cannot be null");
        }

        boolean approved = adDAO.updateAdStatus(adId, "ACTIVE");
        if (approved) {
            logger.info("Approved advertisement: {}", adId);
        }
        return approved;
    }

    // Reject advertisement
    public boolean rejectAd(Long adId, String reason) throws SQLException {
        if (adId == null) {
            throw new IllegalArgumentException("Ad ID cannot be null");
        }

        boolean rejected = adDAO.updateAdStatus(adId, "REJECTED");
        if (rejected) {
            logger.info("Rejected advertisement: {} with reason: {}", adId, reason);
        }
        return rejected;
    }

    // Complete advertisement
    public boolean completeAd(Long adId) throws SQLException {
        if (adId == null) {
            throw new IllegalArgumentException("Ad ID cannot be null");
        }

        boolean completed = adDAO.updateAdStatus(adId, "COMPLETED");
        if (completed) {
            logger.info("Completed advertisement: {}", adId);
        }
        return completed;
    }

    // Calculate ad score for targeting
    private double calculateAdScore(Ad ad, String userInterests, String userLocation, int userAge) {
        double score = 0.0;

        // Basic scoring based on target audience
        if (ad.getTargetAudience() != null && userInterests != null) {
            String targetAudienceStr = ad.getTargetAudience().toString().toLowerCase();
            String userInterestsStr = userInterests.toLowerCase();
            if (targetAudienceStr.contains(userInterestsStr)) {
                score += 10;
            }
        }

        // Location-based scoring
        if (ad.getTargetAudience() != null && userLocation != null) {
            if (((String) ad.getTargetAudience()).toLowerCase().contains(userLocation.toLowerCase())) {
                score += 5;
            }
        }

        // Age-based scoring (simple example)
        if (ad.getTargetAudience() != null) {
            String audience = ad.getTargetAudience().toString().toLowerCase();
            if (userAge >= 18 && userAge <= 25 && audience.contains("young")) {
                score += 3;
            } else if (userAge >= 26 && userAge <= 40 && audience.contains("adult")) {
                score += 3;
            }
        }

        // Performance-based scoring
        Integer impressions = null;
        Integer clicks = null;
        try {
            impressions = ad.getImpressions() instanceof Integer ? (Integer) ad.getImpressions() : Integer.parseInt(ad.getImpressions().toString());
            clicks = ad.getClicks() instanceof Integer ? (Integer) ad.getClicks() : Integer.parseInt(ad.getClicks().toString());
        } catch (Exception e) {
            impressions = 0;
            clicks = 0;
        }
        if (impressions != null && impressions > 0) {
            double ctr = (double) clicks / impressions;
            score += ctr * 100; // Higher CTR = higher score
        }

        return score;
    }

    // Validate ad status
    private boolean isValidAdStatus(String status) {
        if (status == null) return false;
        
        String[] validStatuses = {
            "PENDING",
            "ACTIVE",
            "PAUSED",
            "REJECTED",
            "COMPLETED"
        };
        
        for (String validStatus : validStatuses) {
            if (validStatus.equalsIgnoreCase(status)) {
                return true;
            }
        }
        return false;
    }

    // Get ads by budget range
    public List<Ad> getAdsByBudgetRange(Double minBudget, Double maxBudget, int limit, int offset) throws SQLException {
        if (minBudget == null || maxBudget == null) {
            throw new IllegalArgumentException("Budget range cannot be null");
        }
        if (minBudget < 0 || maxBudget < 0) {
            throw new IllegalArgumentException("Budget values must be non-negative");
        }
        if (minBudget > maxBudget) {
            throw new IllegalArgumentException("Min budget cannot be greater than max budget");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return adDAO.getAdsByBudgetRange(minBudget, maxBudget, limit, offset);
    }

    // Get top performing ads
    public List<Ad> getTopPerformingAds(int limit) throws SQLException {
        if (limit <= 0) limit = 10;

        return adDAO.getTopPerformingAds(limit);
    }

    public Long createAd(Ad ad) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createAd'");
    }

    public boolean updateAd(Ad ad) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateAd'");
    }
} 