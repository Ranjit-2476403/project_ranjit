package com.ecommerce.cart.repository;

import com.ecommerce.cart.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA Repository for Cart entity.
 *
 * @since 1.0.0
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    /**
     * Finds a cart by user ID.
     *
     * @param userId the user ID
     * @return Optional containing the cart if found
     */
    Optional<Cart> findByUserId(String userId);

    /**
     * Finds an active cart by user ID.
     *
     * @param userId the user ID
     * @param status the cart status
     * @return Optional containing the cart if found
     */
    Optional<Cart> findByUserIdAndStatus(String userId, Cart.CartStatus status);

    /**
     * Checks if a cart exists for the given user ID.
     *
     * @param userId the user ID
     * @return true if cart exists, false otherwise
     */
    boolean existsByUserId(String userId);
}
