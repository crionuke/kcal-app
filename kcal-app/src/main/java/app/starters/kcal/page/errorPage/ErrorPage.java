package app.starters.kcal.page.errorPage;

import app.starters.kcal.branding.BrandingConfig;
import app.starters.kcal.security.UserIdentity;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Path("/kcal/error")
@RequestScoped
@AllArgsConstructor
public class ErrorPage {

    final BrandingConfig brandingConfig;
    final UserIdentity userIdentity;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance errorPage(ErrorData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@QueryParam("title") final String title,
                                @QueryParam("message") final String message) {
        final var data = new ErrorData();
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();
        data.kcalFitBranding = brandingConfig.kcalFit();
        data.errorTitle = title != null ? title : "Error";
        data.errorMessage = message != null ? message : "An unexpected error occurred";

        return Templates.errorPage(data);
    }
}
