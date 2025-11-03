package app.starters.schema.kcal.record;

import jakarta.validation.constraints.NotBlank;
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
public class NewInstantRecord {

    @NotNull
    public LocalDate dayDate;

    @NotNull
    public MealType mealType;

    @NotBlank
    public String title;

    @Positive
    public BigDecimal energy;
}
