package app.starters.schema.kcal.guest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/v1/guests")
public interface GuestApi {

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    GuestDto create(@Valid @NotNull NewGuest request);

    @GET
    @Path("/{uid}")
    @Produces(MediaType.APPLICATION_JSON)
    GuestDto get(@PathParam("uid") @NotBlank @Size(max = 36) String uid);

    @DELETE
    @Path("/{uid}")
    void delete(@PathParam("uid") @NotBlank @Size(max = 36) String uid);
}
