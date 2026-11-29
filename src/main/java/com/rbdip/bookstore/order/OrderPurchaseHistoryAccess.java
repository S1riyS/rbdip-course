package com.rbdip.bookstore.order;

import com.rbdip.bookstore.review.PurchaseHistoryAccess;
import org.springframework.stereotype.Service;

@Service
public class OrderPurchaseHistoryAccess implements PurchaseHistoryAccess {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderPurchaseHistoryAccess(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    public boolean hasRecordedPurchases() {
        return orderRepository.count() > 0 && orderItemRepository.count() > 0;
    }
}