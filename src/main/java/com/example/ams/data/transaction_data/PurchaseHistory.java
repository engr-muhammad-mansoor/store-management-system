package com.example.ams.data.transaction_data;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Entity
@Table(name = "PURCHASE_HISTORY")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "ACCOUNT_ID")
    private long accountId;

    @Column(name = "CUSTOMER_ID")
    private long customerId;

    @Column(name = "CUSTOMER_NAME")
    private String customerName;

    @Column(name = "PRODUCT_ID")
    private long productId;

    @Column(name = "PRODUCT_DESCRIPTION")
    private String productDescription;

    @Column(name = "NUMBER_OF_ITEMS")
    private double numberOfItems;

    @Column(name = "PURITY")
    private int purity;

    @Column(name = "MATERIAL")
    private String material;

    @Column(name = "TOTAL_WEIGHT")
    private double totalWeight;

    @Column(name = "PROCESSED_AMOUNT")
    private double processedAmount;

    @Column(name = "AVAILABLE_BALANCE")
    private BigDecimal availableBalance;

    @Column(name = "TRANSACTION_TYPE")
    private String transactionType;

    @Column(name = "TRANSACTION_METHOD")
    private String transactionMethod;

    @Column(name = "TRANSACTION_DATE_AND_TIME")
    private ZonedDateTime transactionDateAndTime;

    @Column(name = "SELLER_ID")
    private long sellerId;

    @Column(name = "SELLER_NAME")
    private String sellerName;

    @Column(name = "RESERVATION_ID")
    private long reservationId;

    public PurchaseHistory(long accountId, long customerId, String customerName, Long productId, String productDescription, double numberOfItems, int purity, double totalWeight, double processedAmount, BigDecimal availableBalance, String transactionType, String transactionMethod, ZonedDateTime transactionDateAndTime, Long sellerId, String sellerName, String material) {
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
        this.material= material;
    }
    public PurchaseHistory(long accountId, long customerId, String customerName, Long productId, String productDescription, double numberOfItems, int purity, double totalWeight, double processedAmount, BigDecimal availableBalance, String transactionType, String transactionMethod, ZonedDateTime transactionDateAndTime, Long sellerId, String sellerName, String material, long reservationId) {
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
        this.material= material;
        this.reservationId = reservationId;
    }

    public PurchaseHistory(long customerId, String customerName, Long productId, String productDescription, double numberOfItems, int purity, double totalWeight, double processedAmount, String transactionType, String transactionMethod, ZonedDateTime transactionDateAndTime, Long sellerId, String sellerName, String material) {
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
        this.material= material;
    }
}
