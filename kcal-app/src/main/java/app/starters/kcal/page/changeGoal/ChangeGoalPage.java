package app.starters.kcal.page.changeGoal;

import app.starters.kcal.goal.GoalNotFound;
import app.starters.kcal.goal.GoalService;
import app.starters.kcal.security.UserIdentity;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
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
@RequestScoped
@AllArgsConstructor
@Path("/kcal/change-goal")
public class ChangeGoalPage {

    final UserIdentity userIdentity;
    final GoalService goalService;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance changeGoal(ChangeGoalData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@NotNull @QueryParam("date") final LocalDate date) {
        final var thisDay = date.atStartOfDay(userIdentity.getZone()).toOffsetDateTime();

        final var data = new ChangeGoalData();
        data.date = thisDay.toLocalDate();
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();

        final var existingGoal = goalService.getForDay(userIdentity.getUserId(), data.date);
        if (existingGoal.isEmpty()) {
            throw new GoalNotFound(data.date);
        }
        data.currentGoal = existingGoal.get().getGoalValue();

        return Templates.changeGoal(data);
    }

    @POST
    public Response post(@Valid @BeanParam final ChangeGoalForm form) {
        goalService.updateOrCreate(userIdentity.getUserId(), form.getDate(), form.getGoalValue());

        final var redirectUrl = "/kcal/main-page?date=%s".formatted(form.getDate());
        return Response.seeOther(URI.create(redirectUrl)).build();
    }
}
