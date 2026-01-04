package com.example.ams.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProductItemReturnDTO {

    private Long id;
    private long userId;
    private long productId;
    private int purity;
    private long count;
    private long returnTo;
}
