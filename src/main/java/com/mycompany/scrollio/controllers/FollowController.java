package com.mycompany.scrollio.controllers;

import com.mycompany.scrollio.system.Follow.FollowDAO;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/api/follows")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FollowController {
    private static final Logger logger = LoggerFactory.getLogger(FollowController.class);
    private final FollowDAO followDAO;
    private final Jsonb jsonb;

    public FollowController() {
        this.followDAO = new FollowDAO();
        this.jsonb = JsonbBuilder.create();
    }

    // Follow a user
    @POST
    public Response followUser(String requestBody) {
        try {
            Map<String, Object> request = jsonb.fromJson(requestBody, Map.class);
            Long followerId = Long.valueOf(request.get("follower_id").toString());
            Long followingId = Long.valueOf(request.get("following_id").toString());

            if (followerId == null || followingId == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Missing required fields"))
                        .build();
            }

            if (followerId.equals(followingId)) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Cannot follow yourself"))
                        .build();
            }

            Long followId = followDAO.createFollow(followerId, followingId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("follow_id", followId);
            response.put("message", "User followed successfully");

            return Response.status(Response.Status.CREATED)
                    .entity(jsonb.toJson(response))
                    .build();

        } catch (SQLException e) {
            logger.error("Error following user", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Unfollow a user
    @DELETE
    @Path("/{followerId}/{followingId}")
    public Response unfollowUser(@PathParam("followerId") Long followerId, @PathParam("followingId") Long followingId) {
        try {
            boolean deleted = followDAO.deleteFollow(followerId, followingId);
            
            if (deleted) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "User unfollowed successfully");
                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("Follow relationship not found"))
                        .build();
            }

        } catch (SQLException e) {
            logger.error("Error unfollowing user", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Check if user is following another user
    @GET
    @Path("/{followerId}/{followingId}")
    public Response checkFollow(@PathParam("followerId") Long followerId, @PathParam("followingId") Long followingId) {
        try {
            boolean isFollowing = followDAO.isFollowing(followerId, followingId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("is_following", isFollowing);
            return Response.ok(jsonb.toJson(response)).build();

        } catch (SQLException e) {
            logger.error("Error checking follow status", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get followers for a user
    @GET
    @Path("/followers/{userId}")
    public Response getFollowers(@PathParam("userId") Long userId,
                              @QueryParam("limit") @DefaultValue("20") int limit,
                              @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<Map<String, Object>> followers = followDAO.getFollowers(userId, limit, offset);
            return Response.ok(jsonb.toJson(followers)).build();

        } catch (SQLException e) {
            logger.error("Error getting followers for user: {}", userId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get following for a user
    @GET
    @Path("/following/{userId}")
    public Response getFollowing(@PathParam("userId") Long userId,
                              @QueryParam("limit") @DefaultValue("20") int limit,
                              @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<Map<String, Object>> following = followDAO.getFollowing(userId, limit, offset);
            return Response.ok(jsonb.toJson(following)).build();

        } catch (SQLException e) {
            logger.error("Error getting following for user: {}", userId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get follower count
    @GET
    @Path("/count/followers/{userId}")
    public Response getFollowerCount(@PathParam("userId") Long userId) {
        try {
            int count = followDAO.getFollowerCount(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("follower_count", count);
            return Response.ok(jsonb.toJson(response)).build();

        } catch (SQLException e) {
            logger.error("Error getting follower count for user: {}", userId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get following count
    @GET
    @Path("/count/following/{userId}")
    public Response getFollowingCount(@PathParam("userId") Long userId) {
        try {
            int count = followDAO.getFollowingCount(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("following_count", count);
            return Response.ok(jsonb.toJson(response)).build();

        } catch (SQLException e) {
            logger.error("Error getting following count for user: {}", userId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get mutual followers
    @GET
    @Path("/mutual/{userId1}/{userId2}")
    public Response getMutualFollowers(@PathParam("userId1") Long userId1, @PathParam("userId2") Long userId2) {
        try {
            List<Map<String, Object>> mutualFollowers = followDAO.getMutualFollowers(userId1, userId2);
            return Response.ok(jsonb.toJson(mutualFollowers)).build();

        } catch (SQLException e) {
            logger.error("Error getting mutual followers", e);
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