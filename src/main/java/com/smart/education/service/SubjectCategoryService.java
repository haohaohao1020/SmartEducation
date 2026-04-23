package com.smart.education.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.education.entity.SubjectCategory;

import java.util.List;

public interface SubjectCategoryService extends IService<SubjectCategory> {
    List<SubjectCategory> getEnabledList();
}
