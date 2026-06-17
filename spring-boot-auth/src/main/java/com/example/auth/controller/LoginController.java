package com.example.auth.controller;

import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.LoginResponse;
import com.example.auth.service.AuthService;
import com.example.common.result.Result;
import com.example.common.result.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器 (RESTful)
 *
 * 提供登录、登出、获取当前用户信息等 REST API
 *
 * @author example
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 用户注册
     *
     * @param loginRequest 注册请求参数
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("用户注册请求: username={}", loginRequest.getUsername());
        authService.register(loginRequest.getUsername(), loginRequest.getPassword(), null);
        return Result.success(null, "注册成功");
    }

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求参数
     * @param request      HTTP请求
     * @return JWT Token 等登录信息
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest,
                                       HttpServletRequest request) {
        log.info("用户登录请求: username={}", loginRequest.getUsername());
        LoginResponse response = authService.login(loginRequest, request);
        return Result.success(response, "登录成功");
    }

    /**
     * 用户登出
     *
     * @param request HTTP请求
     * @return 操作结果
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = extractToken(request);
        if (token != null) {
            authService.logout(token);
        }
        return Result.success(null, "登出成功");
    }

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/me")
    public Result<Map<String, Object>> getCurrentUser() {
        Map<String, Object> userInfo = authService.getCurrentUserInfo();
        if (userInfo == null || userInfo.isEmpty()) {
            return Result.fail(ResultCode.UNAUTHORIZED);
        }
        return Result.success(userInfo);
    }

    /**
     * 刷新 Token
     *
     * @param request HTTP请求
     * @return 新的 Token
     */
    @PostMapping("/refresh")
    public Result<LoginResponse> refreshToken(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) {
            return Result.fail(ResultCode.UNAUTHORIZED);
        }
        LoginResponse response = authService.refreshToken(token);
        return Result.success(response, "Token 刷新成功");
    }

    /**
     * 从请求头中提取 Token
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
