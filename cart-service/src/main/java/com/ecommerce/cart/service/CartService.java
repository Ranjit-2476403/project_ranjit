package com.ecommerce.cart.service;

import com.ecommerce.cart.client.ProductServiceClient;
import com.ecommerce.cart.dto.AddToCartRequest;
import com.ecommerce.cart.dto.CartItemResponse;
import com.ecommerce.cart.dto.CartResponse;
import com.ecommerce.cart.exception.CartNotFoundException;
import com.ecommerce.cart.exception.InsufficientStockException;
import com.ecommerce.cart.model.Cart;
import com.ecommerce.cart.model.CartItem;
import com.ecommerce.cart.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Service layer for managing Cart operations.
 * Handles business logic for shopping cart.
 *
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private static final Logger log = LoggerFactory.getLogger(CartService.class);

    private final CartRepository cartRepository;
    private final ProductServiceClient productServiceClient;

    /**
     * Gets or creates a cart for the user.
     *
     * @param userId the user ID
     * @return the cart response
     * @throws IllegalArgumentException if userId is null or blank
     */
    @Transactional
    public CartResponse getOrCreateCart(String userId) {
        validateUserId(userId);
        log.info("Getting or creating cart for user: {}", userId);

        try {
            var cart = cartRepository.findByUserIdAndStatus(userId, Cart.CartStatus.ACTIVE)
                    .orElseGet(() -> createNewCart(userId));

            log.info("Retrieved cart ID: {} for user: {}", cart.getId(), userId);
            return mapToResponse(cart);

        } catch (Exception e) {
            log.error("Error getting or creating cart for user: {}", userId, e);
            throw new RuntimeException("Failed to get or create cart", e);
        }
    }

    /**
     * Adds an item to the cart.
     *
     * @param userId  the user ID
     * @param request the add to cart request
     * @return the updated cart response
     * @throws IllegalArgumentException    if parameters are invalid
     * @throws InsufficientStockException if insufficient stock available
     */
    @Transactional
    public CartResponse addItemToCart(String userId, AddToCartRequest request) {
        validateUserId(userId);
        Objects.requireNonNull(request, "Add to cart request must not be null");
        log.info("Adding product ID: {} to cart for user: {}", request.getProductId(), userId);

        try {
            var cart = getOrCreateActiveCart(userId);
            var product = fetchProductDetails(request.getProductId());

            validateProductAvailability(product, request.getQuantity());

            var existingItem = findCartItemByProductId(cart, request.getProductId());
            if (existingItem != null) {
                updateExistingCartItem(existingItem, request.getQuantity());
            } else {
                addNewCartItem(cart, product, request.getQuantity());
            }

            cart.calculateTotalAmount();
            cart.setUpdatedAt(LocalDateTime.now());

            var savedCart = cartRepository.save(cart);
            log.info("Successfully added product to cart for user: {}", userId);
            return mapToResponse(savedCart);

        } catch (InsufficientStockException e) {
            log.error("Insufficient stock for product ID: {}", request.getProductId());
            throw e;
        } catch (Exception e) {
            log.error("Error adding item to cart for user: {}", userId, e);
            throw new RuntimeException("Failed to add item to cart", e);
        }
    }

    /**
     * Updates the quantity of a cart item.
     *
     * @param userId   the user ID
     * @param itemId   the cart item ID
     * @param quantity the new quantity
     * @return the updated cart response
     * @throws IllegalArgumentException if parameters are invalid
     */
    @Transactional
    public CartResponse updateCartItemQuantity(String userId, Long itemId, Integer quantity) {
        validateUserId(userId);
        Objects.requireNonNull(itemId, "Item ID must not be null");
        Objects.requireNonNull(quantity, "Quantity must not be null");

        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        log.info("Updating cart item ID: {} to quantity: {} for user: {}", itemId, quantity, userId);

        try {
            var cart = getActiveCart(userId);
            var cartItem = findCartItemById(cart, itemId);

            cartItem.setQuantity(quantity);
            cartItem.calculateSubtotal();

            cart.calculateTotalAmount();
            cart.setUpdatedAt(LocalDateTime.now());

            var savedCart = cartRepository.save(cart);
            log.info("Successfully updated cart item for user: {}", userId);
            return mapToResponse(savedCart);

        } catch (Exception e) {
            log.error("Error updating cart item for user: {}", userId, e);
            throw new RuntimeException("Failed to update cart item", e);
        }
    }

    /**
     * Removes an item from the cart.
     *
     * @param userId the user ID
     * @param itemId the cart item ID
     * @return the updated cart response
     * @throws IllegalArgumentException if parameters are invalid
     */
    @Transactional
    public CartResponse removeItemFromCart(String userId, Long itemId) {
        validateUserId(userId);
        Objects.requireNonNull(itemId, "Item ID must not be null");
        log.info("Removing cart item ID: {} for user: {}", itemId, userId);

        try {
            var cart = getActiveCart(userId);
            var cartItem = findCartItemById(cart, itemId);

            cart.removeItem(cartItem);
            cart.setUpdatedAt(LocalDateTime.now());

            var savedCart = cartRepository.save(cart);
            log.info("Successfully removed item from cart for user: {}", userId);
            return mapToResponse(savedCart);

        } catch (Exception e) {
            log.error("Error removing item from cart for user: {}", userId, e);
            throw new RuntimeException("Failed to remove item from cart", e);
        }
    }

    /**
     * Clears all items from the cart.
     *
     * @param userId the user ID
     * @return the empty cart response
     * @throws IllegalArgumentException if userId is null or blank
     */
    @Transactional
    public CartResponse clearCart(String userId) {
        validateUserId(userId);
        log.info("Clearing cart for user: {}", userId);

        try {
            var cart = getActiveCart(userId);

            cart.getItems().clear();
            cart.setTotalAmount(BigDecimal.ZERO);
            cart.setUpdatedAt(LocalDateTime.now());

            var savedCart = cartRepository.save(cart);
            log.info("Successfully cleared cart for user: {}", userId);
            return mapToResponse(savedCart);

        } catch (Exception e) {
            log.error("Error clearing cart for user: {}", userId, e);
            throw new RuntimeException("Failed to clear cart", e);
        }
    }

    private void validateUserId(String userId) {
        Objects.requireNonNull(userId, "User ID must not be null");
        if (userId.isBlank()) {
            throw new IllegalArgumentException("User ID must not be blank");
        }
    }

    private Cart createNewCart(String userId) {
        var now = LocalDateTime.now();
        var cart = Cart.builder()
                .userId(userId)
                .totalAmount(BigDecimal.ZERO)
                .status(Cart.CartStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();

        return cartRepository.save(cart);
    }

    private Cart getOrCreateActiveCart(String userId) {
        return cartRepository.findByUserIdAndStatus(userId, Cart.CartStatus.ACTIVE)
                .orElseGet(() -> createNewCart(userId));
    }

    private Cart getActiveCart(String userId) {
        return cartRepository.findByUserIdAndStatus(userId, Cart.CartStatus.ACTIVE)
                .orElseThrow(() -> new CartNotFoundException("Active cart not found for user: " + userId));
    }

    private Object fetchProductDetails(Long productId) {
        try {
            return productServiceClient.getProductById(productId);
        } catch (Exception e) {
            log.error("Error fetching product details for ID: {}", productId, e);
            throw new RuntimeException("Product not found or unavailable", e);
        }
    }

    private void validateProductAvailability(Object product, Integer requestedQuantity) {
        var productDto = (com.ecommerce.cart.dto.ProductDto) product;

        if (!"ACTIVE".equals(productDto.getStatus())) {
            throw new IllegalArgumentException("Product is not available");
        }

        if (productDto.getStockQuantity() < requestedQuantity) {
            throw new InsufficientStockException(
                    "Insufficient stock. Available: " + productDto.getStockQuantity() +
                            ", Requested: " + requestedQuantity
            );
        }
    }

    private CartItem findCartItemByProductId(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .orElse(null);
    }

    private CartItem findCartItemById(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found with ID: " + itemId));
    }

    private void updateExistingCartItem(CartItem cartItem, Integer additionalQuantity) {
        var newQuantity = cartItem.getQuantity() + additionalQuantity;
        cartItem.setQuantity(newQuantity);
        cartItem.calculateSubtotal();
    }

    private void addNewCartItem(Cart cart, Object product, Integer quantity) {
        var productDto = (com.ecommerce.cart.dto.ProductDto) product;

        var cartItem = CartItem.builder()
                .productId(productDto.getId())
                .productName(productDto.getName())
                .productSku(productDto.getSku())
                .price(productDto.getPrice())
                .quantity(quantity)
                .build();

        cartItem.calculateSubtotal();
        cart.addItem(cartItem);
    }

    private CartResponse mapToResponse(Cart cart) {
        return CartResponse.builder()
                .id(cart.getId())
                .userId(cart.getUserId())
                .items(cart.getItems().stream().map(this::mapItemToResponse).toList())
                .totalAmount(cart.getTotalAmount())
                .status(cart.getStatus().name())
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .itemCount(cart.getItems().size())
                .build();
    }

    private CartItemResponse mapItemToResponse(CartItem item) {
        return CartItemResponse.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .productSku(item.getProductSku())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build();
    }
}
