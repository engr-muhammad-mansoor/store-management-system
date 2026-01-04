package com.example.ams.data.transaction_data;

import lombok.Data;

import java.util.List;

@Data
public class ClearTheCartDTO {
    private long accountId;
    private long transactionPin;

    private List<Long> transactionIds;
}
