package app.starters.kcal.page.editRecord;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.record.MealType;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EditRecordData extends PageData {

    public Long recordId;
    public String product;
    public LocalDate date;
    public MealType meal;
    public BigDecimal quantity;
}
