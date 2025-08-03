package com.mycompany.scrollio.controllers;

import com.mycompany.scrollio.system.Like.LikeDAO;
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

@Path("/api/likes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LikeController {
    private static final Logger logger = LoggerFactory.getLogger(LikeController.class);
    private final LikeDAO likeDAO;
    private final Jsonb jsonb;

    public LikeController() {
        this.likeDAO = new LikeDAO();
        this.jsonb = JsonbBuilder.create();
    }

    // Like a video
    @POST
    public Response likeVideo(String requestBody) {
        try {
            Map<String, Object> request = jsonb.fromJson(requestBody, Map.class);
            Long userId = Long.valueOf(request.get("user_id").toString());
            Long videoId = Long.valueOf(request.get("video_id").toString());

            if (userId == null || videoId == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Missing required fields"))
                        .build();
            }

            Long likeId = likeDAO.createLike(userId, videoId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("like_id", likeId);
            response.put("message", "Video liked successfully");

            return Response.status(Response.Status.CREATED)
                    .entity(jsonb.toJson(response))
                    .build();

        } catch (SQLException e) {
            logger.error("Error liking video", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Unlike a video
    @DELETE
    @Path("/{userId}/{videoId}")
    public Response unlikeVideo(@PathParam("userId") Long userId, @PathParam("videoId") Long videoId) {
        try {
            boolean deleted = likeDAO.deleteLike(userId, videoId);
            
            if (deleted) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Video unliked successfully");
                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("Like not found"))
                        .build();
            }

        } catch (SQLException e) {
            logger.error("Error unliking video", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Check if user liked video
    @GET
    @Path("/{userId}/{videoId}")
    public Response checkLike(@PathParam("userId") Long userId, @PathParam("videoId") Long videoId) {
        try {
            boolean isLiked = likeDAO.isLikedByUser(userId, videoId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("is_liked", isLiked);
            return Response.ok(jsonb.toJson(response)).build();

        } catch (SQLException e) {
            logger.error("Error checking like status", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get likes for a video
    @GET
    @Path("/video/{videoId}")
    public Response getLikesForVideo(@PathParam("videoId") Long videoId,
                                   @QueryParam("limit") @DefaultValue("20") int limit,
                                   @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<Map<String, Object>> likes = likeDAO.getLikesForVideo(videoId, limit, offset);
            return Response.ok(jsonb.toJson(likes)).build();

        } catch (SQLException e) {
            logger.error("Error getting likes for video: {}", videoId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get likes by user
    @GET
    @Path("/user/{userId}")
    public Response getLikesByUser(@PathParam("userId") Long userId,
                                 @QueryParam("limit") @DefaultValue("20") int limit,
                                 @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<Map<String, Object>> likes = likeDAO.getLikesByUser(userId, limit, offset);
            return Response.ok(jsonb.toJson(likes)).build();

        } catch (SQLException e) {
            logger.error("Error getting likes by user: {}", userId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get like count for video
    @GET
    @Path("/count/{videoId}")
    public Response getLikeCount(@PathParam("videoId") Long videoId) {
        try {
            int count = likeDAO.getLikeCountForVideo(videoId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("like_count", count);
            return Response.ok(jsonb.toJson(response)).build();

        } catch (SQLException e) {
            logger.error("Error getting like count for video: {}", videoId, e);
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