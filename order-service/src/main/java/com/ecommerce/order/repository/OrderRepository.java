package com.ecommerce.order.repository;

import com.ecommerce.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for Order entity.
 *
 * @since 1.0.0
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Finds an order by order number.
     *
     * @param orderNumber the order number
     * @return Optional containing the order if found
     */
    Optional<Order> findByOrderNumber(String orderNumber);

    /**
     * Finds all orders for a user.
     *
     * @param userId the user ID
     * @return list of orders
     */
    List<Order> findByUserId(String userId);

    /**
     * Finds orders by user ID and status.
     *
     * @param userId the user ID
     * @param status the order status
     * @return list of orders
     */
    List<Order> findByUserIdAndStatus(String userId, Order.OrderStatus status);

    /**
     * Finds orders by status.
     *
     * @param status the order status
     * @return list of orders
     */
    List<Order> findByStatus(Order.OrderStatus status);

    /**
     * Checks if an order exists with the given order number.
     *
     * @param orderNumber the order number
     * @return true if order exists, false otherwise
     */
    boolean existsByOrderNumber(String orderNumber);
}
