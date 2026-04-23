package com.smart.education.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.education.dto.LoginDTO;
import com.smart.education.dto.RegisterDTO;
import com.smart.education.entity.User;

import java.util.List;

public interface UserService extends IService<User> {
    String login(LoginDTO loginDTO);
    void register(RegisterDTO registerDTO);
    User getByUsername(String username);
    Page<User> getUserPage(Integer pageNum, Integer pageSize, String keyword, Integer role, Integer status);
    void updateStatus(Long id, Integer status);
}
