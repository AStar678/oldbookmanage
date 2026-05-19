package com.book.secondhand.dto;

import lombok.Data;

@Data
public class ExchangeRequest {
    private Long orderId;
    private Long oldInventoryId;
    private Long newInventoryId;
    private String reason;
}
