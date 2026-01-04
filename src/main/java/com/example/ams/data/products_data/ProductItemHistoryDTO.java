package com.example.ams.data.products_data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductItemHistoryDTO {

    private Long id;
    private Long productItemId;
    private String productDescription;
    private String actionPerformed;
    private double numberOfItems;
    private ZonedDateTime actionDate;

    public ProductItemHistoryDTO convertToDTO(ProductItemHistory productItemHistory) {
        this.id = productItemHistory.getId();
        this.productItemId = productItemHistory.getProductItemId();
        this.productDescription = productItemHistory.getProductDescription();
        this.actionPerformed = productItemHistory.getAction();
        this.numberOfItems = productItemHistory.getNumberOfItems();
        this.actionDate = productItemHistory.getActionDate();

        return this;
    }

    public ProductItemHistory convertToEntity(ProductItemHistoryDTO productItemHistoryDTO) {
        return new ProductItemHistory(
                productItemHistoryDTO.getProductItemId(),
                productItemHistoryDTO.getProductDescription(),
                productItemHistoryDTO.getActionPerformed(),
                productItemHistoryDTO.getNumberOfItems(),
                ZonedDateTime.now()
        );
    }

    public List<ProductItemHistoryDTO> convertToDTOList(List<ProductItemHistory> historyList) {

        ProductItemHistoryDTO newDTO = new ProductItemHistoryDTO();
        List<ProductItemHistoryDTO> newlist = new ArrayList<>();
        for(ProductItemHistory h: historyList){
           newDTO = newDTO.convertToDTO(h);
            newlist.add(newDTO);

        }
        return newlist;
    }
}
