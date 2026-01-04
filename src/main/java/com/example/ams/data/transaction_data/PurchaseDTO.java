package com.example.ams.data.transaction_data;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Data
public class PurchaseDTO {

    private long accountId;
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
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Long transactionPin;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private double processedAmount;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private double availableBalance;
    private String transactionType;
    private String transactionMethod;
    private ZonedDateTime transactionDateAndTime;
    private Long sellerId;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String sellerName;
    private int applyDiscount;
    private double sellerPrice;

    public PurchaseDTO(long accountId,
                       long customerId,
                       String customerName,
                       Long productId,
                       String productDescription,
                       double numberOfItems,
                       int purity,
                       double totalWeight,
                       double processedAmount,
                       double availableBalance,
                       String transactionType,
                       String transactionMethod,
                       ZonedDateTime transactionDateAndTime,
                       Long sellerId,
                       String sellerName,
                       String description,
                       double weightPerGram,
                       double pricePerGram) {
        this.accountId = accountId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.productId = productId;
        this.productDescription = productDescription;
        this.numberOfItems = numberOfItems;
        this.purity = purity;
        this.totalWeight = totalWeight;
        this.processedAmount = processedAmount;
        this.availableBalance = availableBalance;
        this.transactionType = transactionType;
        this.transactionMethod = transactionMethod;
        this.transactionDateAndTime = transactionDateAndTime;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.description = description;
        this.weightPerGram = weightPerGram;
        this.pricePerGram = pricePerGram;
    }

    public PurchaseDTO(long accountId,
                       long customerId,
                       String customerName,
                       Long productId,
                       String productDescription,
                       double numberOfItems,
                       int purity,
                       double totalWeight,
                       double processedAmount,
                       double availableBalance,
                       String transactionType,
                       String transactionMethod,
                       ZonedDateTime transactionDateAndTime,
                       Long sellerId,
                       String sellerName,
                       String description,
                       double weightPerGram,
                       double pricePerGram, int discount) {
        this.accountId = accountId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.productId = productId;
        this.productDescription = productDescription;
        this.numberOfItems = numberOfItems;
        this.purity = purity;
        this.totalWeight = totalWeight;
        this.processedAmount = processedAmount;
        this.availableBalance = availableBalance;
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

    public PurchaseDTO() {
    }
    public PurchaseDTO(long customerId,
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

    public PurchaseDTO(long accountId,
                       long transactionPin,
                       long customerId,
                       String customerName,
                       long productId,
                       String productDescription,
                       double numberOfItems,
                       int purity,
                       double totalWeight,
                       double processedAmount,
                       int i,
                       String transactionType,
                       String transactionMethod,
                       ZonedDateTime transactionDateAndTime,
                       long sellerId,
                       String sellerName,
                       String productDescription1,
                       double totalWeight1,

                       double processedAmount1) {
        this.accountId = accountId;
        this.transactionPin = transactionPin;
        this.productId = productId;
        this.purity = purity;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.transactionType = transactionType;
        this.transactionMethod = transactionMethod;
        this.numberOfItems = numberOfItems;
    }
}
