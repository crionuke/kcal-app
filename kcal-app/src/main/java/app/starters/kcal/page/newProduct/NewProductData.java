package app.starters.kcal.page.newProduct;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.record.MealType;

import java.time.LocalDate;
import java.util.List;

public class NewProductData extends PageData {

    public LocalDate date;
    public MealType meal;
    public String title;
    public String energy;
    public List<EnergyBase> energyBases;
    public EnergyBase selectedEnergyBase;
    public String brand;
    public String carbs;
    public String proteins;
    public String fats;
    public List<NewProductError> errors;
}
