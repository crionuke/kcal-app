package app.starters.kcal.page.mainPage;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.product.ProductIcon;
import app.starters.schema.kcal.record.MealType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class MainData extends PageData {

    public LocalDate prevDay;
    public LocalDate thisDay;
    public LocalDate nextDay;
    public boolean isToday;

    public BigDecimal dailyGoal;

    public List<MealData> meals;
    public StatsData stats;

    public static class MealData {
        public MealType type;
        public List<RecordData> records;
        public BigDecimal subtotal;
    }

    public static class RecordData {
        public Long id;
        public String product;
        public String brand;
        public BigDecimal quantity;
        public BigDecimal energy;
        public EnergyBase base;
        public BigDecimal total;
        public ProductIcon icon;
    }

    public static class StatsData {
        public BigDecimal consumed;
        public BigDecimal dailyGoal;
        public BigDecimal remaining;
        public BigDecimal remainingPercent;
        public BigDecimal carbsGrams;
        public BigDecimal carbsPercent;
        public BigDecimal proteinGrams;
        public BigDecimal proteinPercent;
        public BigDecimal fatGrams;
        public BigDecimal fatPercent;
    }
}
