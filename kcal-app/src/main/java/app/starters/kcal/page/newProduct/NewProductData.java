package app.starters.kcal.page.newProduct;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.product.ServingUnit;
import app.starters.schema.kcal.product.VolumeUnit;
import app.starters.schema.kcal.product.WeightUnit;
import app.starters.schema.kcal.record.MealType;

import java.time.LocalDate;
import java.util.List;

public class NewProductData extends PageData {

    public LocalDate date;
    public MealType mealType;
    public List<WeightUnit> weightUnits;
    public WeightUnit selectedWeightUnit;
    public List<ServingUnit> servingUnits;
    public ServingUnit selectedServingUnit;
    public List<VolumeUnit> volumeUnits;
    public VolumeUnit selectedVolumeUnit;
}
