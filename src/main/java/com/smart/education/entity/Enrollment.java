package com.smart.education.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment")
public class Enrollment extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long studentId;
    private Long courseId;
    private BigDecimal price;
    private Integer status;
    private LocalDateTime enrollTime;
    private LocalDateTime completeTime;
    private Integer progress;
}
