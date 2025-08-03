package com.mycompany.scrollio.system.Tag;

import com.mycompany.scrollio.system.Tag.TagDAO;
import com.mycompany.scrollio.system.VideoTag.VideoTagDAO;
import com.mycompany.scrollio.system.Tag.Tag;
import com.mycompany.scrollio.system.VideoTag.VideoTag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class TagService {
    private static final Logger logger = LoggerFactory.getLogger(TagService.class);
    private final TagDAO tagDAO;
    private final VideoTagDAO videoTagDAO;

    public TagService() {
        this.tagDAO = new TagDAO();
        this.videoTagDAO = new VideoTagDAO();
    }

    // Create new tag
    public Long createTag(String name, String description) throws SQLException {
        // Validate tag name
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tag name cannot be empty");
        }
        
        // Normalize tag name (remove spaces, convert to lowercase)
        String normalizedName = normalizeTagName(name);
        
        // Check if tag already exists
        Tag existingTag = tagDAO.getTagByName(normalizedName);
        if (existingTag != null) {
            logger.info("Tag already exists: {}", normalizedName);
            return existingTag.getId();
        }
        
        // Create new tag
        Tag tag = new Tag();
        tag.setName(normalizedName);
        tag.setDescription(description);
        tag.setVideoCount(0);
        tag.setIsTrending(false);
        
        Long tagId = tagDAO.createTag(tag);
        logger.info("Created new tag: {} with ID: {}", normalizedName, tagId);
        return tagId;
    }

    // Get tag by ID
    public Tag getTagById(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Tag ID cannot be null");
        }
        
        Tag tag = tagDAO.getTagById(id);
        if (tag == null) {
            logger.warn("Tag not found with ID: {}", id);
        }
        return tag;
    }

    // Get tag by name
    public Tag getTagByName(String name) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tag name cannot be empty");
        }
        
        String normalizedName = normalizeTagName(name);
        return tagDAO.getTagByName(normalizedName);
    }

    // Update tag
    public boolean updateTag(Long id, String name, String description) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Tag ID cannot be null");
        }
        
        Tag tag = tagDAO.getTagById(id);
        if (tag == null) {
            logger.warn("Tag not found with ID: {}", id);
            return false;
        }
        
        if (name != null && !name.trim().isEmpty()) {
            tag.setName(normalizeTagName(name));
        }
        
        if (description != null) {
            tag.setDescription(description);
        }
        
        boolean updated = tagDAO.updateTag(tag);
        if (updated) {
            logger.info("Updated tag with ID: {}", id);
        }
        return updated;
    }

    // Delete tag
    public boolean deleteTag(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Tag ID cannot be null");
        }
        
        // Remove all video-tag relationships first
        List<VideoTag> videoTags = videoTagDAO.getTagsForVideo(id);
        for (VideoTag videoTag : videoTags) {
            videoTagDAO.deleteVideoTag(videoTag.getVideoId(), videoTag.getTagId());
        }
        
        boolean deleted = tagDAO.deleteTag(id);
        if (deleted) {
            logger.info("Deleted tag with ID: {}", id);
        }
        return deleted;
    }

    // Get all tags with pagination
    public List<Tag> getAllTags(int limit, int offset) throws SQLException {
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;
        
        return tagDAO.getAllTags(limit, offset);
    }

    // Search tags
    public List<Tag> searchTags(String query, int limit, int offset) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Search query cannot be empty");
        }
        
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;
        
        return tagDAO.searchTags(query.trim(), limit, offset);
    }

    // Get trending tags
    public List<Tag> getTrendingTags(int limit) throws SQLException {
        if (limit <= 0) limit = 10;
        
        return tagDAO.getTrendingTags(limit);
    }

    // Get tags for a video
    public List<Tag> getTagsForVideo(Long videoId) throws SQLException {
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }
        
        return tagDAO.getTagsForVideo(videoId);
    }

    // Add tags to video
    public boolean addTagsToVideo(Long videoId, List<String> tagNames) throws SQLException {
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }
        
        if (tagNames == null || tagNames.isEmpty()) {
            return true; // No tags to add
        }
        
        List<Long> tagIds = new java.util.ArrayList<>();
        
        for (String tagName : tagNames) {
            if (tagName != null && !tagName.trim().isEmpty()) {
                String normalizedName = normalizeTagName(tagName);
                
                // Get or create tag
                Tag tag = tagDAO.getTagByName(normalizedName);
                if (tag == null) {
                    Long tagId = createTag(normalizedName, null);
                    tagIds.add(tagId);
                } else {
                    tagIds.add(tag.getId());
                }
            }
        }
        
        // Add tags to video
        boolean added = videoTagDAO.addTagsToVideo(videoId, tagIds);
        
        // Update tag video counts
        for (Long tagId : tagIds) {
            tagDAO.updateTagVideoCount(tagId);
        }
        
        if (added) {
            logger.info("Added {} tags to video: {}", tagIds.size(), videoId);
        }
        return added;
    }

    // Remove tags from video
    public boolean removeTagsFromVideo(Long videoId, List<String> tagNames) throws SQLException {
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }
        
        if (tagNames == null || tagNames.isEmpty()) {
            return true; // No tags to remove
        }
        
        boolean removed = false;
        
        for (String tagName : tagNames) {
            if (tagName != null && !tagName.trim().isEmpty()) {
                String normalizedName = normalizeTagName(tagName);
                Tag tag = tagDAO.getTagByName(normalizedName);
                
                if (tag != null) {
                    boolean tagRemoved = videoTagDAO.deleteVideoTag(videoId, tag.getId());
                    if (tagRemoved) {
                        tagDAO.updateTagVideoCount(tag.getId());
                        removed = true;
                    }
                }
            }
        }
        
        if (removed) {
            logger.info("Removed tags from video: {}", videoId);
        }
        return removed;
    }

    // Get videos for tag
    public List<Long> getVideoIdsForTag(Long tagId, int limit, int offset) throws SQLException {
        if (tagId == null) {
            throw new IllegalArgumentException("Tag ID cannot be null");
        }
        
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;
        
        return tagDAO.getVideoIdsForTag(tagId, limit, offset);
    }

    // Set tag as trending
    public boolean setTagTrending(Long tagId, boolean isTrending) throws SQLException {
        if (tagId == null) {
            throw new IllegalArgumentException("Tag ID cannot be null");
        }
        
        boolean updated = tagDAO.setTagTrending(tagId, isTrending);
        if (updated) {
            logger.info("Set tag ID: {} trending status to: {}", tagId, isTrending);
        }
        return updated;
    }

    // Get tag statistics
    public Map<String, Object> getTagStatistics(Long tagId) throws SQLException {
        if (tagId == null) {
            throw new IllegalArgumentException("Tag ID cannot be null");
        }
        
        Tag tag = tagDAO.getTagById(tagId);
        if (tag == null) {
            return null;
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("id", tag.getId());
        stats.put("name", tag.getName());
        stats.put("description", tag.getDescription());
        stats.put("video_count", tag.getVideoCount());
        stats.put("is_trending", tag.getIsTrending());
        stats.put("created_at", tag.getCreatedAt());
        stats.put("updated_at", tag.getUpdatedAt());
        
        return stats;
    }

    // Get popular tags
    public List<VideoTag> getPopularTags(int limit) throws SQLException {
        if (limit <= 0) limit = 10;
        
        return videoTagDAO.getPopularTags(limit);
    }

    // Get recent tags
    public List<VideoTag> getRecentTags(int limit) throws SQLException {
        if (limit <= 0) limit = 10;
        
        return videoTagDAO.getRecentTags(limit);
    }

    // Get tag suggestions
    public List<VideoTag> getTagSuggestions(String partialName, int limit) throws SQLException {
        if (partialName == null || partialName.trim().isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        if (limit <= 0) limit = 10;
        
        return videoTagDAO.getTagSuggestions(partialName.trim(), limit);
    }

    // Normalize tag name
    private String normalizeTagName(String name) {
        if (name == null) return "";
        
        return name.trim()
                  .toLowerCase()
                  .replaceAll("\\s+", "")
                  .replaceAll("[^a-zA-Z0-9_]", "");
    }

    // Update trending tags (business logic for determining trending)
    public void updateTrendingTags() throws SQLException {
        // Get tags with high video count
        List<Tag> popularTags = tagDAO.getAllTags(50, 0);
        
        for (Tag tag : popularTags) {
            boolean shouldBeTrending = tag.getVideoCount() >= 10; // Business rule
            if (tag.getIsTrending() != shouldBeTrending) {
                tagDAO.setTagTrending(tag.getId(), shouldBeTrending);
            }
        }
        
        logger.info("Updated trending tags");
    }

    public Long createTag(Tag tag) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createTag'");
    }

    public boolean updateTag(Tag tag) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateTag'");
    }

    public int getTagCount() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTagCount'");
    }
} 