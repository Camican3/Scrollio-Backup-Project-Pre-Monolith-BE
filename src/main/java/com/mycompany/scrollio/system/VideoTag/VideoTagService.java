package com.mycompany.scrollio.system.VideoTag;

import com.mycompany.scrollio.system.VideoTag.VideoTagDAO;
import com.mycompany.scrollio.system.Video.VideoDAO;
import com.mycompany.scrollio.system.Tag.TagDAO;
import com.mycompany.scrollio.system.VideoTag.VideoTag;
import com.mycompany.scrollio.system.Video.Video;
import com.mycompany.scrollio.system.Tag.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

public class VideoTagService {
    private static final Logger logger = LoggerFactory.getLogger(VideoTagService.class);
    private final VideoTagDAO videoTagDAO;
    private final VideoDAO videoDAO;
    private final TagDAO tagDAO;

    public VideoTagService() {
        this.videoTagDAO = new VideoTagDAO();
        this.videoDAO = new VideoDAO();
        this.tagDAO = new TagDAO();
    }

    // Add tags to video
    public boolean addTagsToVideo(Long videoId, List<Long> tagIds) throws SQLException {
        // Validate inputs
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }
        if (tagIds == null || tagIds.isEmpty()) {
            throw new IllegalArgumentException("Tag IDs cannot be null or empty");
        }

        // Check if video exists
        Optional<Video> videoOpt = videoDAO.getVideoById(videoId);
        if (videoOpt.isEmpty()) {
            throw new IllegalArgumentException("Video not found with ID: " + videoId);
        }

        // Validate all tags exist
        for (Long tagId : tagIds) {
            Optional<Tag> tagOpt = Optional.ofNullable(tagDAO.getTagById(tagId));
            if (tagOpt.isEmpty()) {
                throw new IllegalArgumentException("Tag not found with ID: " + tagId);
            }
        }

