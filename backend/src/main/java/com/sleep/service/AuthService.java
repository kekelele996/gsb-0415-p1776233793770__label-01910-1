package com.sleep.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sleep.common.BusinessException;
import com.sleep.dto.LoginDTO;
import com.sleep.dto.RegisterDTO;
import com.sleep.entity.User;
import com.sleep.mapper.UserMapper;
import com.sleep.util.JwtUtil;
import com.sleep.util.PasswordUtil;
import com.sleep.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public Map<String, Object> login(LoginDTO dto) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );
        
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        
        // 解密前端传来的密码
        String rawPassword = PasswordUtil.decryptPassword(dto.getPassword());
        
        if (!PasswordUtil.matches(rawPassword, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", buildUserInfo(user));
        
        log.info("用户登录成功: {}", user.getUsername());
        return result;
    }

    public void register(RegisterDTO dto) {
        // 检查用户名是否存在
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        // 解密密码
        String rawPassword = PasswordUtil.decryptPassword(dto.getPassword());
        
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(PasswordUtil.encode(rawPassword));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setRole(0);
        user.setStatus(1);
        
        userMapper.insert(user);
        log.info("用户注册成功: {}", user.getUsername());
    }

    public Map<String, Object> getUserInfo() {
        User user = SecurityUtil.getCurrentUser();
        return buildUserInfo(user);
    }

    public void changePassword(String oldPassword, String newPassword) {
        User user = SecurityUtil.getCurrentUser();
        
        String rawOldPassword = PasswordUtil.decryptPassword(oldPassword);
        if (!PasswordUtil.matches(rawOldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        String rawNewPassword = PasswordUtil.decryptPassword(newPassword);
        user.setPassword(PasswordUtil.encode(rawNewPassword));
        userMapper.updateById(user);
        
        log.info("用户修改密码成功: {}", user.getUsername());
    }

    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("nickname", user.getNickname());
        info.put("avatar", user.getAvatar());
        info.put("email", user.getEmail());
        info.put("phone", user.getPhone());
        info.put("role", user.getRole());
        return info;
    }
}
