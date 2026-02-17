package com.ecommerce.cart.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cart entity representing a shopping cart.
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "carts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String userId;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CartItem> items = new ArrayList<>();

    @Column(nullable = false)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CartStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Cart status enumeration.
     */
    public enum CartStatus {
        ACTIVE,
        CHECKED_OUT,
        ABANDONED,
        EXPIRED
    }

    /**
     * Adds an item to the cart.
     *
     * @param item the cart item to add
     */
    public void addItem(CartItem item) {
        items.add(item);
        item.setCart(this);
        calculateTotalAmount();
    }

    /**
     * Removes an item from the cart.
     *
     * @param item the cart item to remove
     */
    public void removeItem(CartItem item) {
        items.remove(item);
        item.setCart(null);
        calculateTotalAmount();
    }

    /**
     * Calculates the total amount of all items in the cart.
     */
    public void calculateTotalAmount() {
        this.totalAmount = items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
