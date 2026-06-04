package com.book.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.secondhand.entity.Course;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {
}
