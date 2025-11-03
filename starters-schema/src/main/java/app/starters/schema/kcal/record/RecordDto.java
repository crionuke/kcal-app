package app.starters.schema.kcal.record;

import app.starters.schema.kcal.product.ProductDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecordDto {

    public Long id;
    public OffsetDateTime createdAt;
    public String createdBy;
    public OffsetDateTime updatedAt;
    public Boolean deleted;
    public LocalDate dayDate;
    public MealType mealType;
    public String title;
    public ProductDto product;
    public BigDecimal quantity;
    public BigDecimal energy;
}
