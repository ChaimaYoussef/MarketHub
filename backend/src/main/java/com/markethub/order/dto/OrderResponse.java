package com.markethub.order.dto;

import com.markethub.order.entity.Order;
import com.markethub.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Long id;
    private String orderNumber;
    private Long buyerId;
    private String buyerName;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String currency;
    private String shippingAddress;
    private String externalPaymentId;
    private String paymentFailureReason;
    private String cancellationReason;
    private Instant paidAt;
    private Instant cancelledAt;
    private List<OrderItemResponse> items;
    private Instant createdAt;
    private Instant updatedAt;

    public static OrderResponse fromEntity(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .buyerId(order.getBuyer().getId())
                .buyerName(order.getBuyer().getFirstName() + " " + order.getBuyer().getLastName())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .shippingAddress(order.getShippingAddress())
                .externalPaymentId(order.getExternalPaymentId())
                .paymentFailureReason(order.getPaymentFailureReason())
                .cancellationReason(order.getCancellationReason())
                .paidAt(order.getPaidAt())
                .cancelledAt(order.getCancelledAt())
                .items(order.getItems().stream().map(OrderItemResponse::fromEntity).toList())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
