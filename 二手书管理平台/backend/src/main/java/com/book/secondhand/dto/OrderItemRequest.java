package com.book.secondhand.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemRequest {
    private Long inventoryId;
    private BigDecimal salePrice;
}
