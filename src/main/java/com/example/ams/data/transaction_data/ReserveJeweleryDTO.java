package com.example.ams.data.transaction_data;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReserveJeweleryDTO {

    private Long reservationId;
    private long sellerId;
    private long customerId;
    private long productId;
    private double count;
    private double paidAmount;
    private int purity;
    private double weight;
    private double pendingAmount;
    private double totalAmount;
    private ZonedDateTime reservationDate;

public  ReserveJeweleryDTO convertToDTO(ReserveJewelery reserveJewelery){
    this .reservationId = reserveJewelery.getId();
    this.sellerId = reserveJewelery.getSellerId();
    this.customerId = reserveJewelery.getCustomerId();
    this.productId = reserveJewelery.getProductId();
    this.count = reserveJewelery.getCount();
    this.paidAmount = reserveJewelery.getPaidAmount();
    this.purity = reserveJewelery.getPurity();
    this.weight = reserveJewelery.getWeight();
    this.pendingAmount = reserveJewelery.getPendingAmount();
    this.totalAmount = reserveJewelery.getTotalAmount();
    this.reservationDate = reserveJewelery.getReservationDate();

    return this;
}
}
