package com.rbdip.bookstore.order;

import com.rbdip.bookstore.product.Product;
import com.rbdip.bookstore.product.ProductRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class OrderLineItemResolver {

    record ResolvedLine(Product product, int quantity, PricingCalculator.LineItem pricingLine) {
    }

    private final ProductRepository productRepository;

    OrderLineItemResolver(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    List<ResolvedLine> resolve(CreateOrderRequest request) {
        List<ResolvedLine> lines = new ArrayList<>();
        for (CreateOrderRequest.Item raw : request.items()) {
            Product product = productRepository.findById(raw.productId())
                    .orElseThrow(() -> new IllegalArgumentException("product " + raw.productId() + " not found"));
            int quantity = raw.quantity() == null ? 1 : raw.quantity();
            if (quantity <= 0) {
                throw new IllegalArgumentException("quantity must be positive");
            }
            PricingCalculator.LineItem pricingLine = new PricingCalculator.LineItem(product.getPrice(), quantity);
            lines.add(new ResolvedLine(product, quantity, pricingLine));
        }
        return lines;
    }
}