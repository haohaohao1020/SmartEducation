package com.smart.education.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CourseDTO {
    private Long id;
    private String courseName;
    private String description;
    private String cover;
    private String videoUrl;
    private Long subjectCategoryId;
    private Long courseCategoryId;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer status;
    private Integer duration;
}
