package com.deploymyapp;

import java.util.List;
import java.util.UUID;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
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
    CloudHypervisorService cloudHypervisorService;

    @POST
    public Response createVM(VmConfiguration vm) {
        UUID vmId = cloudHypervisorService.createVM(vm);
        return Response.status(Response.Status.ACCEPTED).entity(vmId).build();
    }

    @PUT
    @Path("/{vmId}")
    public Response modifyVM(@PathParam("vmId") UUID vmId, VmConfiguration vm) {
        cloudHypervisorService.modifyVM(vmId, vm);
        return Response.status(Response.Status.ACCEPTED).build();
    }

    @DELETE
    @Path("/{vmId}")
    public Response deleteVM(@PathParam("vmId") UUID vmId) {
        cloudHypervisorService.deleteVM(vmId);
        return Response.status(Response.Status.ACCEPTED).build();
    }

    @GET
    public List<UUID> listVMs() {
        return cloudHypervisorService.getVms();
    }

    @GET
    @Path("/{vmId}")
    public Response getVMStatus(@PathParam("vmId") UUID vmId) {
        boolean isRunning = cloudHypervisorService.getVm(vmId);
        return Response.ok(isRunning).build();
    }
}
