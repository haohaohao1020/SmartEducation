package com.smart.education.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smart.education.common.Result;
import com.smart.education.dto.CourseDTO;
import com.smart.education.dto.CourseQueryDTO;
import com.smart.education.entity.Course;
import com.smart.education.service.CourseService;
import com.smart.education.service.EnrollmentService;
import com.smart.education.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/course")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private FavoriteService favoriteService;

    @GetMapping("/public/search")
    public Result<Page<Course>> searchCourses(CourseQueryDTO queryDTO) {
        Page<Course> page = courseService.searchCourses(queryDTO);
        return Result.success(page);
    }

    @GetMapping("/public/detail/{id}")
    public Result<Course> getCourseDetail(@PathVariable Long id) {
        Course course = courseService.getCourseDetail(id);
        return Result.success(course);
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getCourseDetailWithStatus(@PathVariable Long id) {
        Course course = courseService.getCourseDetail(id);
        Map<String, Object> data = new HashMap<>();
        data.put("course", course);
        data.put("isEnrolled", enrollmentService.isEnrolled(id));
        data.put("isFavorited", favoriteService.isFavorited(id));
        return Result.success(data);
    }

    @PostMapping("/create")
    public Result<Void> createCourse(@RequestBody CourseDTO courseDTO) {
        courseService.createCourse(courseDTO);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> updateCourse(@RequestBody CourseDTO courseDTO) {
        courseService.updateCourse(courseDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return Result.success();
    }

    @GetMapping("/teacher/list")
    public Result<Page<Course>> getTeacherCourses(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Course> page = courseService.getTeacherCourses(pageNum, pageSize);
        return Result.success(page);
    }
}
