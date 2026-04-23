package com.smart.education.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.education.dto.LoginDTO;
import com.smart.education.dto.RegisterDTO;
import com.smart.education.entity.User;
import com.smart.education.mapper.UserMapper;
import com.smart.education.service.UserService;
import com.smart.education.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public String login(LoginDTO loginDTO) {
        log.info("用户登录请求 - 用户名: {}", loginDTO.getUsername());

        User user = getByUsername(loginDTO.getUsername());

        if (user == null) {
            log.warn("登录失败 - 用户不存在: {}", loginDTO.getUsername());
            throw new IllegalArgumentException("用户不存在");
        }

        if (user.getStatus() == 0) {
            log.warn("登录失败 - 账号已被禁用: {}", loginDTO.getUsername());
            throw new IllegalArgumentException("账号已被禁用");
        }

        if (!BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
            log.warn("登录失败 - 密码错误: {}", loginDTO.getUsername());
            throw new IllegalArgumentException("密码错误");
        }

        if (loginDTO.getRole() != null && !loginDTO.getRole().equals(user.getRole())) {
            log.warn("登录失败 - 角色不匹配: {} 期望角色: {} 实际角色: {}", 
                    loginDTO.getUsername(), loginDTO.getRole(), user.getRole());
            throw new IllegalArgumentException("角色不匹配");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRole());

        String redisKey = "token:" + user.getId();
        redisTemplate.opsForValue().set(redisKey, token, 24, TimeUnit.HOURS);

        log.info("登录成功 - 用户ID: {}, 用户名: {}, 角色: {}", user.getId(), user.getUsername(), user.getRole());
        return token;
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        log.info("用户注册请求 - 用户名: {}", registerDTO.getUsername());

        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            log.warn("注册失败 - 两次密码输入不一致: {}", registerDTO.getUsername());
            throw new IllegalArgumentException("两次密码输入不一致");
        }

        User existUser = getByUsername(registerDTO.getUsername());
        if (existUser != null) {
            log.warn("注册失败 - 用户名已存在: {}", registerDTO.getUsername());
            throw new IllegalArgumentException("用户名已存在");
        }

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(BCrypt.hashpw(registerDTO.getPassword()));
        user.setNickname(StringUtils.hasText(registerDTO.getNickname()) ? registerDTO.getNickname() : registerDTO.getUsername());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setRole(1);
        user.setStatus(1);

        this.save(user);

        log.info("注册成功 - 用户ID: {}, 用户名: {}", user.getId(), user.getUsername());
    }

    @Override
    public User getByUsername(String username) {
        log.debug("根据用户名查询用户: {}", username);
        return this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getDeleted, 0));
    }

    @Override
    public Page<User> getUserPage(Integer pageNum, Integer pageSize, String keyword, Integer role, Integer status) {
        log.debug("分页查询用户列表 - 页码: {}, 每页数量: {}, 关键词: {}, 角色: {}, 状态: {}",
                pageNum, pageSize, keyword, role, status);

        int validPageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int validPageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;

        Page<User> page = new Page<>(validPageNum, validPageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getDeleted, 0)
                .ne(User::getRole, 3);

        if (StringUtils.hasText(keyword)) {
            log.debug("应用关键词过滤: {}", keyword);
            wrapper.and(w -> w
                    .like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getRealName, keyword)
            );
        }
        if (role != null) {
            log.debug("应用角色过滤: {}", role);
            wrapper.eq(User::getRole, role);
        }
        if (status != null) {
            log.debug("应用状态过滤: {}", status);
            wrapper.eq(User::getStatus, status);
        }

        wrapper.orderByDesc(User::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        log.info("更新用户状态 - 用户ID: {}, 状态: {}", id, status);

        User user = this.getById(id);
        if (user == null) {
            log.warn("更新用户状态失败 - 用户不存在: {}", id);
            throw new IllegalArgumentException("用户不存在");
        }
        if (user.getRole() == 3) {
            log.warn("更新用户状态失败 - 不能修改管理员状态: {}", id);
            throw new IllegalArgumentException("不能修改管理员状态");
        }

        user.setStatus(status);
        this.updateById(user);

        String redisKey = "token:" + id;
        redisTemplate.delete(redisKey);

        log.info("用户状态更新成功 - 用户ID: {}, 状态: {}, Token已清除", id, status);
    }
}
