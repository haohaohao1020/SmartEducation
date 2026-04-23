package com.smart.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.education.entity.SubjectCategory;
import com.smart.education.mapper.SubjectCategoryMapper;
import com.smart.education.service.SubjectCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubjectCategoryServiceImpl extends ServiceImpl<SubjectCategoryMapper, SubjectCategory> implements SubjectCategoryService {

    @Override
    public List<SubjectCategory> getEnabledList() {
        return this.list(new LambdaQueryWrapper<SubjectCategory>()
                .eq(SubjectCategory::getStatus, 1)
                .eq(SubjectCategory::getDeleted, 0)
                .orderByAsc(SubjectCategory::getSort));
    }
}
