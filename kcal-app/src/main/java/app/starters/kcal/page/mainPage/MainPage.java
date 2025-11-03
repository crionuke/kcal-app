package app.starters.kcal.page.mainPage;

import app.starters.kcal.branding.BrandingConfig;
import app.starters.kcal.goal.GoalService;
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
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Path("/kcal")
@RequestScoped
@AllArgsConstructor
public class MainPage {

    final TimeZoneService timeZoneService;
    final RecordService recordService;
    final StatsService statsService;
    final UserIdentity userIdentity;
    final MealService mealService;
    final GoalService goalService;
    final BrandingConfig brandingConfig;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance mainPage(MainData data);
    }

    @GET
    @Path("/main-page")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@QueryParam("date") final LocalDate date) {
        final var thisDay = timeZoneService.parseDate(date, userIdentity.getZone());

        final var data = new MainData();
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();
        data.kcalFitBranding = brandingConfig.kcalFit();

        data.prevDay = thisDay.minusDays(1).toLocalDate();
        data.thisDay = thisDay.toLocalDate();
        data.nextDay = thisDay.plusDays(1).toLocalDate();
        data.isToday = data.thisDay.equals(LocalDate.now(userIdentity.getZone()));

        final var filter = new RecordFilter();
        filter.deleted = false;
        filter.fromDay = data.thisDay;
        filter.toDay = data.thisDay;
        filter.sortBy = List.of(RecordSortBy.MEAL_TYPE_ASC, RecordSortBy.CREATED_AT_ASC);
        final var records = recordService.filterUserRecords(userIdentity.getUserId(), filter);
        data.meals = mealService.buildMealList(records.items);

        final BigDecimal dailyGoal;
        final var goalOptional = goalService.getForDay(userIdentity.getUserId(), data.thisDay);
        if (goalOptional.isPresent()) {
            dailyGoal = goalOptional.get().getGoalValue();
        } else {
            final var goal = goalService.updateOrCreate(userIdentity.getUserId(), data.thisDay, new BigDecimal("2000"));
            dailyGoal = goal.getGoalValue();
        }
        data.stats = statsService.buildStats(records.items, dailyGoal);

        return Templates.mainPage(data);
    }
}
