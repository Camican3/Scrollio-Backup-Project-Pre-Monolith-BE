package com.mycompany.scrollio.system.Comment;

import com.mycompany.scrollio.system.Comment.CommentDAO;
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

public class CommentService {
    private static final Logger logger = LoggerFactory.getLogger(CommentService.class);
    private final CommentDAO commentDAO;
    private final VideoDAO videoDAO;
    private final UserDAO userDAO;

    public CommentService() {
        this.commentDAO = new CommentDAO();
        this.videoDAO = new VideoDAO();
        this.userDAO = new UserDAO();
    }

    // Create new comment
    public Long createComment(Long userId, Long videoId, String commentText, Long parentCommentId) throws SQLException {
        // Validate inputs
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }
        if (commentText == null || commentText.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment text cannot be empty");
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

        // Check if parent comment exists (if provided)
        if (parentCommentId != null) {
            Optional<Comment> parentCommentOpt = commentDAO.getCommentById(parentCommentId);
            if (parentCommentOpt.isEmpty()) {
                throw new IllegalArgumentException("Parent comment not found with ID: " + parentCommentId);
            }
        }

        // Validate comment length
        if (commentText.length() > 500) {
            throw new IllegalArgumentException("Comment text cannot exceed 500 characters");
        }

        // Create comment using DAO method
        Long commentId = commentDAO.createComment(userId, videoId, commentText.trim(), parentCommentId);
        if (commentId != null) {
            // Update video comment count
            videoDAO.incrementCommentCount(videoId);
            logger.info("Created comment ID: {} for video: {} by user: {}", commentId, videoId, userId);
        }
        return commentId;
    }

    // Get comment by ID
    public Optional<Comment> getCommentById(Long id) throws SQLException {
        if (id == null) {
            return Optional.empty();
        }
        return commentDAO.getCommentById(id);
    }

    // Update comment
    public boolean updateComment(Long commentId, Long userId, String newCommentText) throws SQLException {
        if (commentId == null) {
            throw new IllegalArgumentException("Comment ID cannot be null");
        }
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (newCommentText == null || newCommentText.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment text cannot be empty");
        }

        // Validate comment length
        if (newCommentText.length() > 500) {
            throw new IllegalArgumentException("Comment text cannot exceed 500 characters");
        }

        // Get comment and verify ownership
        Optional<Comment> commentOpt = commentDAO.getCommentById(commentId);
        if (commentOpt.isEmpty()) {
            throw new IllegalArgumentException("Comment not found with ID: " + commentId);
        }

        Comment comment = commentOpt.get();
        if (!comment.getUserId().equals(userId)) {
            throw new IllegalArgumentException("User can only edit their own comments");
        }

        // Update comment using DAO method
        boolean updated = commentDAO.updateComment(commentId, newCommentText.trim());
        if (updated) {
            logger.info("Updated comment ID: {} by user: {}", commentId, userId);
        }
        return updated;
    }

    // Delete comment
    public boolean deleteComment(Long commentId, Long userId) throws SQLException {
        if (commentId == null) {
            throw new IllegalArgumentException("Comment ID cannot be null");
        }
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        // Get comment and verify ownership
        Optional<Comment> commentOpt = commentDAO.getCommentById(commentId);
        if (commentOpt.isEmpty()) {
            throw new IllegalArgumentException("Comment not found with ID: " + commentId);
        }

        Comment comment = commentOpt.get();
        if (!comment.getUserId().equals(userId)) {
            throw new IllegalArgumentException("User can only delete their own comments");
        }

        // Delete comment
        boolean deleted = commentDAO.deleteComment(commentId);
        if (deleted) {
            // Update video comment count
            videoDAO.decrementCommentCount(comment.getVideoId());
            logger.info("Deleted comment ID: {} by user: {}", commentId, userId);
        }
        return deleted;
    }

    // Get comments for a video
    public List<Comment> getCommentsForVideo(Long videoId, int limit, int offset) throws SQLException {
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return commentDAO.getCommentsForVideo(videoId, limit, offset);
    }

