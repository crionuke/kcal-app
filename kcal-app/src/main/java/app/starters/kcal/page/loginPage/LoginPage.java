package app.starters.kcal.page.loginPage;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/login")
public class LoginPage {

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response test() {
        return Response.seeOther(URI.create("/kcal/main-page")).build();
    }
}
