package com.mycompany.scrollio.system.Comment;

import com.mycompany.scrollio.DBConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CommentDAO {
    private static final Logger logger = LoggerFactory.getLogger(CommentDAO.class);

    // Create new comment
    public Long createComment(Long userId, Long videoId, String content, Long parentCommentId) throws  SQLException {
        String sql = "INSERT INTO comments (user_id, video_id, content, parent_comment_id) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, userId);
            stmt.setLong(2, videoId);
            stmt.setString(3, content);
            if (parentCommentId != null) {
                stmt.setLong(4, parentCommentId);
            } else {
                stmt.setNull(4, Types.BIGINT);
            }
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating comment failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long commentId = generatedKeys.getLong(1);
                    logger.info("Created comment with ID: {} for user: {} and video: {}", commentId, userId, videoId);
                    return commentId;
                } else {
                    throw new SQLException("Creating comment failed, no ID obtained.");
                }
            }
        }
    }

    // Get comment by ID
    public Optional<Comment> getCommentById(Long id) throws  SQLException {
        String sql = "SELECT * FROM comments WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToComment(rs));
                }
            }
        }
        return Optional.empty();
    }

    // Get comments for video
    public List<Comment> getCommentsForVideo(Long videoId, int limit, int offset) throws  SQLException {
        String sql = "SELECT c.*, u.username, u.display_name, u.profile_picture_url " +
                    "FROM comments c " +
                    "JOIN users u ON c.user_id = u.id " +
                    "WHERE c.video_id = ? AND c.parent_comment_id IS NULL " +
                    "ORDER BY c.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Comment> comments = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Comment comment = mapResultSetToComment(rs);
                    comment.setUser(mapResultSetToUser(rs));
                    comments.add(comment);
                }
            }
        }
        return comments;
    }

    // Get comments by user
    public List<Comment> getCommentsByUser(Long userId, int limit, int offset) throws  SQLException {
        String sql = "SELECT c.*, v.title, v.thumbnail_url " +
                    "FROM comments c " +
                    "JOIN videos v ON c.video_id = v.id " +
                    "WHERE c.user_id = ? " +
                    "ORDER BY c.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Comment> comments = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Comment comment = mapResultSetToComment(rs);
                    comments.add(comment);
                }
            }
        }
        return comments;
    }

    // Update comment
    public boolean updateComment(Long id, String content) throws  SQLException {
        String sql = "UPDATE comments SET content = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, content);
            stmt.setLong(2, id);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Updated comment with ID: {}, affected rows: {}", id, affectedRows);
            return affectedRows > 0;
        }
    }

    // Delete comment
    public boolean deleteComment(Long id) throws  SQLException {
        String sql = "DELETE FROM comments WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted comment with ID: {}, affected rows: {}", id, affectedRows);
            return affectedRows > 0;
        }
    }

    // Get comment count for video
    public int getCommentCountForVideo(Long videoId) throws  SQLException {
        String sql = "SELECT COUNT(*) FROM comments WHERE video_id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    // Get replies for comment
    public List<Comment> getRepliesForComment(Long commentId, int limit, int offset) throws  SQLException {
        String sql = "SELECT c.*, u.username, u.display_name, u.profile_picture_url " +
                    "FROM comments c " +
                    "JOIN users u ON c.user_id = u.id " +
                    "WHERE c.parent_comment_id = ? " +
                    "ORDER BY c.created_at ASC " +
                    "LIMIT ? OFFSET ?";
        
        List<Comment> replies = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, commentId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Comment reply = mapResultSetToComment(rs);
                    reply.setUser(mapResultSetToUser(rs));
                    replies.add(reply);
                }
            }
        }
        return replies;
    }

    // Helper method to map ResultSet to Comment object
    private Comment mapResultSetToComment(ResultSet rs) throws SQLException {
        Comment comment = new Comment();
        comment.setId(rs.getLong("id"));
        comment.setUserId(rs.getLong("user_id"));
        comment.setVideoId(rs.getLong("video_id"));
        comment.setContent(rs.getString("content"));
        comment.setLikeCount(rs.getInt("like_count"));
        
        Long parentCommentId = rs.getLong("parent_comment_id");
        if (!rs.wasNull()) {
            comment.setParentCommentId(parentCommentId);
        }
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            comment.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            comment.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return comment;
    }

    // Helper method to map ResultSet to User object (for joined queries)
    private com.mycompany.scrollio.system.User.User mapResultSetToUser(ResultSet rs) throws SQLException {
        com.mycompany.scrollio.system.User.User user = new com.mycompany.scrollio.system.User.User();
        user.setUsername(rs.getString("username"));
        user.setDisplayName(rs.getString("display_name"));
        user.setProfilePictureUrl(rs.getString("profile_picture_url"));
        return user;
    }

    public boolean hasUserLikedComment(Long userId, Long commentId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'hasUserLikedComment'");
    }

    public boolean likeComment(Long userId, Long commentId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'likeComment'");
    }

    public void incrementCommentLikeCount(Long commentId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'incrementCommentLikeCount'");
    }

    public boolean unlikeComment(Long userId, Long commentId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'unlikeComment'");
    }

    public void decrementCommentLikeCount(Long commentId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'decrementCommentLikeCount'");
    }

    public List<Comment> getRecentComments(int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getRecentComments'");
    }

    public List<Comment> getPopularComments(int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPopularComments'");
    }

    public List<Long> getUserIdsWhoCommentedOnVideo(Long videoId, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getUserIdsWhoCommentedOnVideo'");
    }

    public List<Comment> getCommentActivityFeed(Long userId, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getCommentActivityFeed'");
    }

    public List<Comment> searchComments(String trim, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'searchComments'");
    }
} 