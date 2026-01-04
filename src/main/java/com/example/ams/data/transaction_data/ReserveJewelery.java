package com.example.ams.data.transaction_data;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RESERVE_JEWELERY")
public class ReserveJewelery {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "SELLER_ID")
    private long sellerId;
    @Column(name = "CUSTOMER_ID")
    private long customerId;
    @Column(name = "PRODUCT_ID")
    private long productId;
    @Column(name = "COUNT")
    private double count;
    @Column(name = "PAID_AMOUNT")
    private double paidAmount;
    @Column(name = "PURITY")
    private int purity;
    @Column(name = "WEIGHT")
    private double weight;
    @Column(name = "PENDING_AMOUNT")
    private double pendingAmount;
    @Column(name = "TOTAL_AMOUNT")
    private double totalAmount;

    private ZonedDateTime reservationDate;

    @ElementCollection
    @CollectionTable(name = "RESERVED_ITEM_CODES", joinColumns = @JoinColumn(name = "RESERVE_JEWELERY_ID"))
    @Column(name = "ITEM_CODES")
    private List<Double> soldItemCodes;

    public ReserveJewelery(long sellerId, long customerId, long productId,  double count, double paidAmount, int purity, double weight, double pendingAmount, double totalAmount, ZonedDateTime reservationDate, List<Double> reservedItemCodes) {
        this.sellerId = sellerId;
        this.customerId = customerId;
        this.productId = productId;
        this.count = count;
        this.paidAmount = paidAmount;
        this.purity = purity;
        this.weight = weight;
        this.pendingAmount = pendingAmount;
        this.totalAmount = totalAmount;
        this.reservationDate = reservationDate;
        this.soldItemCodes = reservedItemCodes;
    }


}
