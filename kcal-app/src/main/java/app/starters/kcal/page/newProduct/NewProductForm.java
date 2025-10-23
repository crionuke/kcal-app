package app.starters.kcal.page.newProduct;

import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.record.MealType;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.FormParam;
import lombok.Data;

import java.time.LocalDate;

@Data
public class NewProductForm {

    @NotNull
    @FormParam("date")
    private LocalDate date;

    @NotNull
    @FormParam("meal")
    private MealType meal;

    @FormParam("title")
    private String title;

    @FormParam("energy")
    private String energy;

    @NotNull
    @FormParam("base")
    private EnergyBase base;

    @FormParam("brand")
    private String brand;

    @FormParam("carbs")
    private String carbs;

    @FormParam("proteins")
    private String proteins;

    @FormParam("fats")
    private String fats;
}
