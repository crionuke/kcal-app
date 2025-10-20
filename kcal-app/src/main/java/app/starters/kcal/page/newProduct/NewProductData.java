package app.starters.kcal.page.newProduct;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.product.BaseType;
import app.starters.schema.kcal.product.Unit;

import java.time.LocalDate;
import java.util.List;

public class NewProductData extends PageData {

    public LocalDate date;
    public List<BaseType> baseTypes;
    public List<Unit> units;
}
