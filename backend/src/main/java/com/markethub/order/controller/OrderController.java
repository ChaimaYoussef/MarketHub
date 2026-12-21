package com.markethub.order.controller;

import com.markethub.config.ApiResponse;
import com.markethub.order.dto.CancelOrderRequest;
import com.markethub.order.dto.CreateOrderRequest;
import com.markethub.order.dto.OrderResponse;
import com.markethub.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order lifecycle management (payment confirmation reserved for verified Stripe webhooks)")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Create an order from the current user's cart (status: PENDING_PAYMENT)")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            Authentication authentication
    ) {
        OrderResponse response = orderService.createOrderFromCart(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Order created and awaiting payment", response));
    }

    @GetMapping
    @Operation(summary = "Get the authenticated buyer's order history")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getMyOrders(
            @PageableDefault(size = 10) Pageable pageable,
            Authentication authentication
    ) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getMyOrders(authentication.getName(), pageable)));
    }

    @GetMapping("/seller")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    @Operation(summary = "Get orders containing items from the authenticated seller's shop(s)")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getSellerOrders(
            @RequestParam(required = false) Long shopId,
            @PageableDefault(size = 10) Pageable pageable,
            Authentication authentication
    ) {
        boolean isAdmin = isAdmin(authentication);
        return ResponseEntity.ok(
                ApiResponse.ok(orderService.getSellerOrders(authentication.getName(), shopId, isAdmin, pageable))
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get details of an order (accessible to buyer, involved seller, or ADMIN)")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        boolean isAdmin = isAdmin(authentication);
        return ResponseEntity.ok(
                ApiResponse.ok(orderService.getOrderById(id, authentication.getName(), isAdmin))
        );
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel an order that is still in PENDING_PAYMENT status")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) CancelOrderRequest request,
            Authentication authentication
    ) {
        boolean isAdmin = isAdmin(authentication);
        return ResponseEntity.ok(
                ApiResponse.ok("Order cancelled", orderService.cancelOrder(id, authentication.getName(), isAdmin, request))
        );
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
