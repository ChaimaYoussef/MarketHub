package com.markethub.order.service;

import com.markethub.cart.entity.Cart;
import com.markethub.cart.entity.CartItem;
import com.markethub.cart.repository.CartRepository;
import com.markethub.config.InsufficientStockException;
import com.markethub.config.ResourceNotFoundException;
import com.markethub.order.dto.CancelOrderRequest;
import com.markethub.order.dto.CreateOrderRequest;
import com.markethub.order.dto.OrderResponse;
import com.markethub.order.entity.Order;
import com.markethub.order.entity.OrderItem;
import com.markethub.order.entity.OrderStatus;
import com.markethub.order.repository.OrderRepository;
import com.markethub.product.entity.Product;
import com.markethub.product.repository.ProductRepository;
import com.markethub.shop.entity.Shop;
import com.markethub.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final ShopRepository shopRepository;

    /**
     * Creates an order from the authenticated buyer's cart in PENDING_PAYMENT state.
     * Prices, titles, and shop references are snapshotted at checkout time.
     * Stock is checked under pessimistic lock to prevent checkout of unavailable items,
     * but it is NOT decremented here: only a verified Stripe webhook may decrement stock.
     */
    @Transactional
    public OrderResponse createOrderFromCart(String buyerEmail, CreateOrderRequest request) {
        Cart cart = cartRepository.findByUserEmailIgnoreCase(buyerEmail)
                .orElseThrow(() -> new IllegalStateException("Your shopping cart is empty."));

        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Your shopping cart is empty.");
        }

        // Lock products in deterministic ID order to avoid deadlocks under concurrent checkouts.
        List<CartItem> sortedItems = cart.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .toList();

        Order order = Order.builder()
                .buyer(cart.getUser())
                .orderNumber(generateOrderNumber())
                .status(OrderStatus.PENDING_PAYMENT)
                .totalAmount(BigDecimal.ZERO)
                .currency("EUR")
                .shippingAddress(request.getShippingAddress().trim())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : sortedItems) {
            Long productId = cartItem.getProduct().getId();
            Product product = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

            if (!product.isActive()) {
                throw new IllegalStateException("Product is no longer available: " + product.getTitle());
            }
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for '" + product.getTitle() + "'. Available: " + product.getStockQuantity()
                );
            }

            BigDecimal unitPrice = product.getPrice().setScale(2, RoundingMode.HALF_UP);
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .shop(product.getShop())
                    .productTitle(product.getTitle())
                    .shopName(product.getShop().getName())
                    .quantity(cartItem.getQuantity())
                    .unitPrice(unitPrice)
                    .subtotal(subtotal)
                    .build();

            order.getItems().add(orderItem);
            totalAmount = totalAmount.add(subtotal);
        }

        order.setTotalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP));
        Order savedOrder = orderRepository.save(order);

        cart.getItems().clear();
        cartRepository.save(cart);

        return OrderResponse.fromEntity(savedOrder);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getMyOrders(String buyerEmail, Pageable pageable) {
        return orderRepository.findByBuyerEmailIgnoreCaseOrderByCreatedAtDesc(buyerEmail, pageable)
                .map(OrderResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getSellerOrders(String sellerEmail, Long shopId, boolean isAdmin, Pageable pageable) {
        if (shopId != null) {
            Shop shop = shopRepository.findById(shopId)
                    .orElseThrow(() -> new ResourceNotFoundException("Shop not found with id: " + shopId));
            if (!isAdmin && !shop.getOwner().getEmail().equalsIgnoreCase(sellerEmail)) {
                throw new AccessDeniedException("You can only view orders for your own shop.");
            }
            return orderRepository.findByShopId(shopId, pageable).map(OrderResponse::fromEntity);
        }

        return orderRepository.findSellerOrders(sellerEmail, pageable).map(OrderResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId, String requesterEmail, boolean isAdmin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        boolean isBuyer = order.getBuyer().getEmail().equalsIgnoreCase(requesterEmail);
        boolean isInvolvedSeller = order.getItems().stream()
                .anyMatch(item -> item.getShop().getOwner().getEmail().equalsIgnoreCase(requesterEmail));

        if (!isAdmin && !isBuyer && !isInvolvedSeller) {
            throw new AccessDeniedException("You do not have permission to view this order.");
        }

        return OrderResponse.fromEntity(order);
    }

    @Transactional
    public OrderResponse cancelOrder(
            Long orderId,
            String requesterEmail,
            boolean isAdmin,
            CancelOrderRequest request
    ) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        boolean isBuyer = order.getBuyer().getEmail().equalsIgnoreCase(requesterEmail);
        if (!isAdmin && !isBuyer) {
            throw new AccessDeniedException("You can only cancel your own orders.");
        }

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalStateException(
                    "Only orders awaiting payment can be cancelled. Current status: " + order.getStatus()
            );
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(Instant.now());
        if (request != null && request.getReason() != null && !request.getReason().isBlank()) {
            order.setCancellationReason(request.getReason().trim());
        }

        return OrderResponse.fromEntity(orderRepository.save(order));
    }

    /**
     * INTERNAL USE ONLY — to be invoked exclusively by the future verified Stripe webhook handler.
     * Not exposed via any REST endpoint.
     *
     * Guarantees idempotency and zero overselling using pessimistic row locks (sorted by product ID)
     * plus atomic conditional stock decrements.
     */
    @Transactional
    public OrderResponse confirmPaymentFromVerifiedWebhook(Long orderId, String externalPaymentId) {
        if (externalPaymentId == null || externalPaymentId.isBlank()) {
            throw new IllegalArgumentException("Verified external payment ID is required.");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        // Idempotent handling if Stripe delivers the same webhook event more than once.
        if (order.getStatus() == OrderStatus.PAID) {
            if (externalPaymentId.equals(order.getExternalPaymentId())) {
                return OrderResponse.fromEntity(order);
            }
            throw new IllegalStateException("Order is already paid with a different payment reference.");
        }

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalStateException(
                    "Cannot confirm payment for order in status: " + order.getStatus()
            );
        }

        // Lock products in deterministic ID order to prevent deadlocks under concurrent confirmations.
        List<OrderItem> sortedItems = order.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .toList();

        for (OrderItem item : sortedItems) {
            Long productId = item.getProduct().getId();
            Product product = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

            int updated = productRepository.decrementStockIfAvailable(productId, item.getQuantity());
            if (updated == 0) {
                throw new InsufficientStockException(
                        "Stock exhausted for '" + product.getTitle() + "' before payment confirmation."
                );
            }
        }

        order.setStatus(OrderStatus.PAID);
        order.setExternalPaymentId(externalPaymentId);
        order.setPaymentFailureReason(null);
        order.setPaidAt(Instant.now());

        return OrderResponse.fromEntity(orderRepository.save(order));
    }

    /**
     * INTERNAL USE ONLY — records a payment failure reported by the verified Stripe webhook handler.
     * Leaves the order in PENDING_PAYMENT so the buyer can retry payment or cancel the order.
     */
    @Transactional
    public OrderResponse recordPaymentFailure(Long orderId, String failureReason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getStatus() == OrderStatus.PENDING_PAYMENT) {
            String safeReason = (failureReason != null && !failureReason.isBlank())
                    ? failureReason.trim()
                    : "Payment failed";
            order.setPaymentFailureReason(
                    safeReason.length() > 500 ? safeReason.substring(0, 500) : safeReason
            );
            orderRepository.save(order);
        }

        return OrderResponse.fromEntity(order);
    }

    private String generateOrderNumber() {
        return "MH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
