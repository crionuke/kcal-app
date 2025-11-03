package app.starters.kcal.page.recentRecords;

import app.starters.kcal.branding.BrandingConfig;
import app.starters.kcal.record.RecordService;
import app.starters.kcal.security.UserIdentity;
import app.starters.kcal.service.EnergyCalculationService;
import app.starters.schema.kcal.product.EnergyBase;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/add-product/recent-records")
public class RecentRecordsPage {

    final RecordService recordService;
    final UserIdentity userIdentity;
    final EnergyCalculationService energyCalculationService;
    final BrandingConfig brandingConfig;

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
        data.kcalFitBranding = brandingConfig.kcalFit();

        final var filter = new RecordFilter();
        filter.deleted = false;
        filter.sortBy = List.of(RecordSortBy.CREATED_AT_DESC);
        filter.size = 50;

        final var records = recordService.filterUserRecords(userIdentity.getUserId(), filter);

        data.records = records.items.stream()
                .map(record -> {
                    final var product = record.getProduct();
                    final var recordData = new RecentRecordsData.RecordData();
                    recordData.id = record.getId();

                    if (product != null) {
                        recordData.title = product.getTitle();
                        recordData.brand = product.getBrand();
                        recordData.quantity = record.getQuantity();
                        recordData.energy = product.getEnergy();
                        recordData.base = product.getBase();
                        recordData.total = energyCalculationService.calculateEnergy(
                                record.getQuantity(),
                                product.getEnergy(),
                                product.getBase()
                        );
                    } else {
                        recordData.title = record.getTitle();
                        recordData.brand = null;
                        recordData.quantity = BigDecimal.ONE;
                        recordData.energy = record.getEnergy();
                        recordData.base = EnergyBase.TOTAL;
                        recordData.total = record.getEnergy();
                    }

                    recordData.dayDate = record.getDayDate();
                    recordData.mealType = record.getMealType();
                    return recordData;
                })
                .toList();

        return Templates.recentRecords(data);
    }
}
