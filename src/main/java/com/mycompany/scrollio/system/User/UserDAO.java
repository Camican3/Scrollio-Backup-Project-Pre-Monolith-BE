package com.mycompany.scrollio.system.User;

import com.mycompany.scrollio.DBConfig;
import com.mycompany.scrollio.system.User.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {
    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);

    // Create new user
    public Long createUser(User user) throws SQLException{
        String sql = "INSERT INTO users (username, email, password_hash, display_name) " +
                    "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPasswordHash());
            stmt.setString(4, user.getDisplayName());

            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating user failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long userId = generatedKeys.getLong(1);
                    logger.info("Created user with ID: {}", userId);
                    return userId;
                } else {
                    throw new SQLException("Creating user failed, no ID obtained.");
                }
            }
        }
    }

    // Get user by ID
    public User getUserById(Long id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    // Get user by username
    public Optional<User> getUserByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        }
        return Optional.empty();
    }

    // Get user by email
    public Optional<User> getUserByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        }
        return Optional.empty();
    }

    // Update user
    public boolean updateUser(User user) throws SQLException {
        String sql = "UPDATE users SET username = ?, email = ?, display_name = ?, bio = ?, " +
                    "profile_picture_url = ?, is_verified = ?, is_private = ?, updated_at = CURRENT_TIMESTAMP " +
                    "WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getDisplayName());
            stmt.setString(4, user.getBio());
            stmt.setString(5, user.getProfilePictureUrl());
            stmt.setBoolean(6, user.getIsVerified());
            stmt.setBoolean(7, user.getIsPrivate());
            stmt.setLong(8, user.getId());
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Updated user with ID: {}, affected rows: {}", user.getId(), affectedRows);
            return affectedRows > 0;
        }
    }

    // Update user statistics
    public boolean updateUserStats(Long userId, int followerCount, int followingCount, int videoCount, int totalLikes) throws SQLException {
        String sql = "UPDATE users SET follower_count = ?, following_count = ?, video_count = ?, total_likes = ?, " +
                    "updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, followerCount);
            stmt.setInt(2, followingCount);
            stmt.setInt(3, videoCount);
            stmt.setInt(4, totalLikes);
            stmt.setLong(5, userId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Increment follower count
    public boolean incrementFollowerCount(Long userId) throws SQLException {
        String sql = "UPDATE users SET follower_count = follower_count + 1, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Decrement follower count
    public boolean decrementFollowerCount(Long userId) throws SQLException {
        String sql = "UPDATE users SET follower_count = GREATEST(follower_count - 1, 0), updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Increment following count
    public boolean incrementFollowingCount(Long userId) throws SQLException {
        String sql = "UPDATE users SET following_count = following_count + 1, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Decrement following count
    public boolean decrementFollowingCount(Long userId) throws SQLException {
        String sql = "UPDATE users SET following_count = GREATEST(following_count - 1, 0), updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Increment video count
    public boolean incrementVideoCount(Long userId) throws SQLException {
        String sql = "UPDATE users SET video_count = video_count + 1, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Decrement video count
    public boolean decrementVideoCount(Long userId) throws SQLException {
        String sql = "UPDATE users SET video_count = GREATEST(video_count - 1, 0), updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            int affectedRows = stmt.executeUpdate();
            conn.close();
            return affectedRows > 0;
        }
    }

    // Delete user
    public boolean deleteUser(Long id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted user with ID: {}, affected rows: {}", id, affectedRows);
            conn.close();
            return affectedRows > 0;
        }
    }

    // Get all users (with pagination)
    public List<User> getAllUsers(int limit, int offset) throws SQLException {
        String sql = "SELECT * FROM users ORDER BY created_at DESC LIMIT ? OFFSET ?";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
            
        }
        return users;
    }

    // Search users
    public List<User> searchUsers(String searchTerm, int limit, int offset) throws SQLException {
        String sql = "SELECT * FROM users WHERE username LIKE ? OR display_name LIKE ? " +
                    "ORDER BY created_at DESC LIMIT ? OFFSET ?";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setInt(3, limit);
            stmt.setInt(4, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
            conn.close();
        }
        return users;
    }

    // Helper method to map ResultSet to User object
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setDisplayName(rs.getString("display_name"));
        user.setBio(rs.getString("bio"));
        user.setProfilePictureUrl(rs.getString("profile_picture_url"));
        user.setFollowerCount(rs.getInt("follower_count"));
        user.setFollowingCount(rs.getInt("following_count"));
        user.setVideoCount(rs.getInt("video_count"));
        user.setTotalLikes(rs.getInt("total_likes"));
        user.setIsVerified(rs.getBoolean("is_verified"));
        user.setIsPrivate(rs.getBoolean("is_private"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            user.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return user;
    }
} 