package com.ecommerce.cart.exception;

/**
 * Exception thrown when insufficient stock is available.
 *
 * @since 1.0.0
 */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }

    public InsufficientStockException(String message, Throwable cause) {
        super(message, cause);
    }
}
