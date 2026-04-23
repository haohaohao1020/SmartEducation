package com.smart.education.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("file_info")
public class FileInfo extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String originalName;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String fileUrl;
    private String storagePath;
    private Integer status;
}
