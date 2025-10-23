package app.starters.kcal.page.searchProducts;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.record.MealType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class SearchProductsData extends PageData {

    public LocalDate date;
    public MealType meal;
    public String phrase;
    public List<ProductData> products;

    public static class ProductData {
        public Long id;
        public String title;
        public String brand;
        public BigDecimal energy;
        public EnergyBase base;
    }
}
