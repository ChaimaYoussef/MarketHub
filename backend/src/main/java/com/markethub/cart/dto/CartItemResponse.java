package com.markethub.cart.dto;

import com.markethub.cart.entity.CartItem;
import com.markethub.product.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponse {

    private Long id;
    private Long productId;
    private String productTitle;
    private Long shopId;
    private String shopName;
    private String imageUrl;
    private BigDecimal unitPrice;
    private Integer quantity;
    private Integer availableStock;
    private BigDecimal subtotal;
    private Instant addedAt;

    public static CartItemResponse fromEntity(CartItem item) {
        Product product = item.getProduct();
        BigDecimal unitPrice = product.getPrice().setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP);

        return CartItemResponse.builder()
                .id(item.getId())
                .productId(product.getId())
                .productTitle(product.getTitle())
                .shopId(product.getShop().getId())
                .shopName(product.getShop().getName())
                .imageUrl(product.getImageUrl())
                .unitPrice(unitPrice)
                .quantity(item.getQuantity())
                .availableStock(product.getStockQuantity())
                .subtotal(subtotal)
                .addedAt(item.getAddedAt())
                .build();
    }
}
