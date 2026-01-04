package com.example.ams.data.daily_price;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DailyPriceHistoryDTO {

    private Long id;

    private long productItemId;

    private double newPricePerGram;

    private double previousPrice;

    private LocalDateTime updateDateAndTime;

    private long updatedById;

    private long productId;

    private String description;

    private String material;

    private int purity;

    public DailyPriceHistory convertToEntity(DailyPriceHistoryDTO dailyPriceHistoryDTO) {
        DailyPriceHistory dailyPriceHistory = new DailyPriceHistory();
        dailyPriceHistory.setProductItemId(dailyPriceHistoryDTO.getProductItemId());
        dailyPriceHistory.setNewPricePerGram(dailyPriceHistoryDTO.getNewPricePerGram());
        dailyPriceHistory.setPreviousPrice(dailyPriceHistoryDTO.getPreviousPrice());
        dailyPriceHistory.setUpdateDateAndTime(dailyPriceHistoryDTO.getUpdateDateAndTime());
        dailyPriceHistory.setUpdatedById(dailyPriceHistoryDTO.getUpdatedById());


        return dailyPriceHistory;
    }

    public DailyPriceHistoryDTO convertToDTO(DailyPriceHistory dailyPriceHistory) {
        this.id = dailyPriceHistory.getId();
        this.productItemId = dailyPriceHistory.getProductItemId();
        this.newPricePerGram = dailyPriceHistory.getNewPricePerGram();
        this.previousPrice = dailyPriceHistory.getPreviousPrice();
        this.updateDateAndTime = dailyPriceHistory.getUpdateDateAndTime();
        this.updatedById = dailyPriceHistory.getUpdatedById();
        return this;
    }
}
