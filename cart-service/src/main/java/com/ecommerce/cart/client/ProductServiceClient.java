package com.ecommerce.cart.client;

import com.ecommerce.cart.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client for communicating with Product Catalog Service.
 *
 * @since 1.0.0
 */
@FeignClient(name = "product-catalog-service", path = "/api/products")
public interface ProductServiceClient {

    /**
     * Retrieves product information by ID.
     *
     * @param id the product ID
     * @return the product DTO
     */
    @GetMapping("/{id}")
    ProductDto getProductById(@PathVariable Long id);
}
