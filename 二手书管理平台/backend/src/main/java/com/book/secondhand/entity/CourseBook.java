package com.book.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("course_book")
public class CourseBook {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long courseId;
    private Long bookInfoId;
    private Integer isRequired;
    private LocalDateTime createTime;
}
