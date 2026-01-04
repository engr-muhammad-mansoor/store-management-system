package com.example.ams.data.products_data;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "PRODUCT")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "brand")
    private String brand;

    @Column(name = "MODEL")
    private String model;

    @Column(name = "Category")
    private String category;

    @Column(name = "TYPE")
    private String type;

    @NotNull
    @Column(name = "DESCRIPTION")
    private String description;


    @Column(name = "MATERIAL")
    private String material;

//    @Lob
//    @Column(name = "IMAGE_DATA")
//    private byte[] imageData;

    @Column(name = "IMAGE_URL")
    private String imageURL;

//    @Column(name = "DAILY_PRICE")
//    private double dailyPrice;

    @Column(name = "items_available_in_stock")
    private BigDecimal itemsAvailableInStock = BigDecimal.ZERO;

    @Column(name = "CREATED_BY")
    private Long createdBy;


    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductItem> items = new ArrayList<>();

    // Constructors, getters, setters, etc.

    // Helper method to add a ProductItem
    public void addItem(ProductItem item) {
        items.add(item);
        item.setProduct(this);
    }

    // Helper method to remove a ProductItem
    public void removeItem(ProductItem item) {
        items.remove(item);
        item.setProduct(null);
    }
}