package com.book.secondhand.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InventoryVO {
    private Long id;
    private String code;
    private Long bookInfoId;
    private String bookTitle;
    private String isbn;
    private String author;
    private Long agentId;
    private String agentName;
    private Integer quality;
    private String qualityLabel;
    private Integer status;
    private String statusLabel;
    private BigDecimal cost;
    private BigDecimal salePrice;
    private String warehouseCode;
    private String warehouseName;
    private String shelfCode;
    private String shelfName;
    private String location;
    private Long creatorId;
    private String creatorName;
    private String remark;
    private LocalDateTime inboundTime;
    private LocalDateTime createTime;
}
