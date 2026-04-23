package com.smart.education.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("course_category")
public class CourseCategory extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long subjectCategoryId;
    private String name;
    private String icon;
    private Integer sort;
    private Integer status;
}
