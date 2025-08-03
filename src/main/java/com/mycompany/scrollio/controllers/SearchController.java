package com.mycompany.scrollio.controllers;

import com.mycompany.scrollio.system.User.UserDAO;
import com.mycompany.scrollio.system.Video.VideoDAO;
import com.mycompany.scrollio.system.User.User;
import com.mycompany.scrollio.system.Video.Video;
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

@Path("/api/search")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SearchController {
    private static final Logger logger = LoggerFactory.getLogger(SearchController.class);
    private final UserDAO userDAO;
    private final VideoDAO videoDAO;
    private final Jsonb jsonb;

    public SearchController() {
        this.userDAO = new UserDAO();
        this.videoDAO = new VideoDAO();
        this.jsonb = JsonbBuilder.create();
    }

    // Search videos
    @GET
    @Path("/videos")
    public Response searchVideos(@QueryParam("q") String query,
                               @QueryParam("limit") @DefaultValue("20") int limit,
                               @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            if (query == null || query.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Search query is required"))
                        .build();
            }

            List<Video> videos = videoDAO.searchVideos(query, limit, offset);
            return Response.ok(jsonb.toJson(videos)).build();

        } catch (SQLException e) {
            logger.error("Error searching videos: {}", query, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Search users
    @GET
    @Path("/users")
    public Response searchUsers(@QueryParam("q") String query,
                             @QueryParam("limit") @DefaultValue("20") int limit,
                             @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            if (query == null || query.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Search query is required"))
                        .build();
            }

            List<User> users = userDAO.searchUsers(query, limit, offset);
            return Response.ok(jsonb.toJson(users)).build();

        } catch (SQLException e) {
            logger.error("Error searching users: {}", query, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Search hashtags
    @GET
    @Path("/hashtags")
    public Response searchHashtags(@QueryParam("q") String query,
                                 @QueryParam("limit") @DefaultValue("20") int limit,
                                 @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            if (query == null || query.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Search query is required"))
                        .build();
            }

            // TODO: Implement hashtag search when TagDAO is created
            Map<String, Object> response = new HashMap<>();
            response.put("hashtags", new java.util.ArrayList<>());
            response.put("message", "Hashtag search coming soon");
            
            return Response.ok(jsonb.toJson(response)).build();

        } catch (Exception e) {
            logger.error("Error searching hashtags: {}", query, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Combined search (videos, users, hashtags)
    @GET
    public Response combinedSearch(@QueryParam("q") String query,
                                @QueryParam("type") @DefaultValue("all") String type,
                                @QueryParam("limit") @DefaultValue("20") int limit,
                                @QueryParam("offset") @DefaultValue("0") int offset) {
        try {
            if (query == null || query.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Search query is required"))
                        .build();
            }

            Map<String, Object> results = new HashMap<>();
            
            switch (type.toLowerCase()) {
                case "videos":
                    List<Video> videos = videoDAO.searchVideos(query, limit, offset);
                    results.put("videos", videos);
                    break;
                    
                case "users":
                    List<User> users = userDAO.searchUsers(query, limit, offset);
                    results.put("users", users);
                    break;
                    
                case "hashtags":
                    // TODO: Implement hashtag search
                    results.put("hashtags", new java.util.ArrayList<>());
                    break;
                    
                case "all":
                default:
                    // Search all types
                    List<Video> allVideos = videoDAO.searchVideos(query, limit/3, offset);
                    List<User> allUsers = userDAO.searchUsers(query, limit/3, offset);
                    
                    results.put("videos", allVideos);
                    results.put("users", allUsers);
                    results.put("hashtags", new java.util.ArrayList<>());
                    break;
            }
            
            results.put("query", query);
            results.put("type", type);
            
            return Response.ok(jsonb.toJson(results)).build();

        } catch (SQLException e) {
            logger.error("Error in combined search: {}", query, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get trending searches
    @GET
    @Path("/trending")
    public Response getTrendingSearches() {
        try {
            // TODO: Implement trending searches based on recent activity
            Map<String, Object> response = new HashMap<>();
            response.put("trending_searches", new String[]{
                "#funny", "#dance", "#music", "#food", "#travel",
                "#fitness", "#beauty", "#gaming", "#education", "#comedy"
            });
            
            return Response.ok(jsonb.toJson(response)).build();

        } catch (Exception e) {
            logger.error("Error getting trending searches", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Get search suggestions
    @GET
    @Path("/suggestions")
    public Response getSearchSuggestions(@QueryParam("q") String query) {
        try {
            if (query == null || query.trim().isEmpty()) {
                return Response.ok(jsonb.toJson(new String[]{})).build();
            }

            // TODO: Implement search suggestions based on popular searches
            Map<String, Object> response = new HashMap<>();
            response.put("suggestions", new String[]{
                query + " videos",
                query + " users",
                query + " hashtag",
                query + " trending"
            });
            
            return Response.ok(jsonb.toJson(response)).build();

        } catch (Exception e) {
            logger.error("Error getting search suggestions", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse("Internal server error"))
                    .build();
        }
    }

    // Advanced search with filters
    @POST
    @Path("/advanced")
    public Response advancedSearch(String requestBody) {
        try {
            Map<String, Object> request = jsonb.fromJson(requestBody, Map.class);
            String query = (String) request.get("query");
            String type = (String) request.get("type");
            Integer limit = request.get("limit") != null ? Integer.valueOf(request.get("limit").toString()) : 20;
            Integer offset = request.get("offset") != null ? Integer.valueOf(request.get("offset").toString()) : 0;
            
            // Additional filters
            String sortBy = (String) request.get("sort_by");
            String dateFilter = (String) request.get("date_filter");
            Boolean verifiedOnly = request.get("verified_only") != null ? Boolean.valueOf(request.get("verified_only").toString()) : false;

            if (query == null || query.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(createErrorResponse("Search query is required"))
                        .build();
            }

            Map<String, Object> results = new HashMap<>();
            
            // TODO: Implement advanced search with filters
            results.put("query", query);
            results.put("filters", request);
            results.put("results", new java.util.ArrayList<>());
            results.put("message", "Advanced search coming soon");
            
            return Response.ok(jsonb.toJson(results)).build();

        } catch (Exception e) {
            logger.error("Error in advanced search", e);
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