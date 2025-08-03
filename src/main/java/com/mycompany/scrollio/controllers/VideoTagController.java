package com.mycompany.scrollio.controllers;

import com.mycompany.scrollio.system.Tag.Tag;
import com.mycompany.scrollio.system.VideoTag.VideoTag;
import com.mycompany.scrollio.system.VideoTag.VideoTagService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.List;

@Path("/api/videotags")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VideoTagController {
    @Inject
    private VideoTagService videoTagService;

    @GET
    public List<VideoTag> getAllVideoTags(@QueryParam("limit") @DefaultValue("20") int limit,
                                          @QueryParam("offset") @DefaultValue("0") int offset) {
        return videoTagService.getAllVideoTags(limit, offset);
    }

    @GET
    @Path("/{id}")
    public Response getVideoTagById(@PathParam("id") Long id) throws SQLException {
        return videoTagService.getVideoTagById(id)
                .map(videoTag -> Response.ok(videoTag).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response addTagToVideo(VideoTag videoTag) {
        boolean added = videoTagService.addTagToVideo(videoTag);
        return added ? Response.ok().build() : Response.status(Response.Status.BAD_REQUEST).build();
    }

    @DELETE
    @Path("/{videoId}/{tagId}")
    public Response removeTagFromVideo(@PathParam("videoId") Long videoId, @PathParam("tagId") Long tagId) {
        boolean removed = videoTagService.removeTagFromVideo(videoId, tagId);
        return removed ? Response.ok().build() : Response.status(Response.Status.NOT_FOUND).build();
    }

    @GET
    @Path("/videos/{videoId}/tags")
    public List<Tag> getTagsForVideo(@PathParam("videoId") Long videoId) throws SQLException {
        return videoTagService.getTagsForVideo(videoId);
    }

    @GET
    @Path("/tags/{tagId}/videos")
    public List<VideoTag> getVideosForTag(@PathParam("tagId") Long tagId) {
        return videoTagService.getVideosForTag(tagId);
    }
} 