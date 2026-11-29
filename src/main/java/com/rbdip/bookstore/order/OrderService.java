package com.rbdip.bookstore.order;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRequestValidator validator;
    private final OrderLineItemResolver lineItemResolver;
    private final OrderPersistence persistence;
    private final OrderConfirmationNotifier confirmationNotifier;
    private final PricingCalculator pricingCalculator;

    public OrderService(
            OrderRequestValidator validator,
            OrderLineItemResolver lineItemResolver,
            OrderPersistence persistence,
            OrderConfirmationNotifier confirmationNotifier,
            PricingCalculator pricingCalculator) {
        this.validator = validator;
        this.lineItemResolver = lineItemResolver;
        this.persistence = persistence;
        this.confirmationNotifier = confirmationNotifier;
        this.pricingCalculator = pricingCalculator;
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        validator.validate(request);
        List<OrderLineItemResolver.ResolvedLine> lines = lineItemResolver.resolve(request);
        List<PricingCalculator.LineItem> pricingLines =
                lines.stream().map(OrderLineItemResolver.ResolvedLine::pricingLine).toList();
        String customerType = request.customerType() == null ? "regular" : request.customerType();
        BigDecimal total = pricingCalculator.calculateOrderTotal(pricingLines, customerType, request.couponCode());
        Order order = persistence.save(request, lines);
        confirmationNotifier.send(request.customerFullName(), order.getId(), total);
        return order;
    }
}