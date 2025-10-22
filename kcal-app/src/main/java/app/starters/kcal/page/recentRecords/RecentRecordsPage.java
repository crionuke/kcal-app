package app.starters.kcal.page.recentRecords;

import app.starters.kcal.record.RecordService;
import app.starters.kcal.security.UserIdentity;
import app.starters.schema.kcal.record.MealType;
import app.starters.schema.kcal.record.RecordFilter;
import app.starters.schema.kcal.record.RecordSortBy;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/add-product/recent-records")
public class RecentRecordsPage {

    final RecordService recordService;
    final UserIdentity userIdentity;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance recentRecords(final RecentRecordsData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@NotNull @QueryParam("date") final LocalDate date,
                                @NotNull @QueryParam("meal") final MealType meal) {
        final var data = new RecentRecordsData();

        data.date = date;
        data.meal = meal;
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();

        final var filter = new RecordFilter();
        filter.deleted = false;
        filter.sortBy = List.of(RecordSortBy.CREATED_AT_DESC);
        filter.size = 50;

        final var records = recordService.filter(userIdentity.getUserId(), filter);

        data.records = records.items.stream()
                .map(record -> {
                    final var recordData = new RecentRecordsData.RecordData();
                    recordData.id = record.getId();
                    recordData.product = record.getProduct().getTitle();
                    recordData.brand = record.getProduct().getBrand();
                    recordData.quantity = record.getQuantity();
                    recordData.energy = record.getProduct().getEnergy();
                    recordData.total = record.getQuantity().multiply(record.getProduct().getEnergy());
                    recordData.dayDate = record.getDayDate();
                    recordData.mealType = record.getMealType();
                    return recordData;
                })
                .toList();

        return Templates.recentRecords(data);
    }
}
