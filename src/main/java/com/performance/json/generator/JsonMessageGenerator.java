package com.performance.json.generator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.performance.json.model.Order;
import com.performance.json.model.Order.Customer;
import com.performance.json.model.Order.OrderItem;
import com.performance.json.model.Order.ShippingAddress;
import com.performance.json.model.Order.PaymentInfo;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Generates JSON messages of varying sizes for benchmark testing.
 * Uses a fixed random seed for reproducibility.
 */
public class JsonMessageGenerator {
    private final ObjectMapper objectMapper;
    private final Random random;
    
    public JsonMessageGenerator() {
        this.objectMapper = new ObjectMapper()
            .findAndRegisterModules()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.random = new Random(12345); // Fixed seed for reproducibility
    }
    
    /**
     * Generates a JSON string approximately matching the target size in bytes.
     * 
     * @param targetSizeBytes the target size in bytes
     * @return JSON string representation of an Order
     */
    public String generateJson(int targetSizeBytes) {
        Order order = createOrder(targetSizeBytes);
        try {
            return objectMapper.writeValueAsString(order);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize order", e);
        }
    }
    
    /**
     * Generates an Order object sized approximately to the target bytes.
     */
    private Order createOrder(int targetSizeBytes) {
        Order.OrderBuilder builder = Order.builder()
            .orderId("ORD-" + random.nextInt(1000000))
            .customerId("CUST-" + random.nextInt(100000))
            .orderDate(Instant.now())
            .status("PROCESSING")
            .totalAmount(new BigDecimal("999.99"))
            .currency("USD")
            .notes(generateNotes(targetSizeBytes / 10))
            .customer(createCustomer())
            .shippingAddress(createShippingAddress())
            .paymentInfo(createPaymentInfo())
            .metadata(createMetadata())
            .tags(createTags());
        
        // Add items to reach target size
        List<OrderItem> items = new ArrayList<>();
        int estimatedSize = 500; // Base order size estimate
        int itemCount = 0;
        
        while (estimatedSize < targetSizeBytes && itemCount < 100) {
            items.add(createOrderItem(itemCount));
            itemCount++;
            estimatedSize += 200; // Each item adds ~200 bytes
        }
        
        builder.items(items);
        return builder.build();
    }
    
