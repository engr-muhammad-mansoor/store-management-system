package com.example.ams.data.sales_data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SalesHistoryDTO {

    private long id;

    private ZonedDateTime dateTime;

    private long productId;

    private String productDescription;

    private double itemsSold;

    private long buyerId;

    private String buyerDescription;

    private long sellerId;

    private String sellerDescription;

    private String paymentMode;

    private List<Double> soldItemCodes;

    private double totalWeightSold;

    public SalesHistoryDTO convertToDTO(SalesHistory salesHistory) {

        this.id = salesHistory.getId();
        this.dateTime = salesHistory.getDateAndTime();
        this.productId = salesHistory.getProductId();
        this.productDescription = salesHistory.getProductDescription();
        this.itemsSold = salesHistory.getItemsSold();
        this.buyerId = salesHistory.getBuyerId();
        this.buyerDescription = salesHistory.getBuyerDescription();
        this.sellerId = salesHistory.getSellerId();
        this.sellerDescription = salesHistory.getSellerDescription();
        this.paymentMode = salesHistory.getPaymentMode();
        this.soldItemCodes = salesHistory.getSoldItemCodes();
        this.totalWeightSold = salesHistory.getTotalWeightSold();

        return this;
    }

    public static SalesHistory convertToEntity(SalesHistoryDTO salesHistoryDTO) {

        SalesHistory salesHistory = new SalesHistory();
        salesHistory.setDateAndTime(ZonedDateTime.now());
        salesHistory.setProductId(salesHistoryDTO.getProductId());
        salesHistory.setProductDescription(salesHistoryDTO.getProductDescription());
        salesHistory.setItemsSold(salesHistoryDTO.getItemsSold());
        salesHistory.setBuyerId(salesHistoryDTO.getBuyerId());
        salesHistory.setBuyerDescription(salesHistoryDTO.getBuyerDescription());
        salesHistory.setSellerId(salesHistoryDTO.getSellerId());
        salesHistory.setSellerDescription(salesHistoryDTO.getSellerDescription());
        salesHistory.setPaymentMode(salesHistoryDTO.getPaymentMode());
        salesHistory.setSoldItemCodes(salesHistoryDTO.getSoldItemCodes());
        salesHistory.setTotalWeightSold(salesHistory.getTotalWeightSold());

        return salesHistory;
    }
}
