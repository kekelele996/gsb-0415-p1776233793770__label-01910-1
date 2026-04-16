package com.sleep.controller;

import com.sleep.annotation.Log;
import com.sleep.common.Result;
import com.sleep.dto.LoginDTO;
import com.sleep.dto.RegisterDTO;
import com.sleep.service.AuthService;
import com.sleep.util.PasswordUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Log(module = "认证", action = "用户登录")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    @PostMapping("/register")
    @Log(module = "认证", action = "用户注册")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success();
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo() {
        return Result.success(authService.getUserInfo());
    }

    @PutMapping("/password")
    @Log(module = "认证", action = "修改密码")
    public Result<Void> changePassword(@RequestBody Map<String, String> params) {
        authService.changePassword(params.get("oldPassword"), params.get("newPassword"));
        return Result.success();
    }

    @GetMapping("/public-key")
    public Result<String> getPublicKey() {
        return Result.success(PasswordUtil.getPublicKey());
    }
}