    /**
     * Generates random notes string for size tuning.
     */
    private String generateNotes(int targetLength) {
        StringBuilder sb = new StringBuilder();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 ";
        for (int i = 0; i < Math.max(10, targetLength); i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    /**
     * Creates a Customer object with random data.
     */
    private Customer createCustomer() {
        return Customer.builder()
            .customerId("CUST-" + random.nextInt(100000))
            .name("Customer-" + random.nextInt(10000))
            .email("user" + random.nextInt(10000) + "@example.com")
            .phone("+1-555-" + String.format("%03d", random.nextInt(1000)) + "-" + String.format("%04d", random.nextInt(10000)))
            .tier(random.nextBoolean() ? "GOLD" : "SILVER")
            .creditLimit(new BigDecimal(random.nextInt(10000) + ".99"))
            .preferences(createPreferences())
            .build();
    }
    
    /**
     * Creates customer preferences map.
     */
    private Map<String, String> createPreferences() {
        Map<String, String> prefs = new HashMap<>();
        prefs.put("language", "en-US");
        prefs.put("currency", "USD");
        prefs.put("notifications", random.nextBoolean() ? "email" : "sms");
        prefs.put("marketing", random.nextBoolean() ? "opted-in" : "opted-out");
        return prefs;
    }
    
    /**
     * Creates an OrderItem with random data.
     */
    private OrderItem createOrderItem(int index) {
        BigDecimal unitPrice = new BigDecimal(random.nextInt(100) + "." + String.format("%02d", random.nextInt(100)));
        BigDecimal discount = new BigDecimal(random.nextInt(20) + "." + String.format("%02d", random.nextInt(100)));
        BigDecimal finalPrice = unitPrice.subtract(discount).max(BigDecimal.ZERO);
        
        return OrderItem.builder()
            .itemId("ITEM-" + index + "-" + random.nextInt(10000))
            .productId("PROD-" + random.nextInt(50000))
            .productName("Product " + index + " - " + generateProductName())
            .sku("SKU-" + random.nextInt(100000))
            .quantity(random.nextInt(10) + 1)
            .unitPrice(unitPrice)
            .discount(discount)
            .finalPrice(finalPrice)
            .categories(createCategories())
            .attributes(createAttributes())
            .build();
    }
    
    /**
     * Generates a random product name.
     */
    private String generateProductName() {
        String[] adjectives = {"Premium", "Standard", "Deluxe", "Basic", "Professional"};
        String[] nouns = {"Widget", "Gadget", "Device", "Tool", "Component"};
        return adjectives[random.nextInt(adjectives.length)] + " " + nouns[random.nextInt(nouns.length)];
    }
    
    /**
     * Creates categories list for an order item.
     */
    private List<String> createCategories() {
        List<String> categories = new ArrayList<>();
        String[] allCategories = {"Electronics", "Home", "Garden", "Sports", "Books", "Clothing"};
        int numCategories = random.nextInt(3) + 1;
        for (int i = 0; i < numCategories; i++) {
            categories.add(allCategories[random.nextInt(allCategories.length)]);
        }
        return categories;
    }
    
    /**
     * Creates attributes map for an order item.
     */
    private Map<String, String> createAttributes() {
        Map<String, String> attrs = new HashMap<>();
        attrs.put("color", random.nextBoolean() ? "black" : "white");
        attrs.put("size", random.nextBoolean() ? "M" : "L");
        attrs.put("weight", random.nextInt(10) + "kg");
        return attrs;
    }
    
    /**
     * Creates a ShippingAddress with random data.
     */
    private ShippingAddress createShippingAddress() {
        return ShippingAddress.builder()
            .addressId("ADDR-" + random.nextInt(10000))
            .recipientName("Recipient-" + random.nextInt(1000))
            .street(random.nextInt(9999) + " Main Street")
            .city("City-" + random.nextInt(100))
            .state("State-" + random.nextInt(50))
            .postalCode(String.format("%05d", random.nextInt(100000)))
            .country("US")
            .phone("+1-555-" + String.format("%03d", random.nextInt(1000)) + "-" + String.format("%04d", random.nextInt(10000)))
            .deliveryInstructions("Leave at door")
            .build();
    }
    
    /**
     * Creates a PaymentInfo object with random data.
     */
    private PaymentInfo createPaymentInfo() {
        return PaymentInfo.builder()
            .paymentId("PAY-" + random.nextInt(100000))
            .method(random.nextBoolean() ? "CREDIT_CARD" : "DEBIT_CARD")
            .cardLastFour(String.format("%04d", random.nextInt(10000)))
            .expiryDate("12/" + (25 + random.nextInt(5)))
            .billingAddress(createShippingAddress())
            .transactionId("TXN-" + random.nextInt(1000000))
            .paymentStatus("COMPLETED")
            .build();
    }
    
    /**
     * Creates metadata map for the order.
     */
    private Map<String, Object> createMetadata() {
        Map<String, Object> meta = new HashMap<>();
        meta.put("source", random.nextBoolean() ? "web" : "mobile");
        meta.put("version", "1." + random.nextInt(10));
        meta.put("channel", random.nextBoolean() ? "direct" : "affiliate");
        meta.put("priority", random.nextInt(5) + 1);
        return meta;
    }
    
    /**
     * Creates tags list for the order.
     */
    private List<String> createTags() {
        List<String> tags = new ArrayList<>();
        String[] allTags = {"urgent", "gift", "express", "standard", "international", "domestic"};
        int numTags = random.nextInt(3) + 1;
        for (int i = 0; i < numTags; i++) {
            tags.add(allTags[random.nextInt(allTags.length)]);
        }
        return tags;
    }
    
    /**
     * Gets the actual byte size of a JSON string.
     */
    public int getByteSize(String json) {
        return json.getBytes(StandardCharsets.UTF_8).length;
    }
}