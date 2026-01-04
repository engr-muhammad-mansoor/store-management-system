package com.example.ams.data.checkout_data;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Data
public class CheckoutDTO {

    private long accountId;
    private long customerId;
    private String customerName;
    private Long productId;
    private String productDescription;
    private BigDecimal processedAmount;
    private BigDecimal availableBalance;
    private String transactionType;
    private String transactionMethod;
    private ZonedDateTime transactionDateAndTime;
    private Long sellerId;
    private String sellerName;

    public CheckoutDTO(long accountId, long customerId, String customerName, Long productId, String productDescription, BigDecimal processedAmount, BigDecimal availableBalance, String transactionType, String transactionMethod, ZonedDateTime transactionDateAndTime, Long sellerId, String sellerName) {
        this.accountId = accountId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.productId = productId;
        this.productDescription = productDescription;
        this.processedAmount = processedAmount;
        this.availableBalance = availableBalance;
        this.transactionType = transactionType;
        this.transactionMethod = transactionMethod;
        this.transactionDateAndTime = transactionDateAndTime;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
    }

    public CheckoutDTO() {
    }
}
