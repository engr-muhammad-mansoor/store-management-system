package com.example.ams.data.daily_price;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "DAILY_PRICE_HISTORY")
public class DailyPriceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "PRODUCT_ITEM_ID")
    private long productItemId;

    @Column(name = "NEW_PRICE_PER_GRAM")
    private double newPricePerGram;

    @Column(name = "PREVIOUS_PRICE")
    private double previousPrice;

    @Column(name = "UPDATED_DATE_AND_TIME")
    private LocalDateTime updateDateAndTime;

    @Column(name = "UPDATE_BY_ID")
    private long updatedById;

    public DailyPriceHistory(long productItemId, double newPricePerGram, double previousPrice, LocalDateTime updateDateAndTime, long updatedById){
        this.productItemId = productItemId;
        this.newPricePerGram = newPricePerGram;
        this.previousPrice = previousPrice;
        this.updateDateAndTime = updateDateAndTime;
        this.updatedById = updatedById;
    }
}
