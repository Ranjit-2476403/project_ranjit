package com.ecommerce.product.exception;

/**
 * Exception thrown when a product is not found.
 *
 * @since 1.0.0
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String message) {
        super(message);
    }

    public ProductNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
