package com.example.ams.data.transaction_data;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data


public class AddToCartDTO {
    private long customerId;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String customerName;
    private Long productId;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String productDescription;
    private double numberOfItems;
    private String description;
    private int purity;
    private double weightPerGram;
    private double pricePerGram;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private double totalWeight;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private double processedAmount;
    private ZonedDateTime transactionDateAndTime;
    private Long sellerId;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String sellerName;
    private int applyDiscount;
    private double sellerPrice;
    String transactionType;
    String transactionMethod;

    public AddToCartDTO(long customerId, String customerName, Long productId, String productDescription, double numberOfItems, String description, int purity, double weightPerGram, double pricePerGram, double totalWeight, double processedAmount, ZonedDateTime transactionDateAndTime, Long sellerId, String sellerName, int applyDiscount, double sellerPrice) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.productId = productId;
        this.productDescription = productDescription;
        this.numberOfItems = numberOfItems;
        this.description = description;
        this.purity = purity;
        this.weightPerGram = weightPerGram;
        this.pricePerGram = pricePerGram;
        this.totalWeight = totalWeight;
        this.processedAmount = processedAmount;
        this.transactionDateAndTime = transactionDateAndTime;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.applyDiscount = applyDiscount;
        this.sellerPrice = sellerPrice;
    }

    public AddToCartDTO() {
    }

    public AddToCartDTO(long customerId,
                        String customerName,
                        Long productId,
                        String productDescription,
                        double numberOfItems,
                        int purity,
                        double totalWeight,
                        double processedAmount,
                        String transactionType,
                        String transactionMethod,
                        ZonedDateTime transactionDateAndTime,
                        Long sellerId,
                        String sellerName,
                        String description,
                        double weightPerGram,
                        double pricePerGram, int discount) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.productId = productId;
        this.productDescription = productDescription;
        this.numberOfItems = numberOfItems;
        this.purity = purity;
        this.totalWeight = totalWeight;
        this.processedAmount = processedAmount;
        this.transactionType = transactionType;
        this.transactionMethod = transactionMethod;
        this.transactionDateAndTime = transactionDateAndTime;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.description = description;
        this.weightPerGram = weightPerGram;
        this.pricePerGram = pricePerGram;
        this.applyDiscount = discount;
    }

}
