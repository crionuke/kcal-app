package app.starters.kcal.page;

import app.starters.kcal.security.UserIdentity;
import app.starters.kcal.service.TimeZoneService;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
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
@RequestScoped
@AllArgsConstructor
public class MainPage {

    final TimeZoneService timeZoneService;
    final UserIdentity userIdentity;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance mainPage(MainPageData data);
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

        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getName();

        return Templates.mainPage(data);
    }
}
