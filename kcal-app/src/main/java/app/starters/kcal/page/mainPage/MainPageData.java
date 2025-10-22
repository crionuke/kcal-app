package app.starters.kcal.page.mainPage;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.record.MealType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class MainPageData extends PageData {

    public LocalDate prevDay;
    public LocalDate thisDay;
    public LocalDate nextDay;

    public List<MealData> meals;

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
        public BigDecimal total;
    }
}
