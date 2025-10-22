package app.starters.kcal.page.mainPage;

import app.starters.kcal.record.RecordService;
import app.starters.kcal.security.UserIdentity;
import app.starters.kcal.service.TimeZoneService;
import app.starters.schema.kcal.record.RecordFilter;
import app.starters.schema.kcal.record.RecordSortBy;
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

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Path("/kcal")
@RequestScoped
@AllArgsConstructor
public class MainPage {

    final StatsService statsService;
    final TimeZoneService timeZoneService;
    final RecordService recordService;
    final UserIdentity userIdentity;
    final MealService mealService;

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
    public TemplateInstance get(@QueryParam("date") final LocalDate date) {
        final var thisDay = timeZoneService.parseDate(date, userIdentity.getZone());

        final var data = new MainPageData();

        data.prevDay = thisDay.minusDays(1).toLocalDate();
        data.thisDay = thisDay.toLocalDate();
        data.nextDay = thisDay.plusDays(1).toLocalDate();

        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();

        final var filter = new RecordFilter();
        filter.deleted = false;
        filter.fromDay = data.thisDay;
        filter.toDay = data.thisDay;
        filter.sortBy = List.of(RecordSortBy.MEAL_TYPE_ASC, RecordSortBy.CREATED_AT_ASC);

        final var records = recordService.filter(userIdentity.getUserId(), filter);
        data.meals = mealService.buildMealList(records.items);

        final var dailyGoal = new BigDecimal("2200");
        data.stats = statsService.buildStats(records.items, dailyGoal);

        return Templates.mainPage(data);
    }
}
