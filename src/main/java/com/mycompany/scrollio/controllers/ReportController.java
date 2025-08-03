package com.mycompany.scrollio.controllers;

import com.mycompany.scrollio.system.Report.Report;
import com.mycompany.scrollio.system.Report.ReportService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.List;

@Path("/api/reports")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReportController {
    @Inject
    private ReportService reportService;

    @GET
    public List<Report> getAllReports(@QueryParam("limit") @DefaultValue("20") int limit,
                                      @QueryParam("offset") @DefaultValue("0") int offset) throws SQLException {
        return reportService.getAllReports(limit, offset);
    }

    @GET
    @Path("/{id}")
    public Report getReportById(@PathParam("id") Long id) throws SQLException {
        return reportService.getReportById(id);
    }

    @POST
    public Response createReport(Report report) {
        Long id = reportService.createReport(report);
        return Response.ok(id).build();
    }

    @PUT
    @Path("/{id}/status")
    public Response updateReportStatus(@PathParam("id") Long id, Report report) {
        report.setId(id);
        boolean updated = reportService.updateReportStatus(report);
        return updated ? Response.ok().build() : Response.status(Response.Status.NOT_FOUND).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteReport(@PathParam("id") Long id) throws SQLException {
        boolean deleted = reportService.deleteReport(id);
        return deleted ? Response.ok().build() : Response.status(Response.Status.NOT_FOUND).build();
    }
} 