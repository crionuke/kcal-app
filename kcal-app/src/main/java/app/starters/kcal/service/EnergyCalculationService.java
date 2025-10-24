package app.starters.kcal.service;

import app.starters.schema.kcal.product.EnergyBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.math.RoundingMode;

@ApplicationScoped
public class EnergyCalculationService {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    public BigDecimal calculateEnergy(final BigDecimal quantity, final BigDecimal energy, final EnergyBase base) {
        if (quantity == null || energy == null) {
            return BigDecimal.ZERO;
        }

        final var result = quantity.multiply(energy);

        return switch (base) {
            case PER_100G, PER_100ML -> result.divide(ONE_HUNDRED, 4, RoundingMode.HALF_UP);
            case TOTAL -> result;
        };
    }

    public BigDecimal calculateMacro(final BigDecimal quantity, final BigDecimal macroValue, final EnergyBase base) {
        if (quantity == null || macroValue == null) {
            return BigDecimal.ZERO;
        }

        final var result = quantity.multiply(macroValue);

        return switch (base) {
            case PER_100G, PER_100ML -> result.divide(ONE_HUNDRED, 4, RoundingMode.HALF_UP);
            case TOTAL -> result;
        };
    }
}
