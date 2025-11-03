package app.starters.schema.kcal.record;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewRecord {

    @Positive
    public BigDecimal quantity;

    public String title;

    @Positive
    public BigDecimal energy;

    @NotNull
    public LocalDate dayDate;

    @NotNull
    public MealType mealType;
}
