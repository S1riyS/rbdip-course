package com.rbdip.bookstore.order;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class OrderPersistence {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    OrderPersistence(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    Order save(CreateOrderRequest request, List<OrderLineItemResolver.ResolvedLine> lines) {
        Order order = new Order(
                request.customerFullName(), request.customerAddress(), request.customerPhone(), "new");
        order = orderRepository.save(order);
        for (OrderLineItemResolver.ResolvedLine line : lines) {
            orderItemRepository.save(new OrderItem(
                    order.getId(),
                    line.product().getName(),
                    line.product().getPrice(),
                    line.quantity()));
        }
        return order;
    }
}