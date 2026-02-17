package com.ecommerce.cart.exception;

/**
 * Exception thrown when a cart is not found.
 *
 * @since 1.0.0
 */
public class CartNotFoundException extends RuntimeException {

    public CartNotFoundException(String message) {
        super(message);
    }

    public CartNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
