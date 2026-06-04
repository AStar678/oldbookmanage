package com.book.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("inventory")
public class Inventory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String code;
    private Long bookInfoId;
    private Long agentId;
    private Long recycleRequestId;
    private Integer quality;
    private Integer status;
    private BigDecimal cost;
    private BigDecimal salePrice;
    private String warehouseCode;
    private String shelfCode;
    private String location;
    private Long creatorId;
    private String remark;
    private LocalDateTime inboundTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
