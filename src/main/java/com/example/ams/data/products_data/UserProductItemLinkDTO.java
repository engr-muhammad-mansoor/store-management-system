package com.example.ams.data.products_data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProductItemLinkDTO {

    private long userId;
    private long productId;
    private int purity;
    private long count;
    private long assignedBy;
}


