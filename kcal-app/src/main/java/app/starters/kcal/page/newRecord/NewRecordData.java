package app.starters.kcal.page.newRecord;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.record.MealType;

import java.time.LocalDate;
import java.util.List;

public class NewRecordData extends PageData {

    public String product;
    public LocalDate date;
    public MealType meal;
    public String quantity;
    public Long productId;
    public List<NewRecordError> errors;
}
