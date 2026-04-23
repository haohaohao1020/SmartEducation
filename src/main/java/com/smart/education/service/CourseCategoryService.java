package com.smart.education.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.education.entity.CourseCategory;

import java.util.List;

public interface CourseCategoryService extends IService<CourseCategory> {
    List<CourseCategory> getEnabledList();
    List<CourseCategory> getBySubjectCategoryId(Long subjectCategoryId);
}
