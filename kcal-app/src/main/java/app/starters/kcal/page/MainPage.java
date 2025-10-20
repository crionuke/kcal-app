package app.starters.kcal.page;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/kcal")
public class MainPage {

    @Inject
    SecurityIdentity securityIdentity;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance mainPain(MainPageData data);
    }

    @GET
    @Path("/main-page")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get() {
        final var data = new MainPageData();
        data.username = securityIdentity.getPrincipal() != null
                ? securityIdentity.getPrincipal().getName()
                : "Anonymous";
        return Templates.mainPain(data);
    }
}
