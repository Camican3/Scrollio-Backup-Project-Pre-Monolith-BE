package com.mycompany.scrollio.system.Follow;

import com.mycompany.scrollio.DBConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mycompany.scrollio.system.Follow.Follow;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FollowDAO {
    private static final Logger logger = LoggerFactory.getLogger(FollowDAO.class);

    // Create new follow relationship
    public Long createFollow(Long followerId, Long followingId) throws  SQLException {
        String sql = "INSERT INTO follows (follower_id, following_id) VALUES (?, ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, followerId);
            stmt.setLong(2, followingId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating follow failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long followId = generatedKeys.getLong(1);
                    logger.info("Created follow with ID: {} for follower: {} following: {}", followId, followerId, followingId);
                    return followId;
                } else {
                    throw new SQLException("Creating follow failed, no ID obtained.");
                }
            }
        }
    }

    // Delete follow relationship
    public boolean deleteFollow(Long followerId, Long followingId) throws  SQLException {
        String sql = "DELETE FROM follows WHERE follower_id = ? AND following_id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, followerId);
            stmt.setLong(2, followingId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted follow for follower: {} following: {}, affected rows: {}", followerId, followingId, affectedRows);
            return affectedRows > 0;
        }
    }

    // Check if user is following another user
    public boolean isFollowing(Long followerId, Long followingId) throws  SQLException {
        String sql = "SELECT COUNT(*) FROM follows WHERE follower_id = ? AND following_id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, followerId);
            stmt.setLong(2, followingId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Get followers for a user
    public List<Map<String, Object>> getFollowers(Long userId, int limit, int offset) throws  SQLException {
        String sql = "SELECT f.*, u.username, u.display_name, u.profile_picture_url " +
                    "FROM follows f " +
                    "JOIN users u ON f.follower_id = u.id " +
                    "WHERE f.following_id = ? " +
                    "ORDER BY f.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Map<String, Object>> followers = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> follower = new HashMap<>();
                    follower.put("id", rs.getLong("id"));
                    follower.put("follower_id", rs.getLong("follower_id"));
                    follower.put("following_id", rs.getLong("following_id"));
                    follower.put("username", rs.getString("username"));
                    follower.put("display_name", rs.getString("display_name"));
                    follower.put("profile_picture_url", rs.getString("profile_picture_url"));
                    
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    if (createdAt != null) {
                        follower.put("created_at", createdAt.toLocalDateTime());
                    }
                    
                    followers.add(follower);
                }
            }
        }
        return followers;
    }

    // Get following for a user
    public List<Map<String, Object>> getFollowing(Long userId, int limit, int offset) throws  SQLException {
        String sql = "SELECT f.*, u.username, u.display_name, u.profile_picture_url " +
                    "FROM follows f " +
                    "JOIN users u ON f.following_id = u.id " +
                    "WHERE f.follower_id = ? " +
                    "ORDER BY f.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Map<String, Object>> following = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> follow = new HashMap<>();
                    follow.put("id", rs.getLong("id"));
                    follow.put("follower_id", rs.getLong("follower_id"));
                    follow.put("following_id", rs.getLong("following_id"));
                    follow.put("username", rs.getString("username"));
                    follow.put("display_name", rs.getString("display_name"));
                    follow.put("profile_picture_url", rs.getString("profile_picture_url"));
                    
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    if (createdAt != null) {
                        follow.put("created_at", createdAt.toLocalDateTime());
                    }
                    
                    following.add(follow);
                }
            }
        }
        return following;
    }

    // Get follower count for user
    public int getFollowerCount(Long userId) throws  SQLException {
        String sql = "SELECT COUNT(*) FROM follows WHERE following_id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    // Get following count for user
    public int getFollowingCount(Long userId) throws  SQLException {
        String sql = "SELECT COUNT(*) FROM follows WHERE follower_id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    // Get mutual followers
    public List<Map<String, Object>> getMutualFollowers(Long userId1, Long userId2) throws  SQLException {
        String sql = "SELECT f1.follower_id, u.username, u.display_name, u.profile_picture_url " +
                    "FROM follows f1 " +
                    "JOIN follows f2 ON f1.follower_id = f2.follower_id " +
                    "JOIN users u ON f1.follower_id = u.id " +
                    "WHERE f1.following_id = ? AND f2.following_id = ?";
        
        List<Map<String, Object>> mutualFollowers = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId1);
            stmt.setLong(2, userId2);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> follower = new HashMap<>();
                    follower.put("follower_id", rs.getLong("follower_id"));
                    follower.put("username", rs.getString("username"));
                    follower.put("display_name", rs.getString("display_name"));
                    follower.put("profile_picture_url", rs.getString("profile_picture_url"));
                    
                    mutualFollowers.add(follower);
                }
            }
        }
        return mutualFollowers;
    }

    public boolean createFollow(Follow follow) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createFollow'");
    }

    public Optional<Follow> getFollowById(Long id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getFollowById'");
    }

    public List<Follow> getFollowersForUser(Long userId, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getFollowersForUser'");
    }

    public List<Follow> getFollowingForUser(Long userId, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getFollowingForUser'");
    }

    public List<Long> getSuggestedUsersToFollow(Long userId, int limit) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getSuggestedUsersToFollow'");
    }

    public List<Follow> getRecentFollows(int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getRecentFollows'");
    }

    public List<Long> getPopularUsers(int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPopularUsers'");
    }

    public List<Long> getFollowerIds(Long userId, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getFollowerIds'");
    }

    public List<Long> getFollowingIds(Long userId, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getFollowingIds'");
    }

    public boolean deleteAllFollowsForUser(Long userId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteAllFollowsForUser'");
    }

    public boolean deleteAllFollowsByUser(Long userId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteAllFollowsByUser'");
    }

    public List<Follow> getFollowActivityFeed(Long userId, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getFollowActivityFeed'");
    }

    public List<Long> getUsersWhoFollowBoth(Long userId1, Long userId2, int limit) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getUsersWhoFollowBoth'");
    }
} 