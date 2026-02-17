package com.ecommerce.order.client;

import com.ecommerce.order.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign client for communicating with Product Catalog Service.
 *
 * @since 1.0.0
 */
@FeignClient(name = "product-catalog-service", path = "/api/products")
public interface ProductServiceClient {

    @GetMapping("/{id}")
    ProductDto getProductById(@PathVariable Long id);

    @PatchMapping("/{id}/stock")
    ProductDto updateStock(@PathVariable Long id, @RequestParam Integer quantity);
}
