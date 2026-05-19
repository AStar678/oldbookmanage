package com.book.secondhand.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InboundRequest {
    private Long bookInfoId;
    private Long agentId;
    private Integer quality;
    private BigDecimal cost;
    private String warehouseCode;
    private String shelfCode;
    private String location;
    private String remark;
}
