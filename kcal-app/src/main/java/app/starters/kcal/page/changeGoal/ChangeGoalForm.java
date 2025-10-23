package app.starters.kcal.page.changeGoal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.FormParam;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ChangeGoalForm {

    @NotNull
    @FormParam("date")
    private LocalDate date;

    @NotNull
    @DecimalMin("0.01")
    @FormParam("goalValue")
    private BigDecimal goalValue;
}
