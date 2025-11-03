package app.starters.kcal.page.editRecord;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.record.MealType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class EditRecordData extends PageData {

    public Long recordId;
    public LocalDate date;
    public MealType meal;
    public boolean isInstant;
    public String title;
    public String energy;
    public EnergyBase base;
    public String quantity;
    public List<EditRecordError> errors;
}
