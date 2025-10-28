package app.starters.kcal.page.rootPage;

import app.starters.kcal.branding.BrandingConfig;
import app.starters.kcal.security.UserIdentity;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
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
@Path("/kcal")
@RequestScoped
@AllArgsConstructor
public class RootPage {

    final SecurityIdentity securityIdentity;
    final UserIdentity userIdentity;
    final BrandingConfig brandingConfig;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance rootPage(RootPageData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response get() {
        if (!securityIdentity.isAnonymous()) {
            return Response.seeOther(URI.create("/kcal/main-page")).build();
        }
        final var data = new RootPageData();
        data.guest = false;
        data.username = "";
        data.kcalFitBranding = brandingConfig.kcalFit();
        return Response.ok(Templates.rootPage(data)).build();
    }
}
