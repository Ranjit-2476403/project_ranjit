package com.ecommerce.order.exception;

/**
 * Exception thrown when an order is not found.
 *
 * @since 1.0.0
 */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String message) {
        super(message);
    }

    public OrderNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
