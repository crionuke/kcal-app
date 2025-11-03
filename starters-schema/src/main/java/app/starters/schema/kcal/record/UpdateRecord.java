package app.starters.schema.kcal.record;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRecord {

    @Positive
    public BigDecimal quantity;

    @Positive
    public BigDecimal energy;
}
