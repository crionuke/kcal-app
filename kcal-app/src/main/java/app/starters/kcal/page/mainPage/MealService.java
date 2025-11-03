package app.starters.kcal.page.mainPage;

import app.starters.kcal.record.Record;
import app.starters.kcal.service.EnergyCalculationService;
import app.starters.kcal.service.IconService;
import app.starters.schema.kcal.product.EnergyBase;
import app.starters.schema.kcal.record.MealType;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
@AllArgsConstructor
public class MealService {

    final EnergyCalculationService energyCalculationService;
    final IconService iconService;

    public List<MainData.MealData> buildMealList(final List<Record> records) {
        final var recordsByMealType = records.stream()
                .collect(Collectors.groupingBy(Record::getMealType));

        final var mealSections = new ArrayList<MainData.MealData>();
        for (final var mealType : MealType.values()) {
            final var mealRecords = recordsByMealType.getOrDefault(mealType, List.of());
            final var mealSection = buildMeal(mealType, mealRecords);
            mealSections.add(mealSection);
        }

        return mealSections;
    }

    MainData.MealData buildMeal(final MealType type, final List<Record> records) {
        final var mealSection = new MainData.MealData();
        mealSection.type = type;
        mealSection.records = records.stream()
                .map(this::buildMealRecord)
                .toList();
        mealSection.subtotal = mealSection.records.stream()
                .map(record -> record.total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return mealSection;
    }

    MainData.RecordData buildMealRecord(final Record record) {
        final var mealRecord = new MainData.RecordData();
        mealRecord.id = record.getId();

        final var product = record.getProduct();
        if (product != null) {
            mealRecord.title = product.getTitle();
            mealRecord.brand = product.getBrand();
            mealRecord.quantity = record.getQuantity();
            mealRecord.energy = product.getEnergy();
            mealRecord.base = product.getBase();
            mealRecord.total = energyCalculationService.calculateEnergy(
                    mealRecord.quantity,
                    product.getEnergy(),
                    product.getBase()
            );
            mealRecord.icon = product.getIcon();
        } else {
            mealRecord.title = record.getTitle();
            mealRecord.brand = null;
            mealRecord.quantity = BigDecimal.ONE;
            mealRecord.energy = record.getEnergy();
            mealRecord.base = EnergyBase.TOTAL;
            mealRecord.total = record.getEnergy();
            mealRecord.icon = iconService.getRandomIcon();
        }

        return mealRecord;
    }
}
