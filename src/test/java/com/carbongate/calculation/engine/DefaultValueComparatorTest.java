package com.carbongate.calculation.engine;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultValueComparatorTest {

    private final DefaultValueComparator comparator = new DefaultValueComparator();

    @Test
    void actualBelowMarkedUpDefaultSavesCertificates() {
        var r = comparator.compare(
                new BigDecimal("0.4753"), new BigDecimal("1.20"), new BigDecimal("0.10"),
                new BigDecimal("1000"), new BigDecimal("80"));

        assertThat(r.markedUpDefaultSpecific()).isEqualByComparingTo("1.32");
        assertThat(r.actualEmbedded()).isEqualByComparingTo("475.3");
        assertThat(r.defaultEmbedded()).isEqualByComparingTo("1320");
        assertThat(r.certificatesSaved()).isEqualByComparingTo("844.7");
        assertThat(r.savedPercent()).isEqualByComparingTo("63.99");
        assertThat(r.estimatedSavingEur()).isEqualByComparingTo("67576.00");
        assertThat(r.recommendedBasis()).isEqualTo(DefaultValueComparator.Basis.ACTUAL);
    }

    @Test
    void actualAboveDefaultRecommendsDefaultAndNoSaving() {
        var r = comparator.compare(
                new BigDecimal("1.5"), new BigDecimal("1.20"), new BigDecimal("0.10"),
                new BigDecimal("100"), null);

        assertThat(r.certificatesSaved()).isEqualByComparingTo("0");
        assertThat(r.savedPercent()).isEqualByComparingTo("0");
        assertThat(r.estimatedSavingEur()).isNull();
        assertThat(r.recommendedBasis()).isEqualTo(DefaultValueComparator.Basis.DEFAULT);
    }

    @Test
    void markupGrowsWithYear() {
        var r2026 = comparator.compare(BigDecimal.ONE, BigDecimal.ONE, new BigDecimal("0.10"), BigDecimal.TEN, null);
        var r2028 = comparator.compare(BigDecimal.ONE, BigDecimal.ONE, new BigDecimal("0.30"), BigDecimal.TEN, null);

        assertThat(r2026.certificatesSaved()).isEqualByComparingTo("1");
        assertThat(r2028.certificatesSaved()).isEqualByComparingTo("3");
    }
}
