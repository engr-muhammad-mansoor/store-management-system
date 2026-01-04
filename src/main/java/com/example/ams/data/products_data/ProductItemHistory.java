package com.example.ams.data.products_data;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.ZonedDateTime;

@Entity
@Table(name = "PRODUCT_ITEM_HISTORY")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProductItemHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "PRODUCT_ITEM_ID")
    private Long productItemId;

    @Column(name = "PRODUCT_DESCRIPTION")
    private String productDescription;

    @Column(name = "ACTION")
    private String action;

    @Column(name = "NUMBER_OF_ITEMS")
    private double numberOfItems;

    @Column(name = "ACTION_DATE")
    private ZonedDateTime actionDate;

    public ProductItemHistory(Long productItemId, String productDescription, String action, double numberOfItems, ZonedDateTime actionDate) {
        this.productItemId = productItemId;
        this.productDescription = productDescription;
        this.action = action;
        this.numberOfItems = numberOfItems;
        this.actionDate = actionDate;
    }
}
