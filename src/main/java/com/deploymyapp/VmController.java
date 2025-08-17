package com.deploymyapp;

import java.util.List;
import java.util.UUID;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/vms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VmController {

    @Inject
    FirecrackerService firecrackerService;

    @POST
    public Response createVM(VmConfiguration vm) {
        firecrackerService.createVM(vm);
        return Response.status(Response.Status.ACCEPTED).build();
    }

    @DELETE
    @Path("/{vmId}")
    public Response deleteVM(@PathParam("vmId") UUID vmId) {
        firecrackerService.deleteVM(vmId);
        return Response.status(Response.Status.ACCEPTED).build();
    }

    @GET
    public List<String> listVMs() {
        return firecrackerService.getVms();
    }

    @GET
    @Path("/{vmId}")
    public Response getVMStatus(@PathParam("vmId") UUID vmId) {
        boolean isRunning = firecrackerService.getVm(vmId);
        return Response.ok(isRunning).build();
    }
}
