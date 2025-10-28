package app.starters.kcal.page.changeGoal;

import app.starters.kcal.branding.BrandingConfig;
import app.starters.kcal.extenstion.BigDecimalExtensions;
import app.starters.kcal.goal.GoalNotFound;
import app.starters.kcal.goal.GoalService;
import app.starters.kcal.security.UserIdentity;
import app.starters.kcal.service.CacheService;
import app.starters.kcal.page.FormType;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/change-goal")
public class ChangeGoalPage {

    final ChangeGoalService changeGoalService;
    final CacheService cacheService;
    final GoalService goalService;

    final ObjectMapper objectMapper;
    final UserIdentity userIdentity;
    final BrandingConfig brandingConfig;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance changeGoal(ChangeGoalData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response get(@NotNull @QueryParam("date") final LocalDate date,
                        @CookieParam(ChangeGoalCookie.ERROR_COOKIE) final Cookie errors) {
        final var thisDay = date.atStartOfDay(userIdentity.getZone()).toOffsetDateTime();

        final var data = new ChangeGoalData();
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();
        data.kcalFitBranding = brandingConfig.kcalFit();

        data.date = thisDay.toLocalDate();
        final var existingGoal = goalService.getForDay(userIdentity.getUserId(), data.date);
        if (existingGoal.isEmpty()) {
            throw new GoalNotFound(data.date);
        }
        data.goalValue = BigDecimalExtensions.display(existingGoal.get().getGoalValue());

        final var cachedForm = cacheService.getFormDraft(userIdentity.getUserId(), FormType.CHANGE_GOAL,
                ChangeGoalForm.class);
        cachedForm.ifPresent(form -> {
            data.goalValue = form.getGoalValue();
        });

        final var responseBuilder = Response.ok(Templates.changeGoal(data));
        if (errors != null) {
            data.errors = changeGoalService.decodeErrorCookie(errors);
            responseBuilder.cookie(changeGoalService.clearErrorCookie());
        }

        return responseBuilder.build();
    }

    @POST
    public Object post(@NotNull @Valid @BeanParam final ChangeGoalForm form) {
        final var userId = userIdentity.getUserId();
        cacheService.putFormDraft(userId, FormType.CHANGE_GOAL, form, Duration.ofHours(1));

        final var errors = new ArrayList<ChangeGoalError>();
        final var goalValue = changeGoalService.parseGoalValue(form, errors);

        if (errors.isEmpty()) {
            goalService.updateOrCreate(userId, form.getDate(), goalValue);
            cacheService.deleteFormDraft(userId, FormType.CHANGE_GOAL);
            final var mainPageUri = UriBuilder.fromPath("/kcal/main-page")
                    .queryParam("date", form.getDate())
                    .build();
            return Response.seeOther(mainPageUri).build();
        } else {
            final var redirectUri = UriBuilder.fromPath("/kcal/change-goal")
                    .queryParam("date", form.getDate())
                    .build();
            final var cookie = changeGoalService.encodeErrorCookie(errors);
            return Response.seeOther(redirectUri)
                    .cookie(cookie)
                    .build();
        }
    }
}
