package app.starters.schema.kcal.product;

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

    @NotNull
    public EnergyBase base;

    public String brand;

    @DecimalMin("0")
    public BigDecimal carbs;

    @DecimalMin("0")
    public BigDecimal proteins;

    @DecimalMin("0")
    public BigDecimal fats;

    public ProductIcon icon;
}
