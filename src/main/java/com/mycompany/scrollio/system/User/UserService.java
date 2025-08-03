package com.mycompany.scrollio.system.User;

import com.mycompany.scrollio.system.User.UserDAO;
import com.mycompany.scrollio.system.User.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    // Register new user
    public Long registerUser(User user) {
        try {
            // Check if username already exists
            Optional<User> existingUser = userDAO.getUserByUsername(user.getUsername());
            if (existingUser.isPresent()) {
                throw new IllegalArgumentException("Username already exists");
            }

            // Check if email already exists
            Optional<User> existingEmail = userDAO.getUserByEmail(user.getEmail());
            if (existingEmail.isPresent()) {
                throw new IllegalArgumentException("Email already exists");
            }

            Long userId = userDAO.createUser(user);
            logger.info("User registered successfully: {}", user.getUsername());
            return userId;

        } catch (SQLException e) {
            logger.error("Error registering user: {}", user.getUsername(), e);
            throw new RuntimeException("Failed to register user", e);
        }
    }

    // Authenticate user
    public Optional<User> authenticateUser(String username, String passwordHash) {
        try {
            Optional<User> user = userDAO.getUserByUsername(username);
            if (user.isPresent() && user.get().getPasswordHash().equals(passwordHash)) {
                logger.info("User authenticated successfully: {}", username);
                return user;
            }
            return Optional.empty();
        } catch (SQLException e) {
            logger.error("Error authenticating user: {}", username, e);
            throw new RuntimeException("Failed to authenticate user", e);
        }
    }

    // Get user by ID
    public Optional<User> getUserById(Long id) {
        try {
            return Optional.ofNullable(userDAO.getUserById(id));
        } catch (SQLException e) {
            logger.error("Error getting user by ID: {}", id, e);
            throw new RuntimeException("Failed to get user", e);
        }
    }

    // Get user by username
    public Optional<User> getUserByUsername(String username) {
        try {
            return userDAO.getUserByUsername(username);
        } catch (SQLException e) {
            logger.error("Error getting user by username: {}", username, e);
            throw new RuntimeException("Failed to get user", e);
        }
    }

    // Update user profile
    public boolean updateUserProfile(Long userId, String displayName, String bio, String profilePictureUrl) {
        try {
            Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(userId));
            if (userOpt.isEmpty()) {
                throw new IllegalArgumentException("User not found");
            }

            User user = userOpt.get();
            user.setDisplayName(displayName);
            user.setBio(bio);
            user.setProfilePictureUrl(profilePictureUrl);

            boolean updated = userDAO.updateUser(user);
            if (updated) {
                logger.info("User profile updated successfully: {}", userId);
            }
            return updated;

        } catch (SQLException e) {
            logger.error("Error updating user profile: {}", userId, e);
            throw new RuntimeException("Failed to update user profile", e);
        }
    }

    // Update user statistics
    public boolean updateUserStats(Long userId, int followerCount, int followingCount, int videoCount, int totalLikes) {
        try {
            boolean updated = userDAO.updateUserStats(userId, followerCount, followingCount, videoCount, totalLikes);
            if (updated) {
                logger.info("User stats updated successfully: {}", userId);
            }
            return updated;
        } catch (SQLException e) {
            logger.error("Error updating user stats: {}", userId, e);
            throw new RuntimeException("Failed to update user stats", e);
        }
    }

    // Search users
    public List<User> searchUsers(String searchTerm, int limit, int offset) {
        try {
            return userDAO.searchUsers(searchTerm, limit, offset);
        } catch (SQLException e) {
            logger.error("Error searching users: {}", searchTerm, e);
            throw new RuntimeException("Failed to search users", e);
        }
    }

    // Get all users (with pagination)
    public List<User> getAllUsers(int limit, int offset) {
        try {
            return userDAO.getAllUsers(limit, offset);
        } catch (SQLException e) {
            logger.error("Error getting all users", e);
            throw new RuntimeException("Failed to get users", e);
        }
    }

    // Delete user
    public boolean deleteUser(Long userId) {
        try {
            boolean deleted = userDAO.deleteUser(userId);
            if (deleted) {
                logger.info("User deleted successfully: {}", userId);
            }
            return deleted;
        } catch (SQLException e) {
            logger.error("Error deleting user: {}", userId, e);
            throw new RuntimeException("Failed to delete user", e);
        }
    }

    // Verify user account
    public boolean verifyUser(Long userId) {
        try {
            Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(userId));
            if (userOpt.isEmpty()) {
                throw new IllegalArgumentException("User not found");
            }

            User user = userOpt.get();
            user.setIsVerified(true);

            boolean updated = userDAO.updateUser(user);
            if (updated) {
                logger.info("User verified successfully: {}", userId);
            }
            return updated;

        } catch (SQLException e) {
            logger.error("Error verifying user: {}", userId, e);
            throw new RuntimeException("Failed to verify user", e);
        }
    }

    // Toggle user privacy
    public boolean toggleUserPrivacy(Long userId) {
        try {
            Optional<User> userOpt = Optional.ofNullable(userDAO.getUserById(userId));
            if (userOpt.isEmpty()) {
                throw new IllegalArgumentException("User not found");
            }

            User user = userOpt.get();
            user.setIsPrivate(!user.getIsPrivate());

            boolean updated = userDAO.updateUser(user);
            if (updated) {
                logger.info("User privacy toggled successfully: {} (private: {})", userId, user.getIsPrivate());
            }
            return updated;

        } catch (SQLException e) {
            logger.error("Error toggling user privacy: {}", userId, e);
            throw new RuntimeException("Failed to toggle user privacy", e);
        }
    }
} 