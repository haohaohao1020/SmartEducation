package com.smart.education.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.education.entity.Enrollment;

public interface EnrollmentService extends IService<Enrollment> {
    void enroll(Long courseId);
    void cancelEnrollment(Long courseId);
    Page<Enrollment> getMyEnrollments(Integer pageNum, Integer pageSize, Integer status);
    boolean isEnrolled(Long courseId);
}
