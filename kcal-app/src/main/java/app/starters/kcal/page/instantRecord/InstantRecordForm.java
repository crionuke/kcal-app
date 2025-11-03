package app.starters.kcal.page.instantRecord;

import app.starters.schema.kcal.record.MealType;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.FormParam;
import lombok.Data;

import java.time.LocalDate;

@Data
public class InstantRecordForm {

    @FormParam("date")
    @NotNull
    private LocalDate date;

    @FormParam("meal")
    @NotNull
    private MealType meal;

    @FormParam("title")
    private String title;

    @FormParam("energy")
    private String energy;
}
