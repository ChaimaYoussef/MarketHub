package com.markethub.cart.controller;

import com.markethub.cart.dto.AddCartItemRequest;
import com.markethub.cart.dto.CartResponse;
import com.markethub.cart.dto.UpdateCartItemRequest;
import com.markethub.cart.service.CartService;
import com.markethub.config.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Authenticated user shopping cart management")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Get the current user's shopping cart")
    public ResponseEntity<ApiResponse<CartResponse>> getMyCart(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok(cartService.getMyCart(authentication.getName())));
    }

    @PostMapping("/items")
    @Operation(summary = "Add a product to the current user's shopping cart")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
            @Valid @RequestBody AddCartItemRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Item added to cart", cartService.addItem(authentication.getName(), request)));
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Update the quantity of a cart item")
    public ResponseEntity<ApiResponse<CartResponse>> updateItem(
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                ApiResponse.ok("Cart item updated", cartService.updateItemQuantity(authentication.getName(), itemId, request))
        );
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove an item from the current user's shopping cart")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            @PathVariable Long itemId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                ApiResponse.ok("Cart item removed", cartService.removeItem(authentication.getName(), itemId))
        );
    }

    @DeleteMapping
    @Operation(summary = "Clear all items from the current user's shopping cart")
    public ResponseEntity<ApiResponse<Void>> clearCart(Authentication authentication) {
        cartService.clearCart(authentication.getName());
        return ResponseEntity.ok(ApiResponse.ok("Cart cleared", null));
    }
}
