package com.example.ams.data.transaction_data;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RESERVE_HISTORY")
public class ReserveHistory {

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

    @ElementCollection
    @CollectionTable(name = "RESERVE_ITEM_CODES", joinColumns = @JoinColumn(name = "RESERVE_HISTORY_ID"))
    @Column(name = "ITEM_CODES_RESERVE")
    private List<Double> soldItemCodes;

    public ReserveHistory(ZonedDateTime dateAndTime, long productId, String productDescription, double itemsSold, long buyerId, String buyerDescription, long sellerId, String sellerDescription, String paymentMode, List<Double> soldItemCodes) {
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
    }
}