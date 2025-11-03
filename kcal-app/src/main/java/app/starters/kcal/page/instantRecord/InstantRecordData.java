package app.starters.kcal.page.instantRecord;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.record.MealType;

import java.time.LocalDate;
import java.util.List;

public class InstantRecordData extends PageData {

    public LocalDate date;
    public MealType meal;
    public String title;
    public String energy;
    public List<InstantRecordError> errors;
}
