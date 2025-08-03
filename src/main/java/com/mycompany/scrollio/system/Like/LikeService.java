package com.mycompany.scrollio.system.Like;

import com.mycompany.scrollio.system.Like.LikeDAO;
import com.mycompany.scrollio.system.Video.VideoDAO;
import com.mycompany.scrollio.system.User.UserDAO;
import com.mycompany.scrollio.system.Video.Video;
import com.mycompany.scrollio.system.User.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

public class LikeService {
    private static final Logger logger = LoggerFactory.getLogger(LikeService.class);
    private final LikeDAO likeDAO;
    private final VideoDAO videoDAO;
    private final UserDAO userDAO;

    public LikeService() {
        this.likeDAO = new LikeDAO();
        this.videoDAO = new VideoDAO();
        this.userDAO = new UserDAO();
    }

    // Like a video
    public boolean likeVideo(Long userId, Long videoId) throws SQLException {
        // Validate inputs
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }

        // Check if user exists
        Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(userId));
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }

        // Check if video exists
        Optional<Video> videoOpt = videoDAO.getVideoById(videoId);
        if (videoOpt.isEmpty()) {
            throw new IllegalArgumentException("Video not found with ID: " + videoId);
        }

        // Check if user already liked the video
        if (likeDAO.isLikedByUser(userId, videoId)) {
            logger.info("User {} already liked video {}", userId, videoId);
            return true; // Already liked
        }

        // Create like
        Long likeId = likeDAO.createLike(userId, videoId);
        if (likeId != null) {
            logger.info("User {} liked video {}", userId, videoId);
        }
        return likeId != null;
    }

    // Unlike a video
    public boolean unlikeVideo(Long userId, Long videoId) throws SQLException {
        // Validate inputs
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }

        // Check if user has liked the video
        if (!likeDAO.isLikedByUser(userId, videoId)) {
            logger.info("User {} has not liked video {}", userId, videoId);
            return true; // Already unliked
        }

        // Remove like
        boolean unliked = likeDAO.deleteLike(userId, videoId);
        if (unliked) {
            logger.info("User {} unliked video {}", userId, videoId);
        }
        return unliked;
    }

    // Toggle like (like if not liked, unlike if liked)
    public boolean toggleLike(Long userId, Long videoId) throws SQLException {
        if (likeDAO.isLikedByUser(userId, videoId)) {
            return unlikeVideo(userId, videoId);
        } else {
            return likeVideo(userId, videoId);
        }
    }

    // Check if user liked a video
    public boolean hasUserLikedVideo(Long userId, Long videoId) throws SQLException {
        if (userId == null || videoId == null) {
            return false;
        }
        return likeDAO.isLikedByUser(userId, videoId);
    }

    // Get likes for a video
    public List<Map<String, Object>> getLikesForVideo(Long videoId, int limit, int offset) throws SQLException {
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return likeDAO.getLikesForVideo(videoId, limit, offset);
    }

    // Get likes by user
    public List<Map<String, Object>> getLikesByUser(Long userId, int limit, int offset) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return likeDAO.getLikesByUser(userId, limit, offset);
    }

    // Get like count for a video
    public int getLikeCountForVideo(Long videoId) throws SQLException {
        if (videoId == null) {
            return 0;
        }
        return likeDAO.getLikeCountForVideo(videoId);
    }

    // Get like count by user
    public int getLikeCountByUser(Long userId) throws SQLException {
        if (userId == null) {
            return 0;
        }
        return likeDAO.getLikeCountByUser(userId);
    }

    // Get users who liked a video
    public List<User> getUsersWhoLikedVideo(Long videoId, int limit, int offset) throws SQLException {
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        List<Map<String, Object>> likes = likeDAO.getLikesForVideo(videoId, limit, offset);
        List<User> users = new java.util.ArrayList<>();

        for (Map<String, Object> like : likes) {
            Long userId = (Long) like.get("user_id");
            Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(userId));
            userOpt.ifPresent(users::add);
        }

        return users;
    }

    // Get videos liked by user
    public List<Video> getVideosLikedByUser(Long userId, int limit, int offset) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        List<Map<String, Object>> likes = likeDAO.getLikesByUser(userId, limit, offset);
        List<Video> videos = new java.util.ArrayList<>();

        for (Map<String, Object> like : likes) {
            Long videoId = (Long) like.get("video_id");
            Optional<Video> videoOpt = videoDAO.getVideoById(videoId);
            videoOpt.ifPresent(videos::add);
        }

        return videos;
    }

    // Get like statistics
    public Map<String, Object> getLikeStatistics(Long videoId) throws SQLException {
        if (videoId == null) {
            return new HashMap<>();
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("total_likes", getLikeCountForVideo(videoId));
        stats.put("recent_likes", getLikesForVideo(videoId, 10, 0).size());

        return stats;
    }

    // Get user like statistics
    public Map<String, Object> getUserLikeStatistics(Long userId) throws SQLException {
        if (userId == null) {
            return new HashMap<>();
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("total_likes_given", getLikeCountByUser(userId));
        stats.put("recent_likes", getLikesByUser(userId, 10, 0).size());

        return stats;
    }

    // Get trending videos by likes
    public List<Video> getTrendingVideosByLikes(int limit, int offset) throws SQLException {
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        // Use VideoDAO's trending videos method which orders by like count
        return videoDAO.getTrendingVideos(limit, offset);
    }

    // Bulk like operations (for testing or admin purposes)
    public boolean bulkLikeVideos(Long userId, List<Long> videoIds) throws SQLException {
        if (userId == null || videoIds == null) {
            throw new IllegalArgumentException("User ID and video IDs cannot be null");
        }

        boolean allSuccessful = true;
        for (Long videoId : videoIds) {
            try {
                if (!likeVideo(userId, videoId)) {
                    allSuccessful = false;
                }
            } catch (Exception e) {
                logger.error("Failed to like video {} by user {}", videoId, userId, e);
                allSuccessful = false;
            }
        }

        return allSuccessful;
    }
} 