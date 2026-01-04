package com.example.ams.data.products_data;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {

    private Long id;

    private String description;

    private String imageURL;

    private String material;

//    private byte[] imageData;

//    private double dailyPrice;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private BigDecimal itemsAvailableInStock;

    private Long createdBy;

    private String brand;

    private String model;

    private String category;

    private String type;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<ProductItemDTO> items;

    public Product convertToEntity(ProductDTO productDTO) {
        Product newProduct = new Product();
        newProduct.setDescription(this.description);
//        newProduct.setDailyPrice(this.dailyPrice);
        newProduct.setMaterial(this.material);
//        newProduct.setImageData(this.imageData);
        newProduct.setImageURL(this.imageURL);
        newProduct.setItemsAvailableInStock(this.itemsAvailableInStock);
        newProduct.setCreatedBy(productDTO.getCreatedBy());
        newProduct.setBrand(productDTO.getBrand());
        newProduct.setModel(productDTO.getModel());
        newProduct.setCategory(productDTO.getCategory());
        newProduct.setType(productDTO.getType());

        return newProduct;
    }

    public ProductDTO convertToDTO(Product product) {
        this.id = product.getId();
        this.description = product.getDescription();
        this.imageURL = product.getImageURL();
//        this.imageData = product.getImageData();
        this.itemsAvailableInStock = product.getItemsAvailableInStock();
        this.material = product.getMaterial();
        this.createdBy = product.getCreatedBy();
        this.brand = product.getBrand();
        this.model = product.getModel();
        this.category = product.getCategory();
        this.type = product.getType();

        return this;
    }

}