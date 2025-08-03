package com.mycompany.scrollio.controllers;

import com.mycompany.scrollio.system.User.User;
import com.mycompany.scrollio.system.User.UserService;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;

@Path("user")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;
    private final Jsonb jsonb;
    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(UserController.class.getName());

    
    public UserController() {
        this.userService = new UserService();
        this.jsonb = JsonbBuilder.create();
    }

    // Register new user
    @POST
    @Path("register")
    public Response registerUser(User user) {
        System.out.println("");
        try {
            if (user.getUsername() == null || user.getEmail() == null || user.getPasswordHash() == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Missing required fields"))
                        .build();
            }

            Long userId = userService.registerUser(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user_id", userId);
            response.put("message", "User registered successfully");

            return Response.status(Response.Status.CREATED)
                    .entity(jsonb.toJson(response))
                    .build();

        } catch (IllegalArgumentException e) {
            logger.warn("Registration failed: {}", e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(createErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error during user registration", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Login user
    @POST
    @Path("login")
    public Response loginUser(String requestBody) {
        try {
            Map<String, Object> request = jsonb.fromJson(requestBody, Map.class);
            String username = (String) request.get("username");
            String passwordHash = (String) request.get("password_hash");

            if (username == null || passwordHash == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Missing username or password"))
                        .build();
            }

            Optional<User> user = userService.authenticateUser(username, passwordHash);
            
            if (user.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("user", user.get());
                response.put("message", "Login successful");

                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(createErrorResponse("Invalid credentials"))
                        .build();
            }

        } catch (Exception e) {
            logger.error("Error during user login", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get user by ID
    @GET
    @Path("{id}")
    public Response getUserById(@PathParam("id") Long id) {
        try {
            Optional<User> user = userService.getUserById(id);
            
            if (user.isPresent()) {
                return Response.ok(jsonb.toJson(user.get())).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("User not found"))
                        .build();
            }

        } catch (Exception e) {
            logger.error("Error getting user by ID: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get user by username
    @GET
    @Path("username/{username}")
    public Response getUserByUsername(@PathParam("username") String username) {
        try {
            Optional<User> user = userService.getUserByUsername(username);
            
            if (user.isPresent()) {
                return Response.ok(jsonb.toJson(user.get())).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("User not found"))
                        .build();
            }

        } catch (Exception e) {
            logger.error("Error getting user by username: {}", username, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Update user profile
    @PUT
    @Path("/{id}/profile")
    public Response updateUserProfile(@PathParam("id") Long id, String requestBody) {
        try {
            Map<String, Object> request = jsonb.fromJson(requestBody, Map.class);
            String displayName = (String) request.get("display_name");
            String bio = (String) request.get("bio");
            String profilePictureUrl = (String) request.get("profile_picture_url");

            boolean updated = userService.updateUserProfile(id, displayName, bio, profilePictureUrl);
            
            if (updated) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Profile updated successfully");
                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("User not found"))
                        .build();
            }

        } catch (Exception e) {
            logger.error("Error updating user profile: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Search users
    @GET
    @Path("search")
    public Response searchUsers(@QueryParam("q") String searchTerm,
                              @QueryParam("limit") @DefaultValue("20") int limit,
                              @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Search term is required"))
                        .build();
            }

            List<User> users = userService.searchUsers(searchTerm, limit, offset);
            return Response.ok(jsonb.toJson(users)).build();

        } catch (Exception e) {
            logger.error("Error searching users: {}", searchTerm, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get all users (with pagination)
    @GET
    public Response getAllUsers(@QueryParam("limit") @DefaultValue("20") int limit,
                              @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<User> users = userService.getAllUsers(limit, offset);
            return Response.ok(jsonb.toJson(users)).build();

        } catch (Exception e) {
            logger.error("Error getting all users", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Delete user
    @DELETE
    @Path("{id}")
    public Response deleteUser(@PathParam("id") Long id) {
        try {
            boolean deleted = userService.deleteUser(id);
            
            if (deleted) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "User deleted successfully");
                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("User not found"))
                        .build();
            }

        } catch (Exception e) {
            logger.error("Error deleting user: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Verify user
    @PUT
    @Path("{id}/verify")
    public Response verifyUser(@PathParam("id") Long id) {
        try {
            boolean verified = userService.verifyUser(id);
            
            if (verified) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "User verified successfully");
                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("User not found"))
                        .build();
            }

        } catch (Exception e) {
            logger.error("Error verifying user: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Toggle user privacy
    @PUT
    @Path("{id}/privacy")
    public Response toggleUserPrivacy(@PathParam("id") Long id) {
        try {
            boolean toggled = userService.toggleUserPrivacy(id);
            
            if (toggled) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "User privacy toggled successfully");
                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("User not found"))
                        .build();
            }

        } catch (Exception e) {
            logger.error("Error toggling user privacy: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    private String createErrorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", message);
        return jsonb.toJson(error);
    }
} 