package com.book.secondhand.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemVO {
    private Long id;
    private Long inventoryId;
    private String bookTitle;
    private Integer quality;
    private String qualityLabel;
    private String code;
    private BigDecimal salePrice;
    private Integer quantity;
    private BigDecimal amount;
}
