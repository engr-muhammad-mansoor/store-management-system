package com.example.ams.user;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Entity
@Table(name = "USER_PRODUCT_ITEM_LINK")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProductItemLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "USER_ID")
    private long userId;

    @Column(name = "PRODUCT_ID")
    private long productId;

    @Column(name = "PURITY")
    private int purity;

    @Column(name = "COUNT")
    private long count;

    @Column(name = "ASSIGNED_BY")
    private long assignedBy;

    @Column(name = "DATE_TIME")
    private ZonedDateTime dateTime;

    @Column(name = "OPERATION")
    private String operation;

    @Column(name = "LAST_MODIFIED")
    private ZonedDateTime lastModified;

//    @ElementCollection
//    @CollectionTable(name = "ITEM_CODES", joinColumns = @JoinColumn(name = "USER_PRODUCT_ITEM_LINK_ID"))
//    @Column(name = "ITEM_CODE")
//    private List<Double> listOfItemCodes;

    public UserProductItemLink(String operation, ZonedDateTime dateTime, long userId, long productId, int purity, long count, long assignedBy) {
        this.operation = operation;
        this.dateTime = ZonedDateTime.now();
        this.userId = userId;
        this.productId = productId;
        this.purity = purity;
        this.count = count;
        this.assignedBy = assignedBy;

//        this.listOfItemCodes = listOfItemCodes;
    }
}