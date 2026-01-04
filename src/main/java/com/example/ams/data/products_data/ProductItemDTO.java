package com.example.ams.data.products_data;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductItemDTO {

    private Long itemId;

    private LocalDateTime manufacturingDate;

    private LocalDateTime expiryDate;

    private String description;

    private String material;

    private int purity;

    private double dailyPrice;

    private double weight;

    private long productId;

    private String productDescription;

    private Long createdBy;

    private int maxDiscount;

//    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
//    private boolean isExpired;


    public ProductItem convertToEntity(ProductItemDTO productItemDTO) {
        ProductItem productItem = new ProductItem();
        productItem.setManufacturingDate(productItemDTO.getManufacturingDate());
        productItem.setExpiryDate(productItemDTO.getExpiryDate());
        productItem.setPurity(productItemDTO.getPurity());
        productItem.setWeight(productItemDTO.getWeight());
        productItem.setDailyPrice(productItemDTO.getDailyPrice());

        return productItem;
    }

    public ProductItemDTO convertToDTO(ProductItem productItem) {
        this.itemId = productItem.getId();
        this.manufacturingDate = productItem.getManufacturingDate();
        this.expiryDate = productItem.getExpiryDate();
        this.productId = productItem.getProduct().getId();
        this.productDescription = productItem.getProduct().getDescription();
//        this.isExpired = productItem.getIsExpired();
        this.description = productItem.getProduct().getDescription();
        this.material = productItem.getProduct().getMaterial();
        this.purity = productItem.getPurity();
        this.weight = productItem.getWeight();
        this.dailyPrice = productItem.getDailyPrice();
        this.maxDiscount = productItem.getMaxDiscount();
        return this;
    }
}
