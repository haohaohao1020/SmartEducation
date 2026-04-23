package com.smart.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.education.entity.CourseCategory;
import com.smart.education.mapper.CourseCategoryMapper;
import com.smart.education.service.CourseCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseCategoryServiceImpl extends ServiceImpl<CourseCategoryMapper, CourseCategory> implements CourseCategoryService {

    @Override
    public List<CourseCategory> getEnabledList() {
        return this.list(new LambdaQueryWrapper<CourseCategory>()
                .eq(CourseCategory::getStatus, 1)
                .eq(CourseCategory::getDeleted, 0)
                .orderByAsc(CourseCategory::getSort));
    }

    @Override
    public List<CourseCategory> getBySubjectCategoryId(Long subjectCategoryId) {
        return this.list(new LambdaQueryWrapper<CourseCategory>()
                .eq(CourseCategory::getSubjectCategoryId, subjectCategoryId)
                .eq(CourseCategory::getStatus, 1)
                .eq(CourseCategory::getDeleted, 0)
                .orderByAsc(CourseCategory::getSort));
    }
}
