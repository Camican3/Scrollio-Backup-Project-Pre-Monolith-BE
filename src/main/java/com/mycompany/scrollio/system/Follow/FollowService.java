package com.mycompany.scrollio.system.Follow;

import com.mycompany.scrollio.system.Follow.FollowDAO;
import com.mycompany.scrollio.system.User.UserDAO;
import com.mycompany.scrollio.system.Follow.Follow;
import com.mycompany.scrollio.system.User.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

public class FollowService {
    private static final Logger logger = LoggerFactory.getLogger(FollowService.class);
    private final FollowDAO followDAO;
    private final UserDAO userDAO;

    public FollowService() {
        this.followDAO = new FollowDAO();
        this.userDAO = new UserDAO();
    }

    // Follow a user
    public boolean followUser(Long followerId, Long followedId) throws SQLException {
        // Validate inputs
        if (followerId == null) {
            throw new IllegalArgumentException("Follower ID cannot be null");
        }
        if (followedId == null) {
            throw new IllegalArgumentException("Followed ID cannot be null");
        }

        // Don't allow self-following
        if (followerId.equals(followedId)) {
            throw new IllegalArgumentException("Cannot follow yourself");
        }

        // Check if users exist
        Optional<User> followerOpt = Optional.ofNullable(userDAO.getUserById(followerId));
        if (followerOpt.isEmpty()) {
            throw new IllegalArgumentException("Follower not found with ID: " + followerId);
        }

        Optional<User> followedOpt = Optional.ofNullable(userDAO.getUserById(followedId));
        if (followedOpt.isEmpty()) {
            throw new IllegalArgumentException("Followed user not found with ID: " + followedId);
        }

        // Check if already following
        if (followDAO.isFollowing(followerId, followedId)) {
            logger.info("User {} is already following user {}", followerId, followedId);
            return true; // Already following
        }

        // Create follow relationship
        Follow follow = new Follow();
        follow.setFollowerId(followerId);
        follow.setFollowedId(followedId);

        boolean followed = followDAO.createFollow(follow);
        if (followed) {
            // Update user statistics
            userDAO.incrementFollowingCount(followerId);
            userDAO.incrementFollowerCount(followedId);
            logger.info("User {} started following user {}", followerId, followedId);
        }
        return followed;
    }

    // Unfollow a user
    public boolean unfollowUser(Long followerId, Long followedId) throws SQLException {
        // Validate inputs
        if (followerId == null) {
            throw new IllegalArgumentException("Follower ID cannot be null");
        }
        if (followedId == null) {
            throw new IllegalArgumentException("Followed ID cannot be null");
        }

        // Check if following relationship exists
        if (!followDAO.isFollowing(followerId, followedId)) {
            logger.info("User {} is not following user {}", followerId, followedId);
            return true; // Already not following
        }

        // Remove follow relationship
        boolean unfollowed = followDAO.deleteFollow(followerId, followedId);
        if (unfollowed) {
            // Update user statistics
            userDAO.decrementFollowingCount(followerId);
            userDAO.decrementFollowerCount(followedId);
            logger.info("User {} unfollowed user {}", followerId, followedId);
        }
        return unfollowed;
    }

    // Toggle follow (follow if not following, unfollow if following)
    public boolean toggleFollow(Long followerId, Long followedId) throws SQLException {
        if (followDAO.isFollowing(followerId, followedId)) {
            return unfollowUser(followerId, followedId);
        } else {
            return followUser(followerId, followedId);
        }
    }

    // Check if user is following another user
    public boolean isFollowing(Long followerId, Long followedId) throws SQLException {
        if (followerId == null || followedId == null) {
            return false;
        }
        return followDAO.isFollowing(followerId, followedId);
    }

    // Get follow by ID
    public Optional<Follow> getFollowById(Long id) throws SQLException {
        if (id == null) {
            return Optional.empty();
        }
        return followDAO.getFollowById(id);
    }

