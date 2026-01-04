package com.example.ams.data.sales_data;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "SALES_HISTORY")
public class SalesHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private long id;

    @Column(name = "DATE_AND_TIME")
    private ZonedDateTime dateAndTime;

    @Column(name = "PRODUCT_ID")
    private long productId;

    @Column(name = "PRODUCT_DESCRIPTION")
    private String productDescription;

    @Column(name = "ITEMS_SOLD")
    private double itemsSold;

    @Column(name = "BUYER_ID")
    private long buyerId;

    @Column(name = "BUYER_DESCRIPTION")
    private String buyerDescription;

    @Column(name = "SELLER_ID")
    private long sellerId;

    @Column(name = "SELLER_DESCRIPTION")
    private String sellerDescription;

    @Column(name = "PAYMENT_MODE")
    private String paymentMode;

    @Column(name = "TOTAL_WEIGHT_SOLD")
    private double totalWeightSold;

    @ElementCollection
    @CollectionTable(name = "SOLD_ITEM_CODES", joinColumns = @JoinColumn(name = "SALES_HISTORY_ID"))
    @Column(name = "ITEM_CODES")
    private List<Double> soldItemCodes;

    public SalesHistory(ZonedDateTime dateAndTime, long productId, String productDescription, double itemsSold, long buyerId, String buyerDescription, long sellerId, String sellerDescription,double totalWeightSold, String paymentMode, List<Double> soldItemCodes) {
        this.dateAndTime = dateAndTime;
        this.productId = productId;
        this.productDescription = productDescription;
        this.itemsSold = itemsSold;
        this.buyerId = buyerId;
        this.buyerDescription = buyerDescription;
        this.sellerId = sellerId;
        this.sellerDescription = sellerDescription;
        this.paymentMode = paymentMode;
        this.soldItemCodes = soldItemCodes;
        this.totalWeightSold = totalWeightSold;
    }
}
