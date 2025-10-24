package app.starters.kcal.page.editRecord;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.record.MealType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class EditRecordData extends PageData {

    public LocalDate date;
    public Long recordId;
    public String product;
    public MealType meal;
    public BigDecimal energy;
    public EnergyBase base;
    public String quantity;
    public List<EditRecordError> errors;
}
