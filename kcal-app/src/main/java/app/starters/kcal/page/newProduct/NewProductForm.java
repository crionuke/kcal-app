package app.starters.kcal.page.newProduct;

import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.record.MealType;
import jakarta.validation.constraints.DecimalMin;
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
    @FormParam("meal")
    private MealType meal;

    @NotBlank
    @FormParam("title")
    private String title;

    @NotNull
    @DecimalMin("0")
    @FormParam("energy")
    private BigDecimal energy;

    @NotNull
    @FormParam("base")
    private EnergyBase base;

    @FormParam("brand")
    private String brand;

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
