package com.smart.education.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user")
public class User extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;

    private Integer role;

    private Integer status;

    private String realName;
    private String idCard;
    private String school;
    private String major;
    private String introduce;
    private String teacherQualification;
}
