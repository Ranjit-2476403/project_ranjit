package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductCreateRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.exception.ProductAlreadyExistsException;
import com.ecommerce.product.exception.ProductNotFoundException;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Service layer for managing Product entities.
 * Handles business logic for product operations.
 *
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    /**
     * Creates a new product in the catalog.
     *
     * @param request the product creation request
     * @return the created product response
     * @throws IllegalArgumentException      if request is null
     * @throws ProductAlreadyExistsException if product with SKU already exists
     */
    @Transactional
    public ProductResponse createProduct(ProductCreateRequest request) {
        Objects.requireNonNull(request, "Product creation request must not be null");
        log.info("Creating new product with SKU: {}", request.getSku());

        try {
            validateProductDoesNotExist(request.getSku());

            var product = buildProductFromRequest(request);
            var savedProduct = productRepository.save(product);

            log.info("Successfully created product with ID: {} and SKU: {}", savedProduct.getId(), savedProduct.getSku());
            return mapToResponse(savedProduct);

        } catch (ProductAlreadyExistsException e) {
            log.error("Product with SKU {} already exists", request.getSku());
            throw e;
        } catch (Exception e) {
            log.error("Error creating product with SKU: {}", request.getSku(), e);
            throw new RuntimeException("Failed to create product", e);
        }
    }

    /**
     * Retrieves a product by its ID.
     *
     * @param id the product ID
     * @return the product response
     * @throws IllegalArgumentException if id is null
     * @throws ProductNotFoundException if product not found
     */
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Objects.requireNonNull(id, "Product ID must not be null");
        log.info("Retrieving product with ID: {}", id);

        try {
            var product = findProductById(id);
            log.info("Successfully retrieved product with ID: {}", id);
            return mapToResponse(product);

        } catch (ProductNotFoundException e) {
            log.error("Product not found with ID: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error retrieving product with ID: {}", id, e);
            throw new RuntimeException("Failed to retrieve product", e);
        }
    }

    /**
     * Retrieves a product by its SKU.
     *
     * @param sku the product SKU
     * @return the product response
     * @throws IllegalArgumentException if sku is null or blank
     * @throws ProductNotFoundException if product not found
     */
    @Transactional(readOnly = true)
    public ProductResponse getProductBySku(String sku) {
        validateSku(sku);
        log.info("Retrieving product with SKU: {}", sku);

        try {
            var product = productRepository.findBySku(sku)
                    .orElseThrow(() -> new ProductNotFoundException("Product not found with SKU: " + sku));

            log.info("Successfully retrieved product with SKU: {}", sku);
            return mapToResponse(product);

        } catch (ProductNotFoundException e) {
            log.error("Product not found with SKU: {}", sku);
            throw e;
        } catch (Exception e) {
            log.error("Error retrieving product with SKU: {}", sku, e);
            throw new RuntimeException("Failed to retrieve product", e);
        }
    }

    /**
     * Retrieves all products.
     *
     * @return list of all products
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        log.info("Retrieving all products");

        try {
            var products = productRepository.findAll();
            log.info("Successfully retrieved {} products", products.size());
            return products.stream()
                    .map(this::mapToResponse)
                    .toList();

        } catch (Exception e) {
            log.error("Error retrieving all products", e);
            throw new RuntimeException("Failed to retrieve products", e);
        }
    }

    /**
     * Retrieves all available products (active with stock).
     *
     * @return list of available products
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> getAvailableProducts() {
        log.info("Retrieving all available products");

        try {
            var products = productRepository.findAllAvailableProducts();
            log.info("Successfully retrieved {} available products", products.size());
            return products.stream()
                    .map(this::mapToResponse)
                    .toList();

        } catch (Exception e) {
            log.error("Error retrieving available products", e);
            throw new RuntimeException("Failed to retrieve available products", e);
        }
    }

    /**
     * Retrieves products by category.
     *
     * @param category the product category
     * @return list of products in the category
     * @throws IllegalArgumentException if category is null or blank
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(String category) {
        validateCategory(category);
        log.info("Retrieving products by category: {}", category);

        try {
            var products = productRepository.findByCategory(category);
            log.info("Successfully retrieved {} products for category: {}", products.size(), category);
            return products.stream()
                    .map(this::mapToResponse)
                    .toList();

        } catch (Exception e) {
            log.error("Error retrieving products by category: {}", category, e);
            throw new RuntimeException("Failed to retrieve products by category", e);
        }
    }

    /**
     * Updates product stock quantity.
     *
     * @param id       the product ID
     * @param quantity the new stock quantity
     * @return the updated product response
     * @throws IllegalArgumentException if id is null or quantity is negative
     * @throws ProductNotFoundException if product not found
     */
    @Transactional
    public ProductResponse updateStock(Long id, Integer quantity) {
        Objects.requireNonNull(id, "Product ID must not be null");
        Objects.requireNonNull(quantity, "Stock quantity must not be null");

        if (quantity < 0) {
            throw new IllegalArgumentException("Stock quantity must be at least 0");
        }

        log.info("Updating stock for product ID: {} to quantity: {}", id, quantity);

        try {
            var product = findProductById(id);
            product.setStockQuantity(quantity);
            product.setUpdatedAt(LocalDateTime.now());

            updateProductStatus(product);

            var updatedProduct = productRepository.save(product);
            log.info("Successfully updated stock for product ID: {}", id);
            return mapToResponse(updatedProduct);

        } catch (ProductNotFoundException e) {
            log.error("Product not found with ID: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error updating stock for product ID: {}", id, e);
            throw new RuntimeException("Failed to update product stock", e);
        }
    }

    /**
     * Deletes a product by ID.
     *
     * @param id the product ID
     * @throws IllegalArgumentException if id is null
     * @throws ProductNotFoundException if product not found
     */
    @Transactional
    public void deleteProduct(Long id) {
        Objects.requireNonNull(id, "Product ID must not be null");
        log.info("Deleting product with ID: {}", id);

        try {
            var product = findProductById(id);
            productRepository.delete(product);
            log.info("Successfully deleted product with ID: {}", id);

        } catch (ProductNotFoundException e) {
            log.error("Product not found with ID: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error deleting product with ID: {}", id, e);
            throw new RuntimeException("Failed to delete product", e);
        }
    }

    private void validateProductDoesNotExist(String sku) {
        if (productRepository.existsBySku(sku)) {
            throw new ProductAlreadyExistsException("Product with SKU " + sku + " already exists");
        }
    }

    private void validateSku(String sku) {
        Objects.requireNonNull(sku, "SKU must not be null");
        if (sku.isBlank()) {
            throw new IllegalArgumentException("SKU must not be blank");
        }
    }

    private void validateCategory(String category) {
        Objects.requireNonNull(category, "Category must not be null");
        if (category.isBlank()) {
            throw new IllegalArgumentException("Category must not be blank");
        }
    }

    private Product findProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
    }

    private Product buildProductFromRequest(ProductCreateRequest request) {
        var now = LocalDateTime.now();
        return Product.builder()
                .sku(request.getSku())
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .category(request.getCategory())
                .brand(request.getBrand())
                .imageUrl(request.getImageUrl())
                .status(request.getStatus())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private void updateProductStatus(Product product) {
        if (product.getStockQuantity() == 0 && product.getStatus() == Product.ProductStatus.ACTIVE) {
            product.setStatus(Product.ProductStatus.OUT_OF_STOCK);
            log.info("Product ID: {} status changed to OUT_OF_STOCK", product.getId());
        } else if (product.getStockQuantity() > 0 && product.getStatus() == Product.ProductStatus.OUT_OF_STOCK) {
            product.setStatus(Product.ProductStatus.ACTIVE);
            log.info("Product ID: {} status changed to ACTIVE", product.getId());
        }
    }

    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .category(product.getCategory())
                .brand(product.getBrand())
                .imageUrl(product.getImageUrl())
                .status(product.getStatus())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
