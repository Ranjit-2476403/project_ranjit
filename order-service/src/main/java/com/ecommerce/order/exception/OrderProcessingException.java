package com.ecommerce.order.exception;

/**
 * Exception thrown when order processing fails.
 *
 * @since 1.0.0
 */
public class OrderProcessingException extends RuntimeException {

    public OrderProcessingException(String message) {
        super(message);
    }

    public OrderProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