    // Get comments by user
    public List<Comment> getCommentsByUser(Long userId, int limit, int offset) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return commentDAO.getCommentsByUser(userId, limit, offset);
    }

    // Get replies to a comment
    public List<Comment> getRepliesToComment(Long parentCommentId, int limit, int offset) throws SQLException {
        if (parentCommentId == null) {
            throw new IllegalArgumentException("Parent comment ID cannot be null");
        }

        if (limit <= 0) limit = 10;
        if (offset < 0) offset = 0;

        return commentDAO.getRepliesForComment(parentCommentId, limit, offset);
    }

    // Get comment count for a video
    public int getCommentCountForVideo(Long videoId) throws SQLException {
        if (videoId == null) {
            return 0;
        }
        return commentDAO.getCommentCountForVideo(videoId);
    }

    // Get comment count by user
    public int getCommentCountByUser(Long userId) throws SQLException {
        if (userId == null) {
            return 0;
        }
        // This method doesn't exist in CommentDAO, so we'll return 0 for now
        // TODO: Implement this method in CommentDAO if needed
        return 0;
    }

    // Like a comment
    public boolean likeComment(Long userId, Long commentId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (commentId == null) {
            throw new IllegalArgumentException("Comment ID cannot be null");
        }

        // Check if user already liked the comment
        if (commentDAO.hasUserLikedComment(userId, commentId)) {
            logger.info("User {} already liked comment {}", userId, commentId);
            return true; // Already liked
        }

        // Like the comment
        boolean liked = commentDAO.likeComment(userId, commentId);
        if (liked) {
            // Update comment like count
            commentDAO.incrementCommentLikeCount(commentId);
            logger.info("User {} liked comment {}", userId, commentId);
        }
        return liked;
    }

    // Unlike a comment
    public boolean unlikeComment(Long userId, Long commentId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (commentId == null) {
            throw new IllegalArgumentException("Comment ID cannot be null");
        }

        // Check if user has liked the comment
        if (!commentDAO.hasUserLikedComment(userId, commentId)) {
            logger.info("User {} has not liked comment {}", userId, commentId);
            return true; // Already unliked
        }

        // Unlike the comment
        boolean unliked = commentDAO.unlikeComment(userId, commentId);
        if (unliked) {
            // Update comment like count
            commentDAO.decrementCommentLikeCount(commentId);
            logger.info("User {} unliked comment {}", userId, commentId);
        }
        return unliked;
    }

    // Check if user liked a comment
    public boolean hasUserLikedComment(Long userId, Long commentId) throws SQLException {
        if (userId == null || commentId == null) {
            return false;
        }
        return commentDAO.hasUserLikedComment(userId, commentId);
    }

    // Get recent comments
    public List<Comment> getRecentComments(int limit, int offset) throws SQLException {
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return commentDAO.getRecentComments(limit, offset);
    }

    // Get popular comments
    public List<Comment> getPopularComments(int limit, int offset) throws SQLException {
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return commentDAO.getPopularComments(limit, offset);
    }

    // Get users who commented on a video
    public List<User> getUsersWhoCommentedOnVideo(Long videoId, int limit, int offset) throws SQLException {
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        List<Long> userIds = commentDAO.getUserIdsWhoCommentedOnVideo(videoId, limit, offset);
        List<User> users = new java.util.ArrayList<>();

        for (Long userId : userIds) {
            Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(userId));
            userOpt.ifPresent(users::add);
        }

        return users;
    }

    // Get comment statistics
    public Map<String, Object> getCommentStatistics(Long videoId) throws SQLException {
        if (videoId == null) {
            return new HashMap<>();
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("total_comments", getCommentCountForVideo(videoId));
        stats.put("recent_comments", getCommentsForVideo(videoId, 10, 0).size());

        return stats;
    }

    // Get user comment statistics
    public Map<String, Object> getUserCommentStatistics(Long userId) throws SQLException {
        if (userId == null) {
            return new HashMap<>();
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("total_comments", getCommentCountByUser(userId));
        stats.put("recent_comments", getCommentsByUser(userId, 10, 0).size());

        return stats;
    }

    // Delete all comments for a video (when video is deleted)
    public boolean deleteAllCommentsForVideo(Long videoId) throws SQLException {
        if (videoId == null) {
            throw new IllegalArgumentException("Video ID cannot be null");
        }

        // This method doesn't exist in CommentDAO, so we'll return false for now
        // TODO: Implement this method in CommentDAO if needed
        logger.info("Delete all comments for video: {} - method not implemented in DAO", videoId);
        return false;
    }

    // Delete all comments by user (when user is deleted)
    public boolean deleteAllCommentsByUser(Long userId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        // This method doesn't exist in CommentDAO, so we'll return false for now
        // TODO: Implement this method in CommentDAO if needed
        logger.info("Delete all comments by user: {} - method not implemented in DAO", userId);
        return false;
    }

    // Get comment activity feed
    public List<Comment> getCommentActivityFeed(Long userId, int limit, int offset) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return commentDAO.getCommentActivityFeed(userId, limit, offset);
    }

    // Search comments
    public List<Comment> searchComments(String searchTerm, int limit, int offset) throws SQLException {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            throw new IllegalArgumentException("Search term cannot be empty");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return commentDAO.searchComments(searchTerm.trim(), limit, offset);
    }

    // Get comment with user details
    public Map<String, Object> getCommentWithUserDetails(Long commentId) throws SQLException {
        if (commentId == null) {
            return new HashMap<>();
        }

        Optional<Comment> commentOpt = getCommentById(commentId);
        if (commentOpt.isEmpty()) {
            return new HashMap<>();
        }

        Comment comment = commentOpt.get();
        Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(comment.getUserId()));

        Map<String, Object> result = new HashMap<>();
        result.put("comment", comment);
        userOpt.ifPresent(user -> result.put("user", user));

        return result;
    }
} 