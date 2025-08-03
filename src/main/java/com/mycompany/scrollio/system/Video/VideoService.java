package com.mycompany.scrollio.system.Video;

import com.mycompany.scrollio.system.Video.VideoDAO;
import com.mycompany.scrollio.system.Video.Video;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class VideoService {
    private static final Logger logger = LoggerFactory.getLogger(VideoService.class);
    private final VideoDAO videoDAO;

    public VideoService() {
        this.videoDAO = new VideoDAO();
    }

    // Create new video
    public Long createVideo(Long userId, String title, String description, String videoUrl, 
                          String thumbnailUrl, String audioUrl, Integer durationSeconds) {
        try {
            Video video = new Video(userId, videoUrl);
            video.setTitle(title);
            video.setDescription(description);
            video.setThumbnailUrl(thumbnailUrl);
            video.setAudioUrl(audioUrl);
            video.setDurationSeconds(durationSeconds);

            Long videoId = videoDAO.createVideo(video);
            logger.info("Video created successfully: {} by user: {}", videoId, userId);
            return videoId;

        } catch (SQLException e) {
            logger.error("Error creating video for user: {}", userId, e);
            throw new RuntimeException("Failed to create video", e);
        }
    }

    // Get video by ID
    public Optional<Video> getVideoById(Long id) {
        try {
            return videoDAO.getVideoById(id);
        } catch (SQLException e) {
            logger.error("Error getting video by ID: {}", id, e);
            throw new RuntimeException("Failed to get video", e);
        }
    }

    // Get videos by user ID
    public List<Video> getVideosByUserId(Long userId, int limit, int offset) {
        try {
            return videoDAO.getVideosByUserId(userId, limit, offset);
        } catch (SQLException e) {
            logger.error("Error getting videos for user: {}", userId, e);
            throw new RuntimeException("Failed to get user videos", e);
        }
    }

    // Get feed videos
    public List<Video> getFeedVideos(int limit, int offset) {
        try {
            return videoDAO.getFeedVideos(limit, offset);
        } catch (SQLException e) {
            logger.error("Error getting feed videos", e);
            throw new RuntimeException("Failed to get feed videos", e);
        }
    }

    // Get trending videos
    public List<Video> getTrendingVideos(int limit, int offset) {
        try {
            return videoDAO.getTrendingVideos(limit, offset);
        } catch (SQLException e) {
            logger.error("Error getting trending videos", e);
            throw new RuntimeException("Failed to get trending videos", e);
        }
    }

    // Update video
    public boolean updateVideo(Long videoId, String title, String description, String thumbnailUrl, 
                             String audioUrl, Integer durationSeconds, Boolean isPublic) {
        try {
            Optional<Video> videoOpt = videoDAO.getVideoById(videoId);
            if (videoOpt.isEmpty()) {
                throw new IllegalArgumentException("Video not found");
            }

            Video video = videoOpt.get();
            video.setTitle(title);
            video.setDescription(description);
            video.setThumbnailUrl(thumbnailUrl);
            video.setAudioUrl(audioUrl);
            video.setDurationSeconds(durationSeconds);
            video.setIsPublic(isPublic);

            boolean updated = videoDAO.updateVideo(video);
            if (updated) {
                logger.info("Video updated successfully: {}", videoId);
            }
            return updated;

        } catch (SQLException e) {
            logger.error("Error updating video: {}", videoId, e);
            throw new RuntimeException("Failed to update video", e);
        }
    }

    // Mark video as processed
    public boolean markVideoAsProcessed(Long videoId) {
        try {
            Optional<Video> videoOpt = videoDAO.getVideoById(videoId);
            if (videoOpt.isEmpty()) {
                throw new IllegalArgumentException("Video not found");
            }

            Video video = videoOpt.get();
            video.setIsProcessed(true);

            boolean updated = videoDAO.updateVideo(video);
            if (updated) {
                logger.info("Video marked as processed: {}", videoId);
            }
            return updated;

        } catch (SQLException e) {
            logger.error("Error marking video as processed: {}", videoId, e);
            throw new RuntimeException("Failed to mark video as processed", e);
        }
    }

    // Increment view count
    public boolean incrementViewCount(Long videoId) {
        try {
            boolean updated = videoDAO.incrementViewCount(videoId);
            if (updated) {
                logger.debug("View count incremented for video: {}", videoId);
            }
            return updated;
        } catch (SQLException e) {
            logger.error("Error incrementing view count for video: {}", videoId, e);
            throw new RuntimeException("Failed to increment view count", e);
        }
    }

    // Update video statistics
    public boolean updateVideoStats(Long videoId, int viewCount, int likeCount, int commentCount, int shareCount) {
        try {
            boolean updated = videoDAO.updateVideoStats(videoId, viewCount, likeCount, commentCount, shareCount);
            if (updated) {
                logger.info("Video stats updated successfully: {}", videoId);
            }
            return updated;
        } catch (SQLException e) {
            logger.error("Error updating video stats: {}", videoId, e);
            throw new RuntimeException("Failed to update video stats", e);
        }
    }

    // Delete video
    public boolean deleteVideo(Long videoId) {
        try {
            boolean deleted = videoDAO.deleteVideo(videoId);
            if (deleted) {
                logger.info("Video deleted successfully: {}", videoId);
            }
            return deleted;
        } catch (SQLException e) {
            logger.error("Error deleting video: {}", videoId, e);
            throw new RuntimeException("Failed to delete video", e);
        }
    }

    // Search videos
    public List<Video> searchVideos(String searchTerm, int limit, int offset) {
        try {
            return videoDAO.searchVideos(searchTerm, limit, offset);
        } catch (SQLException e) {
            logger.error("Error searching videos: {}", searchTerm, e);
            throw new RuntimeException("Failed to search videos", e);
        }
    }

    // Get videos with pagination
    public List<Video> getVideosPaginated(int limit, int offset) {
        try {
            return videoDAO.getFeedVideos(limit, offset);
        } catch (SQLException e) {
            logger.error("Error getting paginated videos", e);
            throw new RuntimeException("Failed to get paginated videos", e);
        }
    }

    // Toggle video privacy
    public boolean toggleVideoPrivacy(Long videoId) {
        try {
            Optional<Video> videoOpt = videoDAO.getVideoById(videoId);
            if (videoOpt.isEmpty()) {
                throw new IllegalArgumentException("Video not found");
            }

            Video video = videoOpt.get();
            video.setIsPublic(!video.getIsPublic());

            boolean updated = videoDAO.updateVideo(video);
            if (updated) {
                logger.info("Video privacy toggled successfully: {} (public: {})", videoId, video.getIsPublic());
            }
            return updated;

        } catch (SQLException e) {
            logger.error("Error toggling video privacy: {}", videoId, e);
            throw new RuntimeException("Failed to toggle video privacy", e);
        }
    }
} 