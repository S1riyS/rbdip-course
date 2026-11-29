package com.rbdip.bookstore.order;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Характеризационные тесты для веток скидок и граничных случаев {@link PricingCalculator}
 * (задание ЛР2). Эталонный тест покрывает только базовый сценарий.
 */
class PricingCalculatorCharacterizationTest {

    private final PricingCalculator calculator = new PricingCalculator();

    @Test
    void appliesVipDiscount() {
        BigDecimal total = calculator.calculateOrderTotal(
                List.of(new PricingCalculator.LineItem(new BigDecimal("100.00"), 1)), "vip", null);
        assertThat(total).isEqualByComparingTo("90.00");
    }

    @Test
    void appliesWholesaleDiscount() {
        BigDecimal total = calculator.calculateOrderTotal(
                List.of(new PricingCalculator.LineItem(new BigDecimal("100.00"), 1)), "wholesale", null);
        assertThat(total).isEqualByComparingTo("85.00");
    }

    @Test
    void appliesSave10Coupon() {
        BigDecimal total = calculator.calculateOrderTotal(
                List.of(new PricingCalculator.LineItem(new BigDecimal("50.00"), 1)), "regular", "SAVE10");
        assertThat(total).isEqualByComparingTo("40.00");
    }

    @Test
    void appliesSave20PercentCoupon() {
        BigDecimal total = calculator.calculateOrderTotal(
                List.of(new PricingCalculator.LineItem(new BigDecimal("50.00"), 1)), "regular", "SAVE20PERCENT");
        assertThat(total).isEqualByComparingTo("40.00");
    }

    @Test
    void appliesBulkQuantityDiscount() {
        BigDecimal total = calculator.calculateOrderTotal(
                List.of(new PricingCalculator.LineItem(new BigDecimal("10.00"), 11)), "regular", null);
        assertThat(total).isEqualByComparingTo("104.50");
    }

    @Test
    void doesNotApplyBulkDiscountAtThreshold() {
        BigDecimal total = calculator.calculateOrderTotal(
                List.of(new PricingCalculator.LineItem(new BigDecimal("10.00"), 10)), "regular", null);
        assertThat(total).isEqualByComparingTo("100.00");
    }

    @Test
    void floorsNegativeTotalToZero() {
        BigDecimal total = calculator.calculateOrderTotal(
                List.of(new PricingCalculator.LineItem(new BigDecimal("5.00"), 1)), "regular", "SAVE10");
        assertThat(total).isEqualByComparingTo("0.00");
    }

    @Test
    void appliesHighOrderDiscount() {
        BigDecimal total = calculator.calculateOrderTotal(
                List.of(new PricingCalculator.LineItem(new BigDecimal("2000.00"), 1)), "regular", null);
        assertThat(total).isEqualByComparingTo("1960.00");
    }

    @Test
    void roundsToTwoDecimalPlaces() {
        BigDecimal total = calculator.calculateOrderTotal(
                List.of(new PricingCalculator.LineItem(new BigDecimal("10.00"), 3)), "vip", null);
        assertThat(total).isEqualByComparingTo("27.00");
    }
}