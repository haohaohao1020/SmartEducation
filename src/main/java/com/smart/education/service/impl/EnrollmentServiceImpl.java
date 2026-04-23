package com.smart.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.education.entity.Course;
import com.smart.education.entity.Enrollment;
import com.smart.education.mapper.EnrollmentMapper;
import com.smart.education.service.CourseService;
import com.smart.education.service.EnrollmentService;
import com.smart.education.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class EnrollmentServiceImpl extends ServiceImpl<EnrollmentMapper, Enrollment> implements EnrollmentService {

    @Autowired
    private CourseService courseService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enroll(Long courseId) {
        Long studentId = UserContext.getUserId();

        if (isEnrolled(courseId)) {
            throw new IllegalArgumentException("已选过该课程");
        }

        Course course = courseService.getById(courseId);
        if (course == null || course.getDeleted() == 1) {
            throw new IllegalArgumentException("课程不存在");
        }
        if (course.getStatus() != 1 || course.getAuditStatus() != 1) {
            throw new IllegalArgumentException("课程未上架或未通过审核");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseId(courseId);
        enrollment.setPrice(course.getPrice());
        enrollment.setStatus(1);
        enrollment.setEnrollTime(LocalDateTime.now());
        enrollment.setProgress(0);

        this.save(enrollment);

        Course updateCourse = new Course();
        updateCourse.setId(courseId);
        updateCourse.setEnrollCount(course.getEnrollCount() + 1);
        courseService.updateById(updateCourse);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelEnrollment(Long courseId) {
        Long studentId = UserContext.getUserId();

        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enrollment::getStudentId, studentId)
                .eq(Enrollment::getCourseId, courseId)
                .eq(Enrollment::getDeleted, 0);

        Enrollment enrollment = this.getOne(wrapper);
        if (enrollment == null) {
            throw new IllegalArgumentException("未选该课程");
        }

        this.removeById(enrollment.getId());

        Course course = courseService.getById(courseId);
        if (course != null) {
            Course updateCourse = new Course();
            updateCourse.setId(courseId);
            updateCourse.setEnrollCount(Math.max(0, course.getEnrollCount() - 1));
            courseService.updateById(updateCourse);
        }
    }

    @Override
    public Page<Enrollment> getMyEnrollments(Integer pageNum, Integer pageSize, Integer status) {
        Long studentId = UserContext.getUserId();
        int validPageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int validPageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        Page<Enrollment> page = new Page<>(validPageNum, validPageSize);
        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enrollment::getStudentId, studentId)
                .eq(Enrollment::getDeleted, 0);

        if (status != null) {
            wrapper.eq(Enrollment::getStatus, status);
        }

        wrapper.orderByDesc(Enrollment::getEnrollTime);
        return this.page(page, wrapper);
    }

    @Override
    public boolean isEnrolled(Long courseId) {
        Long studentId = UserContext.getUserId();
        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enrollment::getStudentId, studentId)
                .eq(Enrollment::getCourseId, courseId)
                .eq(Enrollment::getDeleted, 0);
        return this.count(wrapper) > 0;
    }
}
