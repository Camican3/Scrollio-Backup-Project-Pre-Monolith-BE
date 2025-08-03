package com.mycompany.scrollio.controllers;

import com.mycompany.scrollio.system.Comment.CommentDAO;
import com.mycompany.scrollio.system.Comment.Comment;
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
import java.util.Optional;

@Path("/api/comments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CommentController {
    private static final Logger logger = LoggerFactory.getLogger(CommentController.class);
    private final CommentDAO commentDAO;
    private final Jsonb jsonb;

    public CommentController() {
        this.commentDAO = new CommentDAO();
        this.jsonb = JsonbBuilder.create();
    }

    // Create new comment
    @POST
    public Response createComment(String requestBody) {
        try {
            Map<String, Object> request = jsonb.fromJson(requestBody, Map.class);
            Long userId = Long.valueOf(request.get("user_id").toString());
            Long videoId = Long.valueOf(request.get("video_id").toString());
            String content = (String) request.get("content");
            Long parentCommentId = request.get("parent_comment_id") != null ? 
                Long.valueOf(request.get("parent_comment_id").toString()) : null;

            if (userId == null || videoId == null || content == null || content.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Missing required fields"))
                        .build();
            }

            Long commentId = commentDAO.createComment(userId, videoId, content, parentCommentId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("comment_id", commentId);
            response.put("message", "Comment created successfully");

            return Response.status(Response.Status.CREATED)
                    .entity(jsonb.toJson(response))
                    .build();

        } catch (SQLException e) {
            logger.error("Error creating comment", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get comment by ID
    @GET
    @Path("/{id}")
    public Response getCommentById(@PathParam("id") Long id) {
        try {
            Optional<Comment> comment = commentDAO.getCommentById(id);
            
            if (comment.isPresent()) {
                return Response.ok(jsonb.toJson(comment.get())).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("Comment not found"))
                        .build();
            }

        } catch (SQLException e) {
            logger.error("Error getting comment by ID: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get comments for video
    @GET
    @Path("/video/{videoId}")
    public Response getCommentsForVideo(@PathParam("videoId") Long videoId,
                                     @QueryParam("limit") @DefaultValue("20") int limit,
                                     @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<Comment> comments = commentDAO.getCommentsForVideo(videoId, limit, offset);
            return Response.ok(jsonb.toJson(comments)).build();

        } catch (SQLException e) {
            logger.error("Error getting comments for video: {}", videoId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get comments by user
    @GET
    @Path("/user/{userId}")
    public Response getCommentsByUser(@PathParam("userId") Long userId,
                                   @QueryParam("limit") @DefaultValue("20") int limit,
                                   @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<Comment> comments = commentDAO.getCommentsByUser(userId, limit, offset);
            return Response.ok(jsonb.toJson(comments)).build();

        } catch (SQLException e) {
            logger.error("Error getting comments by user: {}", userId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Update comment
    @PUT
    @Path("/{id}")
    public Response updateComment(@PathParam("id") Long id, String requestBody) {
        try {
            Map<String, Object> request = jsonb.fromJson(requestBody, Map.class);
            String content = (String) request.get("content");

            if (content == null || content.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Content is required"))
                        .build();
            }

            boolean updated = commentDAO.updateComment(id, content);
            
            if (updated) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Comment updated successfully");
                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("Comment not found"))
                        .build();
            }

        } catch (SQLException e) {
            logger.error("Error updating comment: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Delete comment
    @DELETE
    @Path("/{id}")
    public Response deleteComment(@PathParam("id") Long id) {
        try {
            boolean deleted = commentDAO.deleteComment(id);
            
            if (deleted) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Comment deleted successfully");
                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("Comment not found"))
                        .build();
            }

        } catch (SQLException e) {
            logger.error("Error deleting comment: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get comment count for video
    @GET
    @Path("/count/{videoId}")
    public Response getCommentCount(@PathParam("videoId") Long videoId) {
        try {
            int count = commentDAO.getCommentCountForVideo(videoId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("comment_count", count);
            return Response.ok(jsonb.toJson(response)).build();

        } catch (SQLException e) {
            logger.error("Error getting comment count for video: {}", videoId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get replies for comment
    @GET
    @Path("/{id}/replies")
    public Response getRepliesForComment(@PathParam("id") Long commentId,
                                      @QueryParam("limit") @DefaultValue("20") int limit,
                                      @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<Comment> replies = commentDAO.getRepliesForComment(commentId, limit, offset);
            return Response.ok(jsonb.toJson(replies)).build();

        } catch (SQLException e) {
            logger.error("Error getting replies for comment: {}", commentId, e);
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