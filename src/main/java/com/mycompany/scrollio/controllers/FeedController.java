package com.mycompany.scrollio.controllers;

import com.mycompany.scrollio.system.Video.VideoService;
import com.mycompany.scrollio.system.Video.Video;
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

@Path("/api/feed")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FeedController {
    private static final Logger logger = LoggerFactory.getLogger(FeedController.class);
    private final VideoService videoService;
    private final Jsonb jsonb;

    public FeedController() {
        this.videoService = new VideoService();
        this.jsonb = JsonbBuilder.create();
    }

    // Get main feed videos
    @GET
    public Response getFeedVideos(@QueryParam("limit") @DefaultValue("20") int limit,
                                @QueryParam("offset") @DefaultValue("0") int offset,
                                @QueryParam("user_id") Long userId) {
        try {
            List<Video> videos = videoService.getFeedVideos(limit, offset);
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos);
            response.put("has_more", videos.size() == limit);
            response.put("next_offset", offset + limit);
            
            return Response.ok(jsonb.toJson(response)).build();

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
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos);
            response.put("has_more", videos.size() == limit);
            response.put("next_offset", offset + limit);
            
            return Response.ok(jsonb.toJson(response)).build();

        } catch (Exception e) {
            logger.error("Error getting trending videos", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get videos from followed users
    @GET
    @Path("/following")
    public Response getFollowingFeed(@QueryParam("user_id") Long userId,
                                  @QueryParam("limit") @DefaultValue("20") int limit,
                                  @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            if (userId == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("User ID is required"))
                        .build();
            }

            // TODO: Implement following feed when FollowDAO is integrated
            List<Video> videos = videoService.getFeedVideos(limit, offset);
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos);
            response.put("has_more", videos.size() == limit);
            response.put("next_offset", offset + limit);
            response.put("message", "Following feed coming soon");
            
            return Response.ok(jsonb.toJson(response)).build();

        } catch (Exception e) {
            logger.error("Error getting following feed for user: {}", userId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get recommended videos
    @GET
    @Path("/recommended")
    public Response getRecommendedVideos(@QueryParam("user_id") Long userId,
                                      @QueryParam("limit") @DefaultValue("20") int limit,
                                      @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            if (userId == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("User ID is required"))
                        .build();
            }

            // TODO: Implement recommendation algorithm
            List<Video> videos = videoService.getTrendingVideos(limit, offset);
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos);
            response.put("has_more", videos.size() == limit);
            response.put("next_offset", offset + limit);
            response.put("message", "Recommendations coming soon");
            
            return Response.ok(jsonb.toJson(response)).build();

        } catch (Exception e) {
            logger.error("Error getting recommended videos for user: {}", userId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get videos by category
    @GET
    @Path("/category/{category}")
    public Response getVideosByCategory(@PathParam("category") String category,
                                     @QueryParam("limit") @DefaultValue("20") int limit,
                                     @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            // TODO: Implement category-based filtering
            List<Video> videos = videoService.getFeedVideos(limit, offset);
            
            Map<String, Object> response = new HashMap<>();
            response.put("videos", videos);
            response.put("category", category);
            response.put("has_more", videos.size() == limit);
            response.put("next_offset", offset + limit);
            response.put("message", "Category filtering coming soon");
            
            return Response.ok(jsonb.toJson(response)).build();

        } catch (Exception e) {
            logger.error("Error getting videos by category: {}", category, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get live videos
    @GET
    @Path("/live")
    public Response getLiveVideos(@QueryParam("limit") @DefaultValue("20") int limit,
                                @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            // TODO: Implement live video functionality
            Map<String, Object> response = new HashMap<>();
            response.put("live_videos", new java.util.ArrayList<>());
            response.put("message", "Live streaming coming soon");
            
            return Response.ok(jsonb.toJson(response)).build();

        } catch (Exception e) {
            logger.error("Error getting live videos", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get feed statistics
    @GET
    @Path("/stats")
    public Response getFeedStats(@QueryParam("user_id") Long userId) {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("total_videos", 0);
            stats.put("trending_videos", 0);
            stats.put("following_count", 0);
            stats.put("follower_count", 0);
            stats.put("message", "Feed statistics coming soon");
            
            return Response.ok(jsonb.toJson(stats)).build();

        } catch (Exception e) {
            logger.error("Error getting feed stats", e);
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