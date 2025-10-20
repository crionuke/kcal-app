package app.starters.kcal.page;

import app.starters.kcal.service.TimeZoneService;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.time.LocalDate;

@Slf4j
@Path("/kcal")
@AllArgsConstructor
public class MainPage {

    final SecurityIdentity securityIdentity;
    final TimeZoneService timeZoneService;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance mainPain(MainPageData data);
    }

    @GET
    public Response root() {
        return Response.seeOther(URI.create("/kcal/main-page")).build();
    }

    @GET
    @Path("/main-page")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@QueryParam("date") final LocalDate date,
                                @QueryParam("tz") final String tz) {
        final var zoneId = timeZoneService.parseTZ(tz);
        final var thisDay = timeZoneService.parseDate(date, zoneId);

        final var data = new MainPageData();

        data.tz = zoneId.toString();
        data.prevDay = thisDay.minusDays(1).toLocalDate();
        data.thisDay = thisDay.toLocalDate();
        data.nextDay = thisDay.plusDays(1).toLocalDate();

        data.username = securityIdentity.getPrincipal() != null
                ? securityIdentity.getPrincipal().getName()
                : "Anonymous";

        return Templates.mainPain(data);
    }
}
