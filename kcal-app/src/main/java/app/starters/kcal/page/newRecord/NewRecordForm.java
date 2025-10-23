package app.starters.kcal.page.newRecord;

import app.starters.schema.kcal.record.MealType;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.FormParam;
import lombok.Data;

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

    @FormParam("quantity")
    private String quantity;
}
