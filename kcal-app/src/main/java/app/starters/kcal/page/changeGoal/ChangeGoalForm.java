package app.starters.kcal.page.changeGoal;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.FormParam;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ChangeGoalForm {

    @NotNull
    @FormParam("date")
    private LocalDate date;

    @FormParam("goalValue")
    private String goalValue;
}
