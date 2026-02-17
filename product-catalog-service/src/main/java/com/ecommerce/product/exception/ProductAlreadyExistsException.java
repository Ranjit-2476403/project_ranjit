package com.ecommerce.product.exception;

/**
 * Exception thrown when attempting to create a product that already exists.
 *
 * @since 1.0.0
 */
public class ProductAlreadyExistsException extends RuntimeException {

    public ProductAlreadyExistsException(String message) {
        super(message);
    }

    public ProductAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
