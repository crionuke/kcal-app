package app.starters.kcal.page.newProduct;

import app.starters.kcal.product.ProductService;
import app.starters.kcal.security.UserIdentity;
import app.starters.schema.kcal.product.NewProduct;
import app.starters.schema.kcal.product.ServingUnit;
import app.starters.schema.kcal.product.VolumeUnit;
import app.starters.schema.kcal.product.WeightUnit;
import app.starters.schema.kcal.record.MealType;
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
import java.util.Arrays;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/add-product/new-product")
public class NewProductPage {

    final UserIdentity userIdentity;
    final ProductService productService;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance newProduct(NewProductData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@NotNull @QueryParam("date") final LocalDate date,
                                @NotNull @QueryParam("meal") final MealType meal) {
        final var thisDay = date.atStartOfDay(userIdentity.getZone()).toOffsetDateTime();

        final var data = new NewProductData();
        data.date = thisDay.toLocalDate();
        data.meal = meal;
        data.weightUnits = Arrays.stream(WeightUnit.values()).toList();
        data.selectedWeightUnit = WeightUnit.GRAMS;
        data.servingUnits = Arrays.stream(ServingUnit.values()).toList();
        data.selectedServingUnit = ServingUnit.ITEMS;
        data.volumeUnits = Arrays.stream(VolumeUnit.values()).toList();
        data.selectedVolumeUnit = VolumeUnit.MILLILITRES;
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();
        return Templates.newProduct(data);
    }

    @POST
    public Response post(@Valid @BeanParam final NewProductForm form) {
        final var newProduct = new NewProduct();
        newProduct.title = form.getTitle();
        newProduct.energy = form.getEnergy();
        newProduct.brand = form.getBrand();
        newProduct.weight = form.getWeight();
        newProduct.weightUnit = form.getWeightUnit();
        newProduct.servings = form.getServings();
        newProduct.servingUnit = form.getServingUnit();
        newProduct.volume = form.getVolume();
        newProduct.volumeUnit = form.getVolumeUnit();
        newProduct.carbs = form.getCarbs();
        newProduct.proteins = form.getProteins();
        newProduct.fats = form.getFats();

        final var product = productService.create(userIdentity.getUserId(), newProduct);

        final var redirectUrl = "/kcal/add-product/new-record?date=%s&meal=%s&productId=%d"
                .formatted(form.getDate(), form.getMeal(), product.getId());
        return Response.seeOther(URI.create(redirectUrl)).build();
    }
}
