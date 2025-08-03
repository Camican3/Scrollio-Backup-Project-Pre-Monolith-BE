package com.mycompany.scrollio.controllers;

import com.mycompany.scrollio.system.Tag.Tag;
import com.mycompany.scrollio.system.Tag.TagService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.List;

@Path("/api/tags")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TagController {
    @Inject
    private TagService tagService;

    @GET
    public List<Tag> getAllTags(@QueryParam("limit") @DefaultValue("20") int limit,
                                @QueryParam("offset") @DefaultValue("0") int offset) throws SQLException {
        return tagService.getAllTags(limit, offset);
    }

    @GET
    @Path("/{id}")
    public Tag getTagById(@PathParam("id") Long id) throws SQLException {
        return tagService.getTagById(id);
    }

    @GET
    @Path("/name/{name}")
    public Tag getTagByName(@PathParam("name") String name) throws SQLException {
        return tagService.getTagByName(name);
    }

    @POST
    public Response createTag(Tag tag) {
        Long id = tagService.createTag(tag);
        return Response.ok(id).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateTag(@PathParam("id") Long id, Tag tag) {
        tag.setId(id);
        boolean updated = tagService.updateTag(tag);
        return updated ? Response.ok().build() : Response.status(Response.Status.NOT_FOUND).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteTag(@PathParam("id") Long id) throws SQLException {
        boolean deleted = tagService.deleteTag(id);
        return deleted ? Response.ok().build() : Response.status(Response.Status.NOT_FOUND).build();
    }

    @GET
    @Path("/search")
    public List<Tag> searchTags(@QueryParam("search") String search,
                                @QueryParam("limit") @DefaultValue("20") int limit,
                                @QueryParam("offset") @DefaultValue("0") int offset) throws SQLException {
        return tagService.searchTags(search, limit, offset);
    }

    @GET
    @Path("/trending")
    public List<Tag> getTrendingTags(@QueryParam("limit") @DefaultValue("10") int limit) throws SQLException {
        return tagService.getTrendingTags(limit);
    }

    @GET
    @Path("/count")
    public int getTagCount() {
        return tagService.getTagCount();
    }
} 