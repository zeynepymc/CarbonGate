package com.carbongate.calculation.engine;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmissionCalculatorTest {

    private final EmissionCalculator calculator = new EmissionCalculator();

    private static BigDecimal bd(String v) {
        return new BigDecimal(v);
    }

    /**
     * Reference example: EAF steel batch, 1000 t of rebar.
     * <ul>
     *   <li>Natural gas: 100 t × 48 GJ/t × 0.0561 tCO2/GJ = 269.28 t</li>
     *   <li>Graphite electrodes (mass balance): 2 t × 0.98 × 44/12 = 7.186667 t</li>
     *   <li>Limestone: 20 t × 0.44 tCO2/t = 8.8 t</li>
     *   <li>Electricity: 450 MWh × 0.45 tCO2/MWh = 202.5 t</li>
     *   <li>Pig iron precursor: 100 t × (1.9 direct, 0.1 indirect)</li>
     * </ul>
     * Direct = 285.266667 + 190 = 475.266667 → 0.4753 t/t; indirect = 212.5 → 0.2125 t/t.
     */
    private static CalculationInput eafSteel(ProductCategory category) {
        return new CalculationInput(
                category,
                bd("1000"),
                List.of(
                        CombustionStream.of("Natural gas", bd("100"), bd("48"), bd("0.0561")),
                        new MassBalanceStream("Graphite electrodes", bd("2"), bd("0.98"),
                                MassBalanceStream.Direction.INPUT),
                        ProcessStream.of("Limestone", bd("20"), bd("0.44"))),
                new ElectricityInput(bd("450"), bd("0.45")),
                List.of(new PrecursorInput("Pig iron", bd("100"), bd("1.9"), bd("0.1"))));
    }

    @Test
    @DisplayName("EAF steel reference example: direct, indirect and precursor emissions")
    void eafSteelReferenceExample() {
        EmissionResult r = calculator.calculate(eafSteel(ProductCategory.IRON_AND_STEEL));

        assertThat(r.directEmissions()).isEqualByComparingTo("285.267");
        assertThat(r.indirectEmissions()).isEqualByComparingTo("202.500");
        assertThat(r.precursorDirectEmissions()).isEqualByComparingTo("190.000");
        assertThat(r.precursorIndirectEmissions()).isEqualByComparingTo("10.000");
        assertThat(r.specificDirect()).isEqualByComparingTo("0.4753");
        assertThat(r.specificIndirect()).isEqualByComparingTo("0.2125");
        assertThat(r.specificTotal()).isEqualByComparingTo("0.6878");
        assertThat(r.streams()).extracting(EmissionResult.StreamEmission::type)
                .containsExactly("COMBUSTION", "MASS_BALANCE", "PROCESS");
        assertThat(r.streams().get(1).emissions()).isEqualByComparingTo("7.187");
    }

    @Test
    @DisplayName("Steel: only direct emissions are CBAM-relevant")
    void steelExcludesIndirect() {
        EmissionResult r = calculator.calculate(eafSteel(ProductCategory.IRON_AND_STEEL));

        assertThat(r.specificCbamRelevant()).isEqualByComparingTo("0.4753");
        assertThat(r.embeddedCbamRelevant()).isEqualByComparingTo("475.267");
    }

    @Test
    @DisplayName("Cement: indirect emissions are CBAM-relevant too")
    void cementIncludesIndirect() {
        EmissionResult r = calculator.calculate(eafSteel(ProductCategory.CEMENT));

        assertThat(r.specificCbamRelevant()).isEqualByComparingTo("0.6878");
        assertThat(r.embeddedCbamRelevant()).isEqualByComparingTo("687.767");
    }

    @Test
    @DisplayName("Combustion applies oxidation factor and biomass fraction")
    void combustionOxidationAndBiomass() {
        var s = new CombustionStream("Coal", bd("10"), bd("25"), bd("0.1"), bd("0.99"), bd("0.2"));
        // 10 × 25 × 0.1 × 0.99 × 0.8 = 19.8
        assertThat(s.emissions()).isEqualByComparingTo("19.8");
    }

    @Test
    @DisplayName("Mass-balance outputs reduce direct emissions")
    void massBalanceOutputs() {
        var input = new CalculationInput(
                ProductCategory.IRON_AND_STEEL,
                bd("10"),
                List.of(
                        new MassBalanceStream("Electrodes", bd("2"), bd("0.98"), MassBalanceStream.Direction.INPUT),
                        new MassBalanceStream("Slag", bd("1"), bd("0.5"), MassBalanceStream.Direction.OUTPUT)),
                null,
                null);

        EmissionResult r = calculator.calculate(input);

        // 7.186667 − 1.833333 = 5.353333
        assertThat(r.directEmissions()).isEqualByComparingTo("5.353");
        assertThat(r.specificDirect()).isEqualByComparingTo("0.5353");
        assertThat(r.indirectEmissions()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("Negative attributed direct emissions are rejected")
    void negativeDirectRejected() {
        var input = new CalculationInput(
                ProductCategory.IRON_AND_STEEL,
                bd("10"),
                List.of(new MassBalanceStream("Steel", bd("10"), bd("0.01"), MassBalanceStream.Direction.OUTPUT)),
                null,
                null);

        assertThatThrownBy(() -> calculator.calculate(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");
    }

    @Test
    @DisplayName("Invalid inputs are rejected")
    void invalidInputs() {
        assertThatThrownBy(() -> new CalculationInput(ProductCategory.ALUMINIUM, BigDecimal.ZERO, null, null, null))
                .hasMessageContaining("producedTonnes");
        assertThatThrownBy(() -> new CombustionStream("Gas", bd("1"), bd("1"), bd("1"), bd("1.1"), null))
                .hasMessageContaining("oxidationFactor");
        assertThatThrownBy(() -> ProcessStream.of("Lime", bd("-1"), bd("0.4")))
                .hasMessageContaining("activityData");
    }
}
