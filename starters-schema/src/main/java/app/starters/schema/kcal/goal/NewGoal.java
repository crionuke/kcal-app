package app.starters.schema.kcal.goal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewGoal {

    @NotNull
    public LocalDate dayDate;

    @NotNull
    @DecimalMin("0")
    public BigDecimal goalValue;
}
