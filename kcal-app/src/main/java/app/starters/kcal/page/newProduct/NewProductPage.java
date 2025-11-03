package app.starters.kcal.page.newProduct;

import app.starters.kcal.branding.BrandingConfig;
import app.starters.kcal.page.FormType;
import app.starters.kcal.product.ProductService;
import app.starters.kcal.security.UserIdentity;
import app.starters.kcal.service.CacheService;
import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.product.NewProduct;
import app.starters.schema.kcal.record.MealType;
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

import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/add-product/new-product")
public class NewProductPage {

    final NewProductService newProductService;
    final ProductService productService;
    final CacheService cacheService;
    final UserIdentity userIdentity;
    final BrandingConfig brandingConfig;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance newProduct(NewProductData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response get(@NotNull @QueryParam("date") final LocalDate date,
                        @NotNull @QueryParam("meal") final MealType meal,
                        @CookieParam(NewProductCookie.ERROR_COOKIE) final Cookie errors) {
        final var thisDay = date.atStartOfDay(userIdentity.getZone()).toOffsetDateTime();

        final var data = new NewProductData();
        data.date = thisDay.toLocalDate();
        data.meal = meal;
        data.energyBases = Arrays.stream(EnergyBase.values()).toList();
        data.selectedEnergyBase = EnergyBase.PER_100G;
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();
        data.kcalFitBranding = brandingConfig.kcalFit();

        final var cachedForm = cacheService.getFormDraft(userIdentity.getUserId(), FormType.NEW_PRODUCT,
                NewProductForm.class);
        cachedForm.ifPresent(form -> {
            data.title = form.getTitle();
            data.energy = form.getEnergy();
            data.selectedEnergyBase = form.getBase();
            data.brand = form.getBrand();
            data.carbs = form.getCarbs();
            data.proteins = form.getProteins();
            data.fats = form.getFats();
        });

        final var responseBuilder = Response.ok(Templates.newProduct(data));
        if (errors != null) {
            data.errors = newProductService.decodeErrorCookie(errors);
            responseBuilder.cookie(newProductService.clearErrorCookie());
        }

        return responseBuilder.build();
    }

    @POST
    public Object post(@Valid @BeanParam final NewProductForm form) {
        final var userId = userIdentity.getUserId();
        cacheService.putFormDraft(userId, FormType.NEW_PRODUCT, form, Duration.ofHours(1));

        final var errors = new ArrayList<NewProductError>();

        if (form.getTitle() == null || form.getTitle().trim().isEmpty()) {
            errors.add(NewProductError.TITLE_REQUIRED);
        }

        final var energy = newProductService.parseEnergy(form, errors);
        final var carbs = newProductService.parseCarbs(form, errors);
        final var proteins = newProductService.parseProteins(form, errors);
        final var fats = newProductService.parseFats(form, errors);

        if (!errors.isEmpty()) {
            final var redirectUri = UriBuilder.fromPath("/kcal/add-product/new-product")
                    .queryParam("date", form.getDate())
                    .queryParam("meal", form.getMeal())
                    .build();
            final var cookie = newProductService.encodeErrorCookie(errors);
            return Response.seeOther(redirectUri)
                    .cookie(cookie)
                    .build();
        }

        final var newProduct = new NewProduct();
        newProduct.title = form.getTitle().trim();
        newProduct.energy = energy;
        newProduct.base = form.getBase();
        newProduct.brand = form.getBrand() != null ? form.getBrand().trim() : null;
        newProduct.carbs = carbs;
        newProduct.proteins = proteins;
        newProduct.fats = fats;

        final var product = productService.createNewProduct(newProduct, userId);

        cacheService.deleteFormDraft(userId, FormType.NEW_PRODUCT);

        final var redirectUrl = "/kcal/add-product/new-record?date=%s&meal=%s&productId=%d"
                .formatted(form.getDate(), form.getMeal(), product.getId());
        return Response.seeOther(URI.create(redirectUrl)).build();
    }
}
