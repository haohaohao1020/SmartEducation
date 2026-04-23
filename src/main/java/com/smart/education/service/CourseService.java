package com.smart.education.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.education.dto.CourseDTO;
import com.smart.education.dto.CourseQueryDTO;
import com.smart.education.entity.Course;

import java.util.List;

public interface CourseService extends IService<Course> {
    Page<Course> searchCourses(CourseQueryDTO queryDTO);
    Course getCourseDetail(Long id);
    void createCourse(CourseDTO courseDTO);
    void updateCourse(CourseDTO courseDTO);
    void deleteCourse(Long id);
    Page<Course> getTeacherCourses(Integer pageNum, Integer pageSize);
    List<Course> getCourseIdsByTeacher(Long teacherId);
}
