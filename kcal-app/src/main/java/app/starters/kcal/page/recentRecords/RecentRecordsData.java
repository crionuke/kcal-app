package app.starters.kcal.page.recentRecords;

import app.starters.kcal.page.PageData;
import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.record.MealType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class RecentRecordsData extends PageData {

    public LocalDate date;
    public MealType meal;
    public List<RecordData> records;

    public static class RecordData {
        public Long id;
        public String product;
        public String brand;
        public BigDecimal quantity;
        public BigDecimal energy;
        public EnergyBase base;
        public BigDecimal total;
        public LocalDate dayDate;
        public MealType mealType;
    }
}
