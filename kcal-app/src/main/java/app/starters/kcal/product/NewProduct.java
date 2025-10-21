package app.starters.kcal.product;

import app.starters.schema.kcal.product.ServingUnit;
import app.starters.schema.kcal.product.VolumeUnit;
import app.starters.schema.kcal.product.WeightUnit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewProduct {

    @NotBlank
    public String title;

    @NotNull
    @DecimalMin("0")
    public BigDecimal energy;

    public String brand;
    public BigDecimal weight;
    public WeightUnit weightUnit;
    public Integer servings;
    public ServingUnit servingUnit;
    public BigDecimal volume;
    public VolumeUnit volumeUnit;
    public BigDecimal carbs;
    public BigDecimal proteins;
    public BigDecimal fats;
}
