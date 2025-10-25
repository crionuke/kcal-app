package app.starters.kcal.page.mergeGuest;

import app.starters.kcal.guest.GuestService;
import app.starters.kcal.security.UserIdentity;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.Authenticated;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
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
@Path("/kcal/merge-guest")
public class MergeGuestPage {

    final GuestService guestService;
    final UserIdentity userIdentity;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance mergeGuest(final MergeGuestData data);
    }

    @GET
    @Authenticated
    @Produces(MediaType.TEXT_HTML)
    public Response get() {
        final var guestContext = userIdentity.getGuestContext().get();
        if (guestContext == null) {
            return Response.seeOther(URI.create("/kcal/main-page")).build();
        }

        final var data = new MergeGuestData();
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();
        return Response.ok(Templates.mergeGuest(data)).build();
    }

    @POST
    public Response post(@Valid @NotNull @BeanParam final MergeGuestForm form) {
        if (form.isTransfer()) {
            log.info("User chose to transfer guest data");
        } else {
            log.info("User chose not to transfer guest data");
        }

        return Response.seeOther(URI.create("/kcal/main-page"))
                .cookie(guestService.createExpiredCookie())
                .build();
    }
}
