package com.smart.education.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("course")
public class Course extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long teacherId;
    private String courseName;
    private String description;
    private String cover;
    private String videoUrl;
    private Long subjectCategoryId;
    private Long courseCategoryId;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer status;
    private Integer auditStatus;
    private String auditRemark;
    private Integer viewCount;
    private Integer enrollCount;
    private Integer favoriteCount;
    private Integer duration;
}