    // Get followers for a user
    public List<Follow> getFollowersForUser(Long userId, int limit, int offset) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return followDAO.getFollowersForUser(userId, limit, offset);
    }

    // Get users that a user is following
    public List<Follow> getFollowingForUser(Long userId, int limit, int offset) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return followDAO.getFollowingForUser(userId, limit, offset);
    }

    // Get follower count for a user
    public int getFollowerCount(Long userId) throws SQLException {
        if (userId == null) {
            return 0;
        }
        return followDAO.getFollowerCount(userId);
    }

    // Get following count for a user
    public int getFollowingCount(Long userId) throws SQLException {
        if (userId == null) {
            return 0;
        }
        return followDAO.getFollowingCount(userId);
    }

    // Get mutual followers
    public List<User> getMutualFollowers(Long userId1, Long userId2) throws SQLException {
        if (userId1 == null || userId2 == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }

        List<Map<String, Object>> mutualFollowerMaps = followDAO.getMutualFollowers(userId1, userId2);
        List<User> mutualFollowers = new java.util.ArrayList<>();

        for (Map<String, Object> map : mutualFollowerMaps) {
            Object idObj = map.get("id");
            if (idObj instanceof Long) {
                Long followerId = (Long) idObj;
                Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(followerId));
                userOpt.ifPresent(mutualFollowers::add);
            } else if (idObj instanceof Integer) {
                // In case the DB returns Integer for IDs
                Long followerId = ((Integer) idObj).longValue();
                Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(followerId));
                userOpt.ifPresent(mutualFollowers::add);
            }
        }
        return mutualFollowers;
    }

    // Get suggested users to follow
    public List<User> getSuggestedUsersToFollow(Long userId, int limit) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 10;

        List<Long> suggestedUserIds = followDAO.getSuggestedUsersToFollow(userId, limit);
        List<User> suggestedUsers = new java.util.ArrayList<>();

        for (Long suggestedUserId : suggestedUserIds) {
            Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(suggestedUserId));
            userOpt.ifPresent(suggestedUsers::add);
        }

        return suggestedUsers;
    }

    // Get recent follows
    public List<Follow> getRecentFollows(int limit, int offset) throws SQLException {
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return followDAO.getRecentFollows(limit, offset);
    }

    // Get popular users (most followed)
    public List<User> getPopularUsers(int limit, int offset) throws SQLException {
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        List<Long> popularUserIds = followDAO.getPopularUsers(limit, offset);
        List<User> popularUsers = new java.util.ArrayList<>();

        for (Long userId : popularUserIds) {
            Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(userId));
            userOpt.ifPresent(popularUsers::add);
        }

        return popularUsers;
    }

    // Get followers with user details
    public List<User> getFollowersWithDetails(Long userId, int limit, int offset) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        List<Long> followerIds = followDAO.getFollowerIds(userId, limit, offset);
        List<User> followers = new java.util.ArrayList<>();

        for (Long followerId : followerIds) {
            Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(followerId));
            userOpt.ifPresent(followers::add);
        }

        return followers;
    }

    // Get following with user details
    public List<User> getFollowingWithDetails(Long userId, int limit, int offset) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        List<Long> followingIds = followDAO.getFollowingIds(userId, limit, offset);
        List<User> following = new java.util.ArrayList<>();

        for (Long followingId : followingIds) {
            Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(followingId));
            userOpt.ifPresent(following::add);
        }

        return following;
    }

    // Get follow statistics
    public Map<String, Object> getFollowStatistics(Long userId) throws SQLException {
        if (userId == null) {
            return new HashMap<>();
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("follower_count", getFollowerCount(userId));
        stats.put("following_count", getFollowingCount(userId));
        stats.put("recent_followers", getFollowersForUser(userId, 10, 0).size());
        stats.put("recent_following", getFollowingForUser(userId, 10, 0).size());

        return stats;
    }

    // Delete all follows for a user (when user is deleted)
    public boolean deleteAllFollowsForUser(Long userId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        boolean deleted = followDAO.deleteAllFollowsForUser(userId);
        if (deleted) {
            logger.info("Deleted all follows for user: {}", userId);
        }
        return deleted;
    }

    // Delete all follows by user (when user is deleted)
    public boolean deleteAllFollowsByUser(Long userId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        boolean deleted = followDAO.deleteAllFollowsByUser(userId);
        if (deleted) {
            logger.info("Deleted all follows by user: {}", userId);
        }
        return deleted;
    }

    // Get follow activity feed
    public List<Follow> getFollowActivityFeed(Long userId, int limit, int offset) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return followDAO.getFollowActivityFeed(userId, limit, offset);
    }

    // Check if users are mutual followers
    public boolean areMutualFollowers(Long userId1, Long userId2) throws SQLException {
        if (userId1 == null || userId2 == null) {
            return false;
        }

        return followDAO.isFollowing(userId1, userId2) && followDAO.isFollowing(userId2, userId1);
    }

    // Get follow relationship details
    public Map<String, Object> getFollowRelationship(Long userId1, Long userId2) throws SQLException {
        if (userId1 == null || userId2 == null) {
            return new HashMap<>();
        }

        Map<String, Object> relationship = new HashMap<>();
        relationship.put("user1_follows_user2", isFollowing(userId1, userId2));
        relationship.put("user2_follows_user1", isFollowing(userId2, userId1));
        relationship.put("mutual_followers", areMutualFollowers(userId1, userId2));

        return relationship;
    }

    // Get users who follow both users
    public List<User> getUsersWhoFollowBoth(Long userId1, Long userId2, int limit) throws SQLException {
        if (userId1 == null || userId2 == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }

        if (limit <= 0) limit = 10;

        List<Long> followerIds = followDAO.getUsersWhoFollowBoth(userId1, userId2, limit);
        List<User> followers = new java.util.ArrayList<>();

        for (Long followerId : followerIds) {
            Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(followerId));
            userOpt.ifPresent(followers::add);
        }

        return followers;
    }
} 