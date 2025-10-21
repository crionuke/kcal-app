package app.starters.kcal.page.newProduct;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.product.ServingUnit;
import app.starters.schema.kcal.product.VolumeUnit;
import app.starters.schema.kcal.product.WeightUnit;

import java.time.LocalDate;
import java.util.List;

public class NewProductData extends PageData {

    public LocalDate date;
    public List<WeightUnit> weightUnits;
    public List<ServingUnit> servingUnits;
    public List<VolumeUnit> volumeUnits;
}
