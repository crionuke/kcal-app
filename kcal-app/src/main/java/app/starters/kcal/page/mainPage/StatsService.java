package app.starters.kcal.page.mainPage;

import app.starters.kcal.record.Record;
import app.starters.kcal.service.EnergyCalculationService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.function.Function;

@ApplicationScoped
@AllArgsConstructor
public class StatsService {

    final EnergyCalculationService energyCalculationService;

    private static final BigDecimal CARBS_KCAL_PER_GRAM = new BigDecimal("4");
    private static final BigDecimal PROTEIN_KCAL_PER_GRAM = new BigDecimal("4");
    private static final BigDecimal FAT_KCAL_PER_GRAM = new BigDecimal("9");
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    public MainData.StatsData buildStats(final List<Record> records, final BigDecimal dailyGoal) {
        final var stats = new MainData.StatsData();
        stats.dailyGoal = dailyGoal;

        stats.consumed = calculateTotalEnergy(records);
        stats.remaining = dailyGoal.subtract(stats.consumed).max(BigDecimal.ZERO);
        stats.remainingPercent = calculatePercent(stats.remaining, dailyGoal);

        stats.carbsGrams = calculateTotalMacro(records, record -> record.getProduct().getCarbs());
        stats.proteinGrams = calculateTotalMacro(records, record -> record.getProduct().getProteins());
        stats.fatGrams = calculateTotalMacro(records, record -> record.getProduct().getFats());

        final var carbsKcal = stats.carbsGrams.multiply(CARBS_KCAL_PER_GRAM);
        final var proteinKcal = stats.proteinGrams.multiply(PROTEIN_KCAL_PER_GRAM);
        final var fatKcal = stats.fatGrams.multiply(FAT_KCAL_PER_GRAM);
        final var totalMacroKcal = carbsKcal.add(proteinKcal).add(fatKcal);

        if (totalMacroKcal.compareTo(BigDecimal.ZERO) > 0) {
            stats.carbsPercent = calculatePercent(carbsKcal, totalMacroKcal);
            stats.proteinPercent = calculatePercent(proteinKcal, totalMacroKcal);
            stats.fatPercent = calculatePercent(fatKcal, totalMacroKcal);
        } else {
            stats.carbsPercent = BigDecimal.ZERO;
            stats.proteinPercent = BigDecimal.ZERO;
            stats.fatPercent = BigDecimal.ZERO;
        }

        return stats;
    }

    private BigDecimal calculateTotalEnergy(final List<Record> records) {
        return records.stream()
                .map(record -> {
                    if (record.getProduct() != null) {
                        final var product = record.getProduct();
                        return energyCalculationService.calculateEnergy(
                                record.getQuantity(),
                                product.getEnergy(),
                                product.getBase()
                        );
                    } else {
                        return record.getEnergy();
                    }
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalMacro(final List<Record> records,
                                           final Function<Record, BigDecimal> macroExtractor) {
        return records.stream()
                .filter(record -> record.getProduct() != null)
                .map(record -> {
                    final var product = record.getProduct();
                    return energyCalculationService.calculateMacro(
                            record.getQuantity(),
                            macroExtractor.apply(record),
                            product.getBase()
                    );
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculatePercent(final BigDecimal value, final BigDecimal total) {
        if (total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return value.divide(total, 4, RoundingMode.HALF_UP)
                .multiply(ONE_HUNDRED)
                .setScale(1, RoundingMode.HALF_UP);
    }
}
