package app.starters.kcal.page.changeGoal;

import app.starters.kcal.page.PageData;

import java.time.LocalDate;
import java.util.List;

public class ChangeGoalData extends PageData {

    public LocalDate date;
    public String goalValue;
    public List<ChangeGoalError> errors;
}
