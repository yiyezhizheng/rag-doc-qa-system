package com.hnust.rag.user.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hnust.rag.common.exception.BusinessException;
import com.hnust.rag.user.entity.User;
import com.hnust.rag.user.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {
    // 注册
    public void register(String username, String email, String password) {
        // 检查用户名是否已存在
        User existingUser = lambdaQuery().eq(User::getUsername, username).one();
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 加密密码
        String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());

        // 创建用户
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(encryptedPassword);
        user.setCreateTime(LocalDateTime.now());

        save(user);
    }

    // 登录
    public User login(String username, String password) {
        User user = lambdaQuery().eq(User::getUsername, username).one();
        if (user == null) {
            throw new BusinessException("用户名不存在");
        }

        String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!encryptedPassword.equals(user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        return user;
    }
}