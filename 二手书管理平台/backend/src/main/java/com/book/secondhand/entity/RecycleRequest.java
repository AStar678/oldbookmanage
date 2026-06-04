package com.book.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("recycle_request")
public class RecycleRequest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String sellerName;
    private String sellerPhone;
    private String bookTitle;
    private String isbn;
    private String author;
    private String publisher;
    private String category;
    private String photoUrl;
    private String usageCondition;
    private Integer status;       // 0-待审核 1-已通过(待确认) 2-已驳回 3-已确认 4-已付款 5-已入库
    private BigDecimal offerPrice;
    private String reviewComment;
    private Long reviewerId;
    private Integer paymentStatus; // 0-未付款 1-已付款
    private LocalDateTime paymentTime;
    private LocalDateTime confirmTime;
    private LocalDateTime reviewTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
