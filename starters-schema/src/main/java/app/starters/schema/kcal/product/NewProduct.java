package app.starters.schema.kcal.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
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

    @DecimalMin(value = "0", inclusive = false)
    public BigDecimal weight;

    public WeightUnit weightUnit;

    @Min(1)
    public Integer servings;

    public ServingUnit servingUnit;

    @DecimalMin(value = "0", inclusive = false)
    public BigDecimal volume;

    public VolumeUnit volumeUnit;

    @DecimalMin("0")
    public BigDecimal carbs;

    @DecimalMin("0")
    public BigDecimal proteins;

    @DecimalMin("0")
    public BigDecimal fats;
}
