package com.example.ams.data.products_data;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "PRODUCT_ITEM")
public class ProductItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "PURITY")
    private int purity;

    @Column(name = "MAX_DISCOUNT", columnDefinition = "int default 5")
    private int maxDiscount;

    @Column(name = "DAILY_PRICE")
    private double dailyPrice;

    @DecimalMin(value = "0.0", inclusive = false)
    @Column(name = "WEIGHT")
    private double weight;
    @ManyToOne
    @JoinColumn(name = "PRODUCT_ID", referencedColumnName = "ID")
    private Product product;

    @Column(name = "MANUFACTURING_DATE")
    private LocalDateTime manufacturingDate;

    @Column(name = "EXPIRY_DATE")
    private LocalDateTime expiryDate;

//    @Column(name = "IS_EXPIRED" , columnDefinition = "CHAR default 'false'")
//    private boolean isExpired;

//    public boolean getIsExpired() {
//        return this.isExpired;
//    }


}
