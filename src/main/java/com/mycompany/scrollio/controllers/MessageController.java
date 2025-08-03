package com.mycompany.scrollio.controllers;

import com.mycompany.scrollio.system.Message.Message;
import com.mycompany.scrollio.system.Message.MessageService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.List;

@Path("/api/messages")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MessageController {
    @Inject
    private MessageService messageService;

    @GET
    public List<Message> getMessages(@QueryParam("userId") Long userId,
                                     @QueryParam("limit") @DefaultValue("20") int limit,
                                     @QueryParam("offset") @DefaultValue("0") int offset) {
        return messageService.getMessagesForUser(userId, limit, offset);
    }

    @GET
    @Path("/{id}")
    public Message getMessageById(@PathParam("id") Long id) throws SQLException {
        return messageService.getMessageById(id);
    }

    @POST
    public Response sendMessage(Message message) {
        Long id = messageService.sendMessage(message);
        return Response.ok(id).build();
    }

    @PUT
    @Path("/{id}/read")
    public Response markMessageAsRead(@PathParam("id") Long id) throws SQLException {
        boolean marked = messageService.markMessageAsRead(id);
        return marked ? Response.ok().build() : Response.status(Response.Status.NOT_FOUND).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteMessage(@PathParam("id") Long id) {
        boolean deleted = messageService.deleteMessage(id);
        return deleted ? Response.ok().build() : Response.status(Response.Status.NOT_FOUND).build();
    }
} 