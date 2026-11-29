package com.rbdip.bookstore.order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PricingCalculator {

    private static final int BULK_QUANTITY_THRESHOLD = 10;
    private static final BigDecimal BULK_LINE_MULTIPLIER = new BigDecimal("0.95");
    private static final BigDecimal VIP_MULTIPLIER = new BigDecimal("0.9");
    private static final BigDecimal WHOLESALE_MULTIPLIER = new BigDecimal("0.85");
    private static final BigDecimal SAVE_20_MULTIPLIER = new BigDecimal("0.8");
    private static final BigDecimal HIGH_ORDER_THRESHOLD = new BigDecimal("1000");
    private static final BigDecimal HIGH_ORDER_MULTIPLIER = new BigDecimal("0.98");
    private static final String CUSTOMER_VIP = "vip";
    private static final String CUSTOMER_WHOLESALE = "wholesale";
    private static final String COUPON_SAVE10 = "SAVE10";
    private static final String COUPON_SAVE20 = "SAVE20PERCENT";

    public record LineItem(BigDecimal price, int quantity) {
    }

    public BigDecimal calculateOrderTotal(List<LineItem> items, String customerType, String couponCode) {
        BigDecimal total = sumLineItems(items);
        total = applyCustomerTypeDiscount(total, customerType);
        total = applyCoupon(total, couponCode);
        total = enforceMinimum(total);
        total = applyHighOrderDiscount(total);
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal sumLineItems(List<LineItem> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (LineItem item : items) {
            BigDecimal linePrice = item.price().multiply(BigDecimal.valueOf(item.quantity()));
            if (item.quantity() > BULK_QUANTITY_THRESHOLD) {
                linePrice = linePrice.multiply(BULK_LINE_MULTIPLIER);
            }
            total = total.add(linePrice);
        }
        return total;
    }

    private BigDecimal applyCustomerTypeDiscount(BigDecimal total, String customerType) {
        if (CUSTOMER_VIP.equals(customerType)) {
            return total.multiply(VIP_MULTIPLIER);
        }
        if (CUSTOMER_WHOLESALE.equals(customerType)) {
            return total.multiply(WHOLESALE_MULTIPLIER);
        }
        return total;
    }

    private BigDecimal applyCoupon(BigDecimal total, String couponCode) {
        if (COUPON_SAVE10.equals(couponCode)) {
            return total.subtract(BigDecimal.TEN);
        }
        if (COUPON_SAVE20.equals(couponCode)) {
            return total.multiply(SAVE_20_MULTIPLIER);
        }
        return total;
    }

    private BigDecimal enforceMinimum(BigDecimal total) {
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return total;
    }

    private BigDecimal applyHighOrderDiscount(BigDecimal total) {
        if (total.compareTo(HIGH_ORDER_THRESHOLD) > 0) {
            return total.multiply(HIGH_ORDER_MULTIPLIER);
        }
        return total;
    }
}