package com.smart.education.controller;

import com.smart.education.common.Result;
import com.smart.education.entity.CourseCategory;
import com.smart.education.entity.SubjectCategory;
import com.smart.education.service.CourseCategoryService;
import com.smart.education.service.SubjectCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private SubjectCategoryService subjectCategoryService;

    @Autowired
    private CourseCategoryService courseCategoryService;

    @GetMapping("/public/subject/list")
    public Result<List<SubjectCategory>> getSubjectList() {
        List<SubjectCategory> list = subjectCategoryService.getEnabledList();
        return Result.success(list);
    }

    @GetMapping("/public/course/list")
    public Result<List<CourseCategory>> getCourseList() {
        List<CourseCategory> list = courseCategoryService.getEnabledList();
        return Result.success(list);
    }

    @GetMapping("/public/course/by-subject/{subjectCategoryId}")
    public Result<List<CourseCategory>> getCourseListBySubject(@PathVariable Long subjectCategoryId) {
        List<CourseCategory> list = courseCategoryService.getBySubjectCategoryId(subjectCategoryId);
        return Result.success(list);
    }
}
