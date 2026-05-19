package com.book.secondhand.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SalesOrderVO {
    private Long id;
    private String orderNo;
    private String buyerName;
    private String buyerPhone;
    private String buyerAddress;
    private String transactionCode;
    private BigDecimal totalAmount;
    private Integer status;
    private String statusLabel;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime payTime;
    private LocalDateTime shipTime;
    private LocalDateTime completeTime;
    private List<OrderItemVO> items;
}
