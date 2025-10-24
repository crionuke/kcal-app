package app.starters.kcal.service;

import app.starters.schema.kcal.product.EnergyBase;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
public class EnergyCalculationServiceTest {

    @Inject
    EnergyCalculationService energyCalculationService;

    @Test
    void calculateEnergyWithTotalBase() {
        final var quantity = new BigDecimal("2");
        final var energy = new BigDecimal("150");
        final var result = energyCalculationService.calculateEnergy(quantity, energy, EnergyBase.TOTAL);
        assertEquals(new BigDecimal("300"), result);
    }

    @Test
    void calculateEnergyWithPer100GBase() {
        final var quantity = new BigDecimal("200");
        final var energy = new BigDecimal("100");
        final var result = energyCalculationService.calculateEnergy(quantity, energy, EnergyBase.PER_100G);
        assertEquals(new BigDecimal("200.0000"), result);
    }

    @Test
    void calculateEnergyWithPer100MLBase() {
        final var quantity = new BigDecimal("250");
        final var energy = new BigDecimal("80");
        final var result = energyCalculationService.calculateEnergy(quantity, energy, EnergyBase.PER_100ML);
        assertEquals(new BigDecimal("200.0000"), result);
    }

    @Test
    void calculateEnergyWithNullQuantity() {
        final var energy = new BigDecimal("100");
        final var result = energyCalculationService.calculateEnergy(null, energy, EnergyBase.TOTAL);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void calculateEnergyWithNullEnergy() {
        final var quantity = new BigDecimal("200");
        final var result = energyCalculationService.calculateEnergy(quantity, null, EnergyBase.TOTAL);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void calculateEnergyWithDecimalValues() {
        final var quantity = new BigDecimal("150.5");
        final var energy = new BigDecimal("95.3");
        final var result = energyCalculationService.calculateEnergy(quantity, energy, EnergyBase.PER_100G);
        assertEquals(new BigDecimal("143.4265"), result);
    }

    @Test
    void calculateMacroWithTotalBase() {
        final var quantity = new BigDecimal("3");
        final var macroValue = new BigDecimal("25");
        final var result = energyCalculationService.calculateMacro(quantity, macroValue, EnergyBase.TOTAL);
        assertEquals(new BigDecimal("75"), result);
    }

    @Test
    void calculateMacroWithPer100GBase() {
        final var quantity = new BigDecimal("150");
        final var macroValue = new BigDecimal("20");
        final var result = energyCalculationService.calculateMacro(quantity, macroValue, EnergyBase.PER_100G);
        assertEquals(new BigDecimal("30.0000"), result);
    }

    @Test
    void calculateMacroWithPer100MLBase() {
        final var quantity = new BigDecimal("300");
        final var macroValue = new BigDecimal("15");
        final var result = energyCalculationService.calculateMacro(quantity, macroValue, EnergyBase.PER_100ML);
        assertEquals(new BigDecimal("45.0000"), result);
    }

    @Test
    void calculateMacroWithNullQuantity() {
        final var macroValue = new BigDecimal("20");
        final var result = energyCalculationService.calculateMacro(null, macroValue, EnergyBase.TOTAL);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void calculateMacroWithNullMacroValue() {
        final var quantity = new BigDecimal("150");
        final var result = energyCalculationService.calculateMacro(quantity, null, EnergyBase.TOTAL);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void calculateMacroWithDecimalValues() {
        final var quantity = new BigDecimal("175.25");
        final var macroValue = new BigDecimal("12.8");
        final var result = energyCalculationService.calculateMacro(quantity, macroValue, EnergyBase.PER_100G);
        assertEquals(new BigDecimal("22.4320"), result);
    }
}
