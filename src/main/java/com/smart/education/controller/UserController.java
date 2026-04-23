package com.smart.education.controller;

import com.smart.education.common.Result;
import com.smart.education.entity.User;
import com.smart.education.service.UserService;
import com.smart.education.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/info")
    public Result<User> getUserInfo() {
        Long userId = UserContext.getUserId();
        User user = userService.getById(userId);
        user.setPassword(null);
        return Result.success(user);
    }

    @GetMapping("/role")
    public Result<Integer> getUserRole() {
        return Result.success(UserContext.getRole());
    }
}
