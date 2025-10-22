package app.starters.kcal.page.newRecord;

import app.starters.schema.kcal.record.MealType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.FormParam;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class NewRecordForm {

    @NotNull
    @FormParam("date")
    private LocalDate date;

    @NotNull
    @FormParam("meal")
    private MealType meal;

    @NotNull
    @FormParam("productId")
    private Long productId;

    @NotNull
    @Positive
    @FormParam("quantity")
    private BigDecimal quantity;
}
