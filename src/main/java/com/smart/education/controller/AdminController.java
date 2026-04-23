package com.smart.education.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smart.education.common.Result;
import com.smart.education.entity.*;
import com.smart.education.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = adminService.getStatistics();
        return Result.success(statistics);
    }

    @GetMapping("/user/list")
    public Result<Page<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer status) {
        Page<User> page = adminService.getUserPage(pageNum, pageSize, keyword, role, status);
        return Result.success(page);
    }

    @GetMapping("/user/{id}")
    public Result<User> getUserDetail(@PathVariable Long id) {
        User user = adminService.getUserDetail(id);
        return Result.success(user);
    }

    @PutMapping("/user/status")
    public Result<Void> updateUserStatus(
            @RequestParam Long id,
            @RequestParam Integer status) {
        adminService.updateUserStatus(id, status);
        return Result.success();
    }

    @PutMapping("/user")
    public Result<Void> updateUserInfo(@RequestBody User user) {
        adminService.updateUserInfo(user);
        return Result.success();
    }

    @GetMapping("/course/list")
    public Result<Page<Course>> getCourseList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer auditStatus) {
        Page<Course> page = adminService.getCoursePage(pageNum, pageSize, keyword, status, auditStatus);
        return Result.success(page);
    }

    @PutMapping("/course/audit")
    public Result<Void> auditCourse(
            @RequestParam Long courseId,
            @RequestParam Integer auditStatus,
            @RequestParam(required = false) String auditRemark) {
        adminService.auditCourse(courseId, auditStatus, auditRemark);
        return Result.success();
    }

    @PutMapping("/course/status")
    public Result<Void> updateCourseStatus(
            @RequestParam Long courseId,
            @RequestParam Integer status) {
        adminService.updateCourseStatus(courseId, status);
        return Result.success();
    }

    @GetMapping("/category/subject/list")
    public Result<Page<SubjectCategory>> getSubjectCategoryList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "100") Integer pageSize) {
        Page<SubjectCategory> page = adminService.getSubjectCategoryPage(pageNum, pageSize);
        return Result.success(page);
    }

    @PostMapping("/category/subject")
    public Result<Void> createSubjectCategory(@RequestBody SubjectCategory category) {
        adminService.createSubjectCategory(category);
        return Result.success();
    }

    @PutMapping("/category/subject")
    public Result<Void> updateSubjectCategory(@RequestBody SubjectCategory category) {
        adminService.updateSubjectCategory(category);
        return Result.success();
    }

    @DeleteMapping("/category/subject/{id}")
    public Result<Void> deleteSubjectCategory(@PathVariable Long id) {
        adminService.deleteSubjectCategory(id);
        return Result.success();
    }

    @GetMapping("/category/course/list")
    public Result<Page<CourseCategory>> getCourseCategoryList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "100") Integer pageSize,
            @RequestParam(required = false) Long subjectCategoryId) {
        Page<CourseCategory> page = adminService.getCourseCategoryPage(pageNum, pageSize, subjectCategoryId);
        return Result.success(page);
    }

    @PostMapping("/category/course")
    public Result<Void> createCourseCategory(@RequestBody CourseCategory category) {
        adminService.createCourseCategory(category);
        return Result.success();
    }

    @PutMapping("/category/course")
    public Result<Void> updateCourseCategory(@RequestBody CourseCategory category) {
        adminService.updateCourseCategory(category);
        return Result.success();
    }

    @DeleteMapping("/category/course/{id}")
    public Result<Void> deleteCourseCategory(@PathVariable Long id) {
        adminService.deleteCourseCategory(id);
        return Result.success();
    }
}
