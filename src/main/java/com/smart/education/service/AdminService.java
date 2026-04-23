package com.smart.education.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.education.entity.Course;
import com.smart.education.entity.CourseCategory;
import com.smart.education.entity.SubjectCategory;
import com.smart.education.entity.User;

import java.util.Map;

public interface AdminService {
    Page<User> getUserPage(Integer pageNum, Integer pageSize, String keyword, Integer role, Integer status);
    User getUserDetail(Long id);
    void updateUserStatus(Long id, Integer status);
    void updateUserInfo(User user);

    Page<Course> getCoursePage(Integer pageNum, Integer pageSize, String keyword, Integer status, Integer auditStatus);
    void auditCourse(Long courseId, Integer auditStatus, String auditRemark);
    void updateCourseStatus(Long courseId, Integer status);

    Page<SubjectCategory> getSubjectCategoryPage(Integer pageNum, Integer pageSize);
    void createSubjectCategory(SubjectCategory category);
    void updateSubjectCategory(SubjectCategory category);
    void deleteSubjectCategory(Long id);

    Page<CourseCategory> getCourseCategoryPage(Integer pageNum, Integer pageSize, Long subjectCategoryId);
    void createCourseCategory(CourseCategory category);
    void updateCourseCategory(CourseCategory category);
    void deleteCourseCategory(Long id);

    Map<String, Object> getStatistics();
}
