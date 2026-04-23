package com.smart.education.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smart.education.common.Result;
import com.smart.education.entity.Enrollment;
import com.smart.education.service.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/enrollment")
public class EnrollmentController {

    @Autowired
    private EnrollmentService enrollmentService;

    @PostMapping("/enroll/{courseId}")
    public Result<Void> enroll(@PathVariable Long courseId) {
        enrollmentService.enroll(courseId);
        return Result.success("选课成功", null);
    }

    @PostMapping("/cancel/{courseId}")
    public Result<Void> cancelEnrollment(@PathVariable Long courseId) {
        enrollmentService.cancelEnrollment(courseId);
        return Result.success("取消选课成功", null);
    }

    @GetMapping("/my")
    public Result<Page<Enrollment>> getMyEnrollments(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Page<Enrollment> page = enrollmentService.getMyEnrollments(pageNum, pageSize, status);
        return Result.success(page);
    }

    @GetMapping("/check/{courseId}")
    public Result<Boolean> checkEnrollment(@PathVariable Long courseId) {
        boolean isEnrolled = enrollmentService.isEnrolled(courseId);
        return Result.success(isEnrolled);
    }
}
