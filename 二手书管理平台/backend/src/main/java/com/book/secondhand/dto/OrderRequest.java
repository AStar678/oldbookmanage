package com.book.secondhand.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {
    private String buyerName;
    private String buyerPhone;
    private String buyerAddress;
    private String remark;
    private List<OrderItemRequest> items;
}
