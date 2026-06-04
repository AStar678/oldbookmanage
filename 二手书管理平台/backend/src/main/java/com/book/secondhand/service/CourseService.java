package com.book.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.secondhand.entity.*;
import com.book.secondhand.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;
    private final CourseMapper courseMapper;
    private final CourseBookMapper courseBookMapper;
    private final BookInfoMapper bookInfoMapper;

    // ======== 学院 ========
    public List<College> listColleges() {
        return collegeMapper.selectList(new LambdaQueryWrapper<College>().orderByAsc(College::getId));
    }

    public College addCollege(College college) {
        collegeMapper.insert(college);
        return college;
    }

    public void deleteCollege(Long id) {
        collegeMapper.deleteById(id);
    }

    // ======== 专业 ========
    public List<Major> listMajors(Long collegeId) {
        LambdaQueryWrapper<Major> wrapper = new LambdaQueryWrapper<>();
        if (collegeId != null) {
            wrapper.eq(Major::getCollegeId, collegeId);
        }
        wrapper.orderByAsc(Major::getId);
        return majorMapper.selectList(wrapper);
    }

    public Major addMajor(Major major) {
        majorMapper.insert(major);
        return major;
    }

    public void deleteMajor(Long id) {
        majorMapper.deleteById(id);
    }

    // ======== 课程 ========
    public List<Course> listCourses(Long majorId) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        if (majorId != null) {
            wrapper.eq(Course::getMajorId, majorId);
        }
        wrapper.orderByAsc(Course::getId);
        return courseMapper.selectList(wrapper);
    }

    public Course addCourse(Course course) {
        courseMapper.insert(course);
        return course;
    }

    public void deleteCourse(Long id) {
        courseMapper.deleteById(id);
        // 同时删除关联的教材
        courseBookMapper.delete(new LambdaQueryWrapper<CourseBook>().eq(CourseBook::getCourseId, id));
    }

    // ======== 课程-教材关联 ========
    public List<CourseBook> listCourseBooks(Long courseId) {
        LambdaQueryWrapper<CourseBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseBook::getCourseId, courseId);
        return courseBookMapper.selectList(wrapper);
    }

    public CourseBook addCourseBook(CourseBook courseBook) {
        courseBookMapper.insert(courseBook);
        return courseBook;
    }

    public void deleteCourseBook(Long id) {
        courseBookMapper.deleteById(id);
    }

    // 按课程ID获取关联的书籍列表
    public List<BookInfo> getBooksByCourseId(Long courseId) {
        List<CourseBook> links = courseBookMapper.selectList(
                new LambdaQueryWrapper<CourseBook>().eq(CourseBook::getCourseId, courseId)
        );
        List<Long> bookIds = links.stream().map(CourseBook::getBookInfoId).toList();
        if (bookIds.isEmpty()) return List.of();
        return bookInfoMapper.selectBatchIds(bookIds);
    }
}
