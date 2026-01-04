package com.example.ams.data.daily_price;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "MAX_DISCOUNT_HISTORY")
public class MaxDiscountHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "PRODUCT_ITEM_ID")
    private long productItemId;

    @Column(name = "NEW_VALUE")
    private double newValue;

    @Column(name = "PREVIOUS_VALUE")
    private double previousValue;

    @Column(name = "UPDATED_DATE_AND_TIME")
    private ZonedDateTime updateDateAndTime;

    @Column(name = "UPDATE_BY_ID")
    private long updatedById;

    public MaxDiscountHistory(long productItemId, int newValue, int previousValue, ZonedDateTime updateDateAndTime, long updatedById){
        this.productItemId = productItemId;
        this.newValue = newValue;
        this.previousValue = previousValue;
        this.updateDateAndTime = updateDateAndTime;
        this.updatedById = updatedById;
    }
}
