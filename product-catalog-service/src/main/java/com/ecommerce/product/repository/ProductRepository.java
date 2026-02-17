package com.ecommerce.product.repository;

import com.ecommerce.product.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for Product entity.
 * Provides database operations for products.
 *
 * @since 1.0.0
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Finds a product by its SKU.
     *
     * @param sku the product SKU
     * @return Optional containing the product if found
     */
    Optional<Product> findBySku(String sku);

    /**
     * Finds all products by category.
     *
     * @param category the product category
     * @return list of products in the category
     */
    List<Product> findByCategory(String category);

    /**
     * Finds all products by status.
     *
     * @param status the product status
     * @return list of products with the specified status
     */
    List<Product> findByStatus(Product.ProductStatus status);

    /**
     * Searches products by name containing the search term (case-insensitive).
     *
     * @param name the search term
     * @return list of matching products
     */
    List<Product> findByNameContainingIgnoreCase(String name);

    /**
     * Finds all active products with stock available.
     *
     * @return list of available products
     */
    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' AND p.stockQuantity > 0")
    List<Product> findAllAvailableProducts();

    /**
     * Checks if a product with the given SKU exists.
     *
     * @param sku the product SKU
     * @return true if product exists, false otherwise
     */
    boolean existsBySku(String sku);

    /**
     * Finds products by brand and category.
     *
     * @param brand    the product brand
     * @param category the product category
     * @return list of matching products
     */
    List<Product> findByBrandAndCategory(String brand, String category);
}
