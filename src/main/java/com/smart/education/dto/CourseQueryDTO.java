package com.smart.education.dto;

import lombok.Data;

@Data
public class CourseQueryDTO {
    private String keyword;
    private Long subjectCategoryId;
    private Long courseCategoryId;
    private Long teacherId;
    private Integer status;
    private Integer auditStatus;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
