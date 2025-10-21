package app.starters.schema.kcal.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {

    public Long id;
    public OffsetDateTime createdAt;
    public String createdBy;
    public OffsetDateTime updatedAt;
    public Boolean deleted;
    public String title;
    public String brand;
    public BigDecimal energy;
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
