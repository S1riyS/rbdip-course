package com.rbdip.bookstore.order;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query(
            "SELECT DISTINCT o FROM Order o "
                    + "JOIN FETCH o.customer "
                    + "LEFT JOIN FETCH o.items item "
                    + "LEFT JOIN FETCH item.product")
    List<Order> findAllListedWithCustomerAndItems();
}