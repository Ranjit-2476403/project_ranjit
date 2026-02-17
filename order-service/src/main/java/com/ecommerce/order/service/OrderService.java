package com.ecommerce.order.service;

import com.ecommerce.order.client.ProductServiceClient;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderItemResponse;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.exception.OrderNotFoundException;
import com.ecommerce.order.exception.OrderProcessingException;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.model.OrderItem;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Service layer for managing Order operations.
 * Handles business logic for order processing and fulfillment.
 *
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final BigDecimal TAX_RATE = new BigDecimal("0.10");
    private static final BigDecimal SHIPPING_COST = new BigDecimal("5.99");

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;

    /**
     * Creates a new order from the request.
     *
     * @param request the create order request
     * @return the created order response
     * @throws IllegalArgumentException    if request is null
     * @throws OrderProcessingException if order processing fails
     */
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Objects.requireNonNull(request, "Create order request must not be null");
        log.info("Creating new order for user: {}", request.getUserId());

        try {
            validateOrderRequest(request);

            var order = buildOrderFromRequest(request);
            processOrderItems(order, request.getItems());
            calculateOrderTotals(order);

            reduceProductStock(order);

            var savedOrder = orderRepository.save(order);
            log.info("Successfully created order with number: {}", savedOrder.getOrderNumber());
            return mapToResponse(savedOrder);

        } catch (OrderProcessingException e) {
            log.error("Order processing failed for user: {}", request.getUserId());
            throw e;
        } catch (Exception e) {
            log.error("Error creating order for user: {}", request.getUserId(), e);
            throw new OrderProcessingException("Failed to create order", e);
        }
    }

    /**
     * Retrieves an order by its ID.
     *
     * @param id the order ID
     * @return the order response
     * @throws IllegalArgumentException if id is null
     * @throws OrderNotFoundException   if order not found
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Objects.requireNonNull(id, "Order ID must not be null");
        log.info("Retrieving order with ID: {}", id);

        try {
            var order = findOrderById(id);
            log.info("Successfully retrieved order with ID: {}", id);
            return mapToResponse(order);

        } catch (OrderNotFoundException e) {
            log.error("Order not found with ID: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error retrieving order with ID: {}", id, e);
            throw new RuntimeException("Failed to retrieve order", e);
        }
    }

    /**
     * Retrieves an order by order number.
     *
     * @param orderNumber the order number
     * @return the order response
     * @throws IllegalArgumentException if orderNumber is null or blank
     * @throws OrderNotFoundException   if order not found
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderByOrderNumber(String orderNumber) {
        validateOrderNumber(orderNumber);
        log.info("Retrieving order with number: {}", orderNumber);

        try {
            var order = orderRepository.findByOrderNumber(orderNumber)
                    .orElseThrow(() -> new OrderNotFoundException("Order not found with number: " + orderNumber));

            log.info("Successfully retrieved order with number: {}", orderNumber);
            return mapToResponse(order);

        } catch (OrderNotFoundException e) {
            log.error("Order not found with number: {}", orderNumber);
            throw e;
        } catch (Exception e) {
            log.error("Error retrieving order with number: {}", orderNumber, e);
            throw new RuntimeException("Failed to retrieve order", e);
        }
    }

    /**
     * Retrieves all orders for a user.
     *
     * @param userId the user ID
     * @return list of order responses
     * @throws IllegalArgumentException if userId is null or blank
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserId(String userId) {
        validateUserId(userId);
        log.info("Retrieving orders for user: {}", userId);

        try {
            var orders = orderRepository.findByUserId(userId);
            log.info("Successfully retrieved {} orders for user: {}", orders.size(), userId);
            return orders.stream().map(this::mapToResponse).toList();

        } catch (Exception e) {
            log.error("Error retrieving orders for user: {}", userId, e);
            throw new RuntimeException("Failed to retrieve orders", e);
        }
    }

    /**
     * Updates the order status.
     *
     * @param id     the order ID
     * @param status the new order status
     * @return the updated order response
     * @throws IllegalArgumentException if parameters are invalid
     * @throws OrderNotFoundException   if order not found
     */
    @Transactional
    public OrderResponse updateOrderStatus(Long id, Order.OrderStatus status) {
        Objects.requireNonNull(id, "Order ID must not be null");
        Objects.requireNonNull(status, "Order status must not be null");
        log.info("Updating order ID: {} to status: {}", id, status);

        try {
            var order = findOrderById(id);
            order.setStatus(status);
            order.setUpdatedAt(LocalDateTime.now());

            updateOrderTimestamps(order, status);

            var updatedOrder = orderRepository.save(order);
            log.info("Successfully updated order status for ID: {}", id);
            return mapToResponse(updatedOrder);

        } catch (OrderNotFoundException e) {
            log.error("Order not found with ID: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error updating order status for ID: {}", id, e);
            throw new RuntimeException("Failed to update order status", e);
        }
    }

    /**
     * Cancels an order.
     *
     * @param id the order ID
     * @return the cancelled order response
     * @throws IllegalArgumentException if id is null
     * @throws OrderNotFoundException   if order not found
     */
    @Transactional
    public OrderResponse cancelOrder(Long id) {
        Objects.requireNonNull(id, "Order ID must not be null");
        log.info("Cancelling order with ID: {}", id);

        try {
            var order = findOrderById(id);

            if (order.getStatus() == Order.OrderStatus.SHIPPED || order.getStatus() == Order.OrderStatus.DELIVERED) {
                throw new OrderProcessingException("Cannot cancel order that has been shipped or delivered");
            }

            order.setStatus(Order.OrderStatus.CANCELLED);
            order.setUpdatedAt(LocalDateTime.now());

            restoreProductStock(order);

            var cancelledOrder = orderRepository.save(order);
            log.info("Successfully cancelled order with ID: {}", id);
            return mapToResponse(cancelledOrder);

        } catch (OrderNotFoundException | OrderProcessingException e) {
            log.error("Error cancelling order with ID: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error cancelling order with ID: {}", id, e);
            throw new RuntimeException("Failed to cancel order", e);
        }
    }

    private void validateOrderRequest(CreateOrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
    }

    private void validateUserId(String userId) {
        Objects.requireNonNull(userId, "User ID must not be null");
        if (userId.isBlank()) {
            throw new IllegalArgumentException("User ID must not be blank");
        }
    }

    private void validateOrderNumber(String orderNumber) {
        Objects.requireNonNull(orderNumber, "Order number must not be null");
        if (orderNumber.isBlank()) {
            throw new IllegalArgumentException("Order number must not be blank");
        }
    }

    private Order findOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));
    }

    private Order buildOrderFromRequest(CreateOrderRequest request) {
        var now = LocalDateTime.now();
        return Order.builder()
                .orderNumber(generateOrderNumber())
                .userId(request.getUserId())
                .subtotal(BigDecimal.ZERO)
                .tax(BigDecimal.ZERO)
                .shippingCost(SHIPPING_COST)
                .totalAmount(BigDecimal.ZERO)
                .status(Order.OrderStatus.PENDING)
                .shippingAddress(request.getShippingAddress())
                .billingAddress(request.getBillingAddress() != null ? request.getBillingAddress() : request.getShippingAddress())
                .paymentMethod(request.getPaymentMethod())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private void processOrderItems(Order order, List<CreateOrderRequest.OrderItemRequest> itemRequests) {
        for (var itemRequest : itemRequests) {
            var product = fetchProductDetails(itemRequest.getProductId());
            validateProductAvailability(product, itemRequest.getQuantity());

            var orderItem = createOrderItem(order, product, itemRequest.getQuantity());
            order.getItems().add(orderItem);
        }
    }

    private Object fetchProductDetails(Long productId) {
        try {
            return productServiceClient.getProductById(productId);
        } catch (Exception e) {
            log.error("Error fetching product details for ID: {}", productId, e);
            throw new OrderProcessingException("Product not found or unavailable: " + productId, e);
        }
    }

    private void validateProductAvailability(Object product, Integer requestedQuantity) {
        var productDto = (com.ecommerce.order.dto.ProductDto) product;

        if (!"ACTIVE".equals(productDto.getStatus())) {
            throw new OrderProcessingException("Product is not available: " + productDto.getName());
        }

        if (productDto.getStockQuantity() < requestedQuantity) {
            throw new OrderProcessingException(
                    "Insufficient stock for product: " + productDto.getName() +
                            ". Available: " + productDto.getStockQuantity() +
                            ", Requested: " + requestedQuantity
            );
        }
    }

    private OrderItem createOrderItem(Order order, Object product, Integer quantity) {
        var productDto = (com.ecommerce.order.dto.ProductDto) product;
        var subtotal = productDto.getPrice().multiply(BigDecimal.valueOf(quantity));

        return OrderItem.builder()
                .order(order)
                .productId(productDto.getId())
                .productName(productDto.getName())
                .productSku(productDto.getSku())
                .price(productDto.getPrice())
                .quantity(quantity)
                .subtotal(subtotal)
                .build();
    }

    private void calculateOrderTotals(Order order) {
        var subtotal = order.getItems().stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var tax = subtotal.multiply(TAX_RATE);
        var totalAmount = subtotal.add(tax).add(order.getShippingCost());

        order.setSubtotal(subtotal);
        order.setTax(tax);
        order.setTotalAmount(totalAmount);
    }

    private void reduceProductStock(Order order) {
        for (var item : order.getItems()) {
            try {
                var currentProduct = productServiceClient.getProductById(item.getProductId());
                var newStock = currentProduct.getStockQuantity() - item.getQuantity();
                productServiceClient.updateStock(item.getProductId(), newStock);
                log.info("Reduced stock for product ID: {} by quantity: {}", item.getProductId(), item.getQuantity());
            } catch (Exception e) {
                log.error("Error reducing stock for product ID: {}", item.getProductId(), e);
                throw new OrderProcessingException("Failed to reduce product stock", e);
            }
        }
    }

    private void restoreProductStock(Order order) {
        for (var item : order.getItems()) {
            try {
                var currentProduct = productServiceClient.getProductById(item.getProductId());
                var newStock = currentProduct.getStockQuantity() + item.getQuantity();
                productServiceClient.updateStock(item.getProductId(), newStock);
                log.info("Restored stock for product ID: {} by quantity: {}", item.getProductId(), item.getQuantity());
            } catch (Exception e) {
                log.error("Error restoring stock for product ID: {}", item.getProductId(), e);
            }
        }
    }

    private void updateOrderTimestamps(Order order, Order.OrderStatus status) {
        if (status == Order.OrderStatus.SHIPPED) {
            order.setShippedAt(LocalDateTime.now());
        } else if (status == Order.OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
        }
    }

    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .items(order.getItems().stream().map(this::mapItemToResponse).toList())
                .subtotal(order.getSubtotal())
                .tax(order.getTax())
                .shippingCost(order.getShippingCost())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .shippingAddress(order.getShippingAddress())
                .billingAddress(order.getBillingAddress())
                .paymentMethod(order.getPaymentMethod())
                .paymentTransactionId(order.getPaymentTransactionId())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .shippedAt(order.getShippedAt())
                .deliveredAt(order.getDeliveredAt())
                .build();
    }

    private OrderItemResponse mapItemToResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .productSku(item.getProductSku())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build();
    }
}
