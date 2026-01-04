package com.example.ams.data.transaction_data;

import lombok.Data;

@Data
public class ReserveJeweleryTransactionDTO {
    private Long customerId;
    private Long sellerId;
    private Long accountId;
    private Long reservationId;
    private double amountToBeProcessed;
    private int transactionPin;
}
