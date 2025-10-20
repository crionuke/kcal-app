package app.starters.kcal.page.newProduct;

import app.starters.schema.kcal.product.BaseType;
import app.starters.schema.kcal.product.Unit;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.FormParam;
import lombok.Data;

import java.time.LocalDate;

@Data
public class NewProductForm {
    @NotNull
    @FormParam("date")
    private LocalDate date;

    @NotBlank
    @FormParam("title")
    private String title;

    @NotNull
    @Min(0)
    @FormParam("energy")
    private Integer energy;

    @NotNull
    @FormParam("base")
    private BaseType base;

    @FormParam("brand")
    private String brand;

    @NotNull
    @Min(0)
    @FormParam("amount")
    private Double amount;

    @NotNull
    @FormParam("unit")
    private Unit unit;

    @Min(1)
    @FormParam("servings")
    private Integer servings;

    @Min(0)
    @FormParam("carbs")
    private Double carbs;

    @Min(0)
    @FormParam("protein")
    private Double protein;

    @Min(0)
    @FormParam("fats")
    private Double fats;
}
