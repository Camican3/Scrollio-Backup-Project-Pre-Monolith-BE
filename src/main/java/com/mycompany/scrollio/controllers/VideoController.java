package com.mycompany.scrollio.controllers;

import com.mycompany.scrollio.system.Video.Video;
import com.mycompany.scrollio.system.Video.VideoService;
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

@Path("/api/videos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VideoController {
    private static final Logger logger = LoggerFactory.getLogger(VideoController.class);
    private final VideoService videoService;
    private final Jsonb jsonb;

    public VideoController() {
        this.videoService = new VideoService();
        this.jsonb = JsonbBuilder.create();
    }

    // Create new video
    @POST
    public Response createVideo(String requestBody) {
        try {
            Map<String, Object> request = jsonb.fromJson(requestBody, Map.class);
            Long userId = Long.valueOf(request.get("user_id").toString());
            String title = (String) request.get("title");
            String description = (String) request.get("description");
            String videoUrl = (String) request.get("video_url");
            String thumbnailUrl = (String) request.get("thumbnail_url");
            String audioUrl = (String) request.get("audio_url");
            Integer durationSeconds = request.get("duration_seconds") != null ? 
                Integer.valueOf(request.get("duration_seconds").toString()) : null;

            if (userId == null || videoUrl == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Missing required fields"))
                        .build();
            }

            Long videoId = videoService.createVideo(userId, title, description, videoUrl, 
                                                  thumbnailUrl, audioUrl, durationSeconds);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("video_id", videoId);
            response.put("message", "Video created successfully");

            return Response.status(Response.Status.CREATED)
                    .entity(jsonb.toJson(response))
                    .build();

        } catch (Exception e) {
            logger.error("Error creating video", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get video by ID
    @GET
    @Path("/{id}")
    public Response getVideoById(@PathParam("id") Long id) {
        try {
            Optional<Video> video = videoService.getVideoById(id);
            
            if (video.isPresent()) {
                // Increment view count
                videoService.incrementViewCount(id);
                return Response.ok(jsonb.toJson(video.get())).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("Video not found"))
                        .build();
            }

        } catch (Exception e) {
            logger.error("Error getting video by ID: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get videos by user ID
    @GET
    @Path("/user/{userId}")
    public Response getVideosByUserId(@PathParam("userId") Long userId,
                                    @QueryParam("limit") @DefaultValue("20") int limit,
                                    @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<Video> videos = videoService.getVideosByUserId(userId, limit, offset);
            return Response.ok(jsonb.toJson(videos)).build();

        } catch (Exception e) {
            logger.error("Error getting videos for user: {}", userId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get feed videos
    @GET
    @Path("/feed")
    public Response getFeedVideos(@QueryParam("limit") @DefaultValue("20") int limit,
                                @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<Video> videos = videoService.getFeedVideos(limit, offset);
            return Response.ok(jsonb.toJson(videos)).build();

        } catch (Exception e) {
            logger.error("Error getting feed videos", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get trending videos
    @GET
    @Path("/trending")
    public Response getTrendingVideos(@QueryParam("limit") @DefaultValue("20") int limit,
                                    @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<Video> videos = videoService.getTrendingVideos(limit, offset);
            return Response.ok(jsonb.toJson(videos)).build();

        } catch (Exception e) {
            logger.error("Error getting trending videos", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Update video
    @PUT
    @Path("/{id}")
    public Response updateVideo(@PathParam("id") Long id, String requestBody) {
        try {
            Map<String, Object> request = jsonb.fromJson(requestBody, Map.class);
            String title = (String) request.get("title");
            String description = (String) request.get("description");
            String thumbnailUrl = (String) request.get("thumbnail_url");
            String audioUrl = (String) request.get("audio_url");
            Integer durationSeconds = request.get("duration_seconds") != null ? 
                Integer.valueOf(request.get("duration_seconds").toString()) : null;
            Boolean isPublic = request.get("is_public") != null ? 
                Boolean.valueOf(request.get("is_public").toString()) : null;

            boolean updated = videoService.updateVideo(id, title, description, thumbnailUrl, 
                                                    audioUrl, durationSeconds, isPublic);
            
            if (updated) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Video updated successfully");
                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("Video not found"))
                        .build();
            }

        } catch (Exception e) {
            logger.error("Error updating video: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Mark video as processed
    @PUT
    @Path("/{id}/process")
    public Response markVideoAsProcessed(@PathParam("id") Long id) {
        try {
            boolean processed = videoService.markVideoAsProcessed(id);
            
            if (processed) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Video marked as processed");
                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("Video not found"))
                        .build();
            }

        } catch (Exception e) {
            logger.error("Error marking video as processed: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Delete video
    @DELETE
    @Path("/{id}")
    public Response deleteVideo(@PathParam("id") Long id) {
        try {
            boolean deleted = videoService.deleteVideo(id);
            
            if (deleted) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Video deleted successfully");
                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("Video not found"))
                        .build();
            }

        } catch (Exception e) {
            logger.error("Error deleting video: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Search videos
    @GET
    @Path("/search")
    public Response searchVideos(@QueryParam("q") String searchTerm,
                               @QueryParam("limit") @DefaultValue("20") int limit,
                               @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Search term is required"))
                        .build();
            }

            List<Video> videos = videoService.searchVideos(searchTerm, limit, offset);
            return Response.ok(jsonb.toJson(videos)).build();

        } catch (Exception e) {
            logger.error("Error searching videos: {}", searchTerm, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Toggle video privacy
    @PUT
    @Path("/{id}/privacy")
    public Response toggleVideoPrivacy(@PathParam("id") Long id) {
        try {
            boolean toggled = videoService.toggleVideoPrivacy(id);
            
            if (toggled) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Video privacy toggled successfully");
                return Response.ok(jsonb.toJson(response)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(createErrorResponse("Video not found"))
                        .build();
            }

        } catch (Exception e) {
            logger.error("Error toggling video privacy: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get paginated videos
    @GET
    public Response getVideosPaginated(@QueryParam("limit") @DefaultValue("20") int limit,
                                     @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            List<Video> videos = videoService.getVideosPaginated(limit, offset);
            return Response.ok(jsonb.toJson(videos)).build();

        } catch (Exception e) {
            logger.error("Error getting paginated videos", e);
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