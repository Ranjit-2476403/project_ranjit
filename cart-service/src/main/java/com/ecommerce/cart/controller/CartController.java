package com.ecommerce.cart.controller;

import com.ecommerce.cart.dto.AddToCartRequest;
import com.ecommerce.cart.dto.CartResponse;
import com.ecommerce.cart.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for Shopping Cart operations.
 *
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Tag(name = "Shopping Cart", description = "Shopping cart management APIs")
public class CartController {

    private static final Logger log = LoggerFactory.getLogger(CartController.class);

    private final CartService cartService;

    @GetMapping("/{userId}")
    @Operation(summary = "Get user cart", description = "Retrieves the active cart for a user")
    @ApiResponse(responseCode = "200", description = "Cart retrieved successfully",
            content = @Content(schema = @Schema(implementation = CartResponse.class)))
    public ResponseEntity<CartResponse> getCart(
            @Parameter(description = "User ID") @PathVariable String userId) {
        log.info("Received request to get cart for user: {}", userId);
        var response = cartService.getOrCreateCart(userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{userId}/items")
    @Operation(summary = "Add item to cart", description = "Adds a product to the user's cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item added successfully",
                    content = @Content(schema = @Schema(implementation = CartResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or insufficient stock")
    })
    public ResponseEntity<CartResponse> addItemToCart(
            @Parameter(description = "User ID") @PathVariable String userId,
            @Valid @RequestBody AddToCartRequest request) {
        log.info("Received request to add item to cart for user: {}", userId);
        var response = cartService.addItemToCart(userId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{userId}/items/{itemId}")
    @Operation(summary = "Update cart item quantity", description = "Updates the quantity of a cart item")
    @ApiResponse(responseCode = "200", description = "Item quantity updated successfully")
    public ResponseEntity<CartResponse> updateCartItemQuantity(
            @Parameter(description = "User ID") @PathVariable String userId,
            @Parameter(description = "Cart item ID") @PathVariable Long itemId,
            @Parameter(description = "New quantity") @RequestParam Integer quantity) {
        log.info("Received request to update cart item ID: {} for user: {}", itemId, userId);
        var response = cartService.updateCartItemQuantity(userId, itemId, quantity);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{userId}/items/{itemId}")
    @Operation(summary = "Remove item from cart", description = "Removes an item from the cart")
    @ApiResponse(responseCode = "200", description = "Item removed successfully")
    public ResponseEntity<CartResponse> removeItemFromCart(
            @Parameter(description = "User ID") @PathVariable String userId,
            @Parameter(description = "Cart item ID") @PathVariable Long itemId) {
        log.info("Received request to remove item ID: {} from cart for user: {}", itemId, userId);
        var response = cartService.removeItemFromCart(userId, itemId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Clear cart", description = "Removes all items from the cart")
    @ApiResponse(responseCode = "200", description = "Cart cleared successfully")
    public ResponseEntity<CartResponse> clearCart(
            @Parameter(description = "User ID") @PathVariable String userId) {
        log.info("Received request to clear cart for user: {}", userId);
        var response = cartService.clearCart(userId);
        return ResponseEntity.ok(response);
    }
}
