package com.example.ams.data.transaction_data;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Data
public class ReserveProductDTO {
    public ReserveProductDTO(long reservationId, long accountId, long customerId, String customerName, Long productId, String productDescription, double numberOfItems, String description, int purity, double weightPerGram, double pricePerGram, double totalWeight, Long transactionPin, double amountPaidNow, BigDecimal availableBalance, String transactionType, String transactionMethod, ZonedDateTime transactionDateAndTime, Long sellerId, int applyDiscount, String sellerName, double sellerPrice, double totalAmount, double pendingAmount) {
        this.reservationId = reservationId;
        this.accountId = accountId;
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
        this.transactionPin = transactionPin;
        this.amountPaidNow = amountPaidNow;
        this.availableBalance = availableBalance;
        this.transactionType = transactionType;
        this.transactionMethod = transactionMethod;
        this.transactionDateAndTime = transactionDateAndTime;
        this.sellerId = sellerId;
        this.applyDiscount = applyDiscount;
        this.sellerName = sellerName;
        this.sellerPrice = sellerPrice;
        this.totalAmount = totalAmount;
        this.pendingAmount = pendingAmount;
    }

    private long reservationId;
    private long accountId;
    private long customerId;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String customerName;
    private Long productId;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String productDescription;
    private double numberOfItems;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String description;
    private int purity;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private double weightPerGram;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private double pricePerGram;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private double totalWeight;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Long transactionPin;

    private double amountPaidNow;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private BigDecimal availableBalance;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String transactionType;
    private String transactionMethod;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private ZonedDateTime transactionDateAndTime;
    private Long sellerId;
private double totalAmount;
private double pendingAmount;
    private int applyDiscount;
    private String sellerName;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private double sellerPrice;



}
