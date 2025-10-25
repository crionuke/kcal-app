package app.starters.kcal.page.loginPage;

import app.starters.kcal.security.UserIdentity;
import io.quarkus.security.Authenticated;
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

    final UserIdentity userIdentity;

    @GET
    @Authenticated
    @Produces(MediaType.TEXT_HTML)
    public Response get() {
        log.info("Logged in as {}", userIdentity.getUsername());

        final var guestContext = userIdentity.getGuestContext().get();
        if (guestContext != null) {
            log.info("Guest context exists, asking to merge data");
            return Response.seeOther(URI.create("/kcal/merge-guest")).build();
        } else {
            return Response.seeOther(URI.create("/kcal/main-page")).build();
        }
    }
}
