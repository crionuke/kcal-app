package app.starters.kcal.page.newProduct;

import app.starters.schema.kcal.product.ServingUnit;
import app.starters.schema.kcal.product.VolumeUnit;
import app.starters.schema.kcal.product.WeightUnit;
import app.starters.schema.kcal.record.MealType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.FormParam;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class NewProductForm {

    @NotNull
    @FormParam("date")
    private LocalDate date;

    @NotNull
    @FormParam("mealType")
    private MealType mealType;

    @NotBlank
    @FormParam("title")
    private String title;

    @NotNull
    @DecimalMin("0")
    @FormParam("energy")
    private BigDecimal energy;

    @FormParam("brand")
    private String brand;

    @DecimalMin(value = "0", inclusive = false)
    @FormParam("weight")
    private BigDecimal weight;

    @FormParam("weightUnit")
    private WeightUnit weightUnit;

    @Min(1)
    @FormParam("servings")
    private Integer servings;

    @FormParam("servingUnit")
    private ServingUnit servingUnit;

    @DecimalMin(value = "0", inclusive = false)
    @FormParam("volume")
    private BigDecimal volume;

    @FormParam("volumeUnit")
    private VolumeUnit volumeUnit;

    @DecimalMin("0")
    @FormParam("carbs")
    private BigDecimal carbs;

    @DecimalMin("0")
    @FormParam("proteins")
    private BigDecimal proteins;

    @DecimalMin("0")
    @FormParam("fats")
    private BigDecimal fats;
}
