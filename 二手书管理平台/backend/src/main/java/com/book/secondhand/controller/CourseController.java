package com.book.secondhand.controller;

import com.book.secondhand.common.Result;
import com.book.secondhand.entity.*;
import com.book.secondhand.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    // ======== 学院 ========
    @GetMapping("/colleges")
    public Result<List<College>> listColleges() {
        return Result.success(courseService.listColleges());
    }

    @PostMapping("/college")
    public Result<College> addCollege(@RequestBody College college) {
        return Result.success(courseService.addCollege(college));
    }

    @DeleteMapping("/college/{id}")
    public Result<Void> deleteCollege(@PathVariable Long id) {
        courseService.deleteCollege(id);
        return Result.success();
    }

    // ======== 专业 ========
    @GetMapping("/majors")
    public Result<List<Major>> listMajors(@RequestParam(required = false) Long collegeId) {
        return Result.success(courseService.listMajors(collegeId));
    }

    @PostMapping("/major")
    public Result<Major> addMajor(@RequestBody Major major) {
        return Result.success(courseService.addMajor(major));
    }

    @DeleteMapping("/major/{id}")
    public Result<Void> deleteMajor(@PathVariable Long id) {
        courseService.deleteMajor(id);
        return Result.success();
    }

    // ======== 课程 ========
    @GetMapping("/courses")
    public Result<List<Course>> listCourses(@RequestParam(required = false) Long majorId) {
        return Result.success(courseService.listCourses(majorId));
    }

    @PostMapping("/course")
    public Result<Course> addCourse(@RequestBody Course course) {
        return Result.success(courseService.addCourse(course));
    }

    @DeleteMapping("/course/{id}")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return Result.success();
    }

    // ======== 课程教材关联 ========
    @GetMapping("/course-books")
    public Result<List<CourseBook>> listCourseBooks(@RequestParam Long courseId) {
        return Result.success(courseService.listCourseBooks(courseId));
    }

    @GetMapping("/course/{courseId}/books")
    public Result<List<BookInfo>> getBooksByCourse(@PathVariable Long courseId) {
        return Result.success(courseService.getBooksByCourseId(courseId));
    }

    @PostMapping("/course-book")
    public Result<CourseBook> addCourseBook(@RequestBody CourseBook courseBook) {
        return Result.success(courseService.addCourseBook(courseBook));
    }

    @DeleteMapping("/course-book/{id}")
    public Result<Void> deleteCourseBook(@PathVariable Long id) {
        courseService.deleteCourseBook(id);
        return Result.success();
    }
}
