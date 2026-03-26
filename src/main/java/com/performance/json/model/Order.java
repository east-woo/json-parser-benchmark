package com.performance.json.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private String orderId;
    private String customerId;
    private Instant orderDate;
    private String status;
    private BigDecimal totalAmount;
    private String currency;
    private String notes;
    private Customer customer;
    private List<OrderItem> items;
    private ShippingAddress shippingAddress;
    private PaymentInfo paymentInfo;
    private Map<String, Object> metadata;
    private List<String> tags;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Customer {
        private String customerId;
        private String name;
        private String email;
        private String phone;
        private String tier;
        private BigDecimal creditLimit;
        private Map<String, String> preferences;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItem {
        private String itemId;
        private String productId;
        private String productName;
        private String sku;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal discount;
        private BigDecimal finalPrice;
        private List<String> categories;
        private Map<String, String> attributes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShippingAddress {
        private String addressId;
        private String recipientName;
        private String street;
        private String city;
        private String state;
        private String postalCode;
        private String country;
        private String phone;
        private String deliveryInstructions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentInfo {
        private String paymentId;
        private String method;
        private String cardLastFour;
        private String expiryDate;
        private ShippingAddress billingAddress;
        private String transactionId;
        private String paymentStatus;
    }
}