        // Add tags to video
        boolean added = videoTagDAO.addTagsToVideo(videoId, tagIds);
        if (added) {
            // Update tag video counts
            for (Long tagId : tagIds) {
                tagDAO.updateTagVideoCount(tagId);
            }
            logger.info("Added {} tags to video: {}", tagIds.size(), videoId);
        }
        return added;
    }

    // Remove tags from video
    public boolean removeTagsFromVideo(Long videoId, List<Long> tagIds) throws SQLException {
        // Validate inputs
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }
        if (tagIds == null || tagIds.isEmpty()) {
            throw new IllegalArgumentException("Tag IDs cannot be null or empty");
        }

        // Remove tags from video
        boolean removed = videoTagDAO.removeTagsFromVideo(videoId, tagIds);
        if (removed) {
            // Update tag video counts
            for (Long tagId : tagIds) {
                tagDAO.updateTagVideoCount(tagId);
            }
            logger.info("Removed {} tags from video: {}", tagIds.size(), videoId);
        }
        return removed;
    }

    // Get tags for a video
    public List<Tag> getTagsForVideo(Long videoId) throws SQLException {
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }

        List<Long> tagIds = videoTagDAO.getTagIdsForVideo(videoId);
        List<Tag> tags = new java.util.ArrayList<>();

        for (Long tagId : tagIds) {
            Optional<Tag> tagOpt = Optional.ofNullable(tagDAO.getTagById(tagId));
            tagOpt.ifPresent(tags::add);
        }

        return tags;
    }

    // Get videos for a tag
    public List<Video> getVideosForTag(Long tagId, int limit, int offset) throws SQLException {
        if (tagId == null) {
            throw new IllegalArgumentException("Tag ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        List<Long> videoIds = videoTagDAO.getVideoIdsForTag(tagId, limit, offset);
        List<Video> videos = new java.util.ArrayList<>();

        for (Long videoId : videoIds) {
            Optional<Video> videoOpt = videoDAO.getVideoById(videoId);
            videoOpt.ifPresent(videos::add);
        }

        return videos;
    }

    // Get video tag by ID
    public Optional<VideoTag> getVideoTagById(Long id) throws SQLException {
        if (id == null) {
            return Optional.empty();
        }
        return videoTagDAO.getVideoTagById(id);
    }

    // Get video tag relationship
    public Optional<VideoTag> getVideoTag(Long videoId, Long tagId) throws SQLException {
        if (videoId == null || tagId == null) {
            return Optional.empty();
        }
        return videoTagDAO.getVideoTag(videoId, tagId);
    }

    // Check if video has tag
    public boolean videoHasTag(Long videoId, Long tagId) throws SQLException {
        if (videoId == null || tagId == null) {
            return false;
        }
        return videoTagDAO.videoHasTag(videoId, tagId);
    }

    // Get tag count for video
    public int getTagCountForVideo(Long videoId) throws SQLException {
        if (videoId == null) {
            return 0;
        }
        return videoTagDAO.getTagCountForVideo(videoId);
    }

    // Get video count for tag
    public int getVideoCountForTag(Long tagId) throws SQLException {
        if (tagId == null) {
            return 0;
        }
        return videoTagDAO.getVideoCountForTag(tagId);
    }

    // Get popular tags
    public List<Tag> getPopularTags(int limit) throws SQLException {
        if (limit <= 0) limit = 10;

        List<Long> tagIds = videoTagDAO.getPopularTagIds(limit);
        List<Tag> tags = new java.util.ArrayList<>();

        for (Long tagId : tagIds) {
            Optional<Tag> tagOpt = Optional.ofNullable(tagDAO.getTagById(tagId));
            tagOpt.ifPresent(tags::add);
        }

        return tags;
    }

    // Get recent tags
    public List<Tag> getRecentTags(int limit) throws SQLException {
        if (limit <= 0) limit = 10;

        List<Long> tagIds = videoTagDAO.getRecentTagIds(limit);
        List<Tag> tags = new java.util.ArrayList<>();

        for (Long tagId : tagIds) {
            Optional<Tag> tagOpt = Optional.ofNullable(tagDAO.getTagById(tagId));
            tagOpt.ifPresent(tags::add);
        }

        return tags;
    }

    // Get tag suggestions
    public List<Tag> getTagSuggestions(String partialName, int limit) throws SQLException {
        if (partialName == null || partialName.trim().isEmpty()) {
            return new java.util.ArrayList<>();
        }

        if (limit <= 0) limit = 10;

        List<VideoTag> videoTags = videoTagDAO.getTagSuggestions(partialName.trim(), limit);
        List<Tag> tags = new java.util.ArrayList<>();

        for (VideoTag videoTag : videoTags) {
            Optional<Tag> tagOpt = Optional.ofNullable(tagDAO.getTagById(videoTag.getTagId()));
            tagOpt.ifPresent(tags::add);
        }

        return tags;
    }

    // Get trending videos by tags
    public List<Video> getTrendingVideosByTags(List<Long> tagIds, int limit, int offset) throws SQLException {
        if (tagIds == null || tagIds.isEmpty()) {
            throw new IllegalArgumentException("Tag IDs cannot be null or empty");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        List<Long> videoIds = videoTagDAO.getTrendingVideoIdsByTags(tagIds, limit, offset);
        List<Video> videos = new java.util.ArrayList<>();

        for (Long videoId : videoIds) {
            Optional<Video> videoOpt = videoDAO.getVideoById(videoId);
            videoOpt.ifPresent(videos::add);
        }

        return videos;
    }

    // Get related videos by tags
    public List<Video> getRelatedVideosByTags(Long videoId, int limit) throws SQLException {
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }

        if (limit <= 0) limit = 10;

        List<Long> videoIds = videoTagDAO.getRelatedVideoIdsByTags(videoId, limit);
        List<Video> videos = new java.util.ArrayList<>();

        for (Long relatedVideoId : videoIds) {
            Optional<Video> videoOpt = videoDAO.getVideoById(relatedVideoId);
            videoOpt.ifPresent(videos::add);
        }

        return videos;
    }

    // Get tag statistics
    public Map<String, Object> getTagStatistics(Long tagId) throws SQLException {
        if (tagId == null) {
            return new HashMap<>();
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("video_count", getVideoCountForTag(tagId));
        stats.put("recent_videos", getVideosForTag(tagId, 10, 0).size());
        
        Optional<Tag> tagOpt = Optional.ofNullable(tagDAO.getTagById(tagId));
        tagOpt.ifPresent(tag -> {
            stats.put("tag_name", tag.getName());
            stats.put("tag_description", tag.getDescription());
            stats.put("is_trending", tag.getIsTrending());
        });

        return stats;
    }

    // Get video tag statistics
    public Map<String, Object> getVideoTagStatistics(Long videoId) throws SQLException {
        if (videoId == null) {
            return new HashMap<>();
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("tag_count", getTagCountForVideo(videoId));
        stats.put("tags", getTagsForVideo(videoId));

        return stats;
    }

    // Delete all video tags for a video (when video is deleted)
    public boolean deleteAllVideoTagsForVideo(Long videoId) throws SQLException {
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }

        boolean deleted = videoTagDAO.deleteAllVideoTagsForVideo(videoId);
        if (deleted) {
            logger.info("Deleted all video tags for video: {}", videoId);
        }
        return deleted;
    }

    // Delete all video tags for a tag (when tag is deleted)
    public boolean deleteAllVideoTagsForTag(Long tagId) throws SQLException {
        if (tagId == null) {
            throw new IllegalArgumentException("Tag ID cannot be null");
        }

        boolean deleted = videoTagDAO.deleteAllVideoTagsForTag(tagId);
        if (deleted) {
            logger.info("Deleted all video tags for tag: {}", tagId);
        }
        return deleted;
    }

    // Get video tag activity feed
    public List<VideoTag> getVideoTagActivityFeed(int limit, int offset) throws SQLException {
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return videoTagDAO.getVideoTagActivityFeed(limit, offset);
    }

    // Search videos by tags
    public List<Video> searchVideosByTags(List<String> tagNames, int limit, int offset) throws SQLException {
        if (tagNames == null || tagNames.isEmpty()) {
            throw new IllegalArgumentException("Tag names cannot be null or empty");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        List<Long> videoIds = videoTagDAO.searchVideoIdsByTags(tagNames, limit, offset);
        List<Video> videos = new java.util.ArrayList<>();

        for (Long videoId : videoIds) {
            Optional<Video> videoOpt = videoDAO.getVideoById(videoId);
            videoOpt.ifPresent(videos::add);
        }

        return videos;
    }

    // Get tag combinations
    public List<Map<String, Object>> getTagCombinations(int limit) throws SQLException {
        if (limit <= 0) limit = 10;

        List<Map<String, Object>> combinations = videoTagDAO.getTagCombinations(limit);
        
        // Add tag details to combinations
        for (Map<String, Object> combination : combinations) {
            Long tagId1 = (Long) combination.get("tag_id_1");
            Long tagId2 = (Long) combination.get("tag_id_2");
            
            Optional<Tag> tag1Opt = Optional.ofNullable(tagDAO.getTagById(tagId1));
            Optional<Tag> tag2Opt = Optional.ofNullable(tagDAO.getTagById(tagId2));
            
            tag1Opt.ifPresent(tag1 -> combination.put("tag_name_1", tag1.getName()));
            tag2Opt.ifPresent(tag2 -> combination.put("tag_name_2", tag2.getName()));
        }

        return combinations;
    }

    // Get video with tag details
    public Map<String, Object> getVideoWithTagDetails(Long videoId) throws SQLException {
        if (videoId == null) {
            return new HashMap<>();
        }

        Optional<Video> videoOpt = videoDAO.getVideoById(videoId);
        if (videoOpt.isEmpty()) {
            return new HashMap<>();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("video", videoOpt.get());
        result.put("tags", getTagsForVideo(videoId));

        return result;
    }

    public List<VideoTag> getAllVideoTags(int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAllVideoTags'");
    }

    public boolean addTagToVideo(VideoTag videoTag) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addTagToVideo'");
    }

    public boolean removeTagFromVideo(Long videoId, Long tagId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'removeTagFromVideo'");
    }

    public List<VideoTag> getVideosForTag(Long tagId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getVideosForTag'");
    }
} 