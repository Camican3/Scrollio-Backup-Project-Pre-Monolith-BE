package com.mycompany.scrollio.controllers;

import com.mycompany.scrollio.system.Ad.Ad;
import com.mycompany.scrollio.system.Ad.AdService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.List;

@Path("/api/ads")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AdController {
    @Inject
    private AdService adService;

    @GET
    public List<Ad> getAllAds(@QueryParam("limit") @DefaultValue("20") int limit,
                              @QueryParam("offset") @DefaultValue("0") int offset) throws SQLException {
        return adService.getAllAds(limit, offset);
    }

    @GET
    @Path("/{id}")
    public Ad getAdById(@PathParam("id") Long id) throws SQLException {
        return adService.getAdById(id);
    }

    @POST
    public Response createAd(Ad ad) {
        Long id = adService.createAd(ad);
        return Response.ok(id).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateAd(@PathParam("id") Long id, Ad ad) {
        ad.setId(id);
        boolean updated = adService.updateAd(ad);
        return updated ? Response.ok().build() : Response.status(Response.Status.NOT_FOUND).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteAd(@PathParam("id") Long id) throws SQLException {
        boolean deleted = adService.deleteAd(id);
        return deleted ? Response.ok().build() : Response.status(Response.Status.NOT_FOUND).build();
    }
} 