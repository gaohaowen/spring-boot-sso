package com.example.auth.service;

import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.LoginResponse;
import com.example.auth.entity.User;
import com.example.auth.repository.UserRepository;
import com.example.common.context.UserContextHolder;
import com.example.common.redis.RedisService;
import com.example.common.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 认证服务
 *
 * 处理用户认证相关逻辑：
 * 1. 用户登录验证
 * 2. 用户信息加载
 * 3. 用户注册
 * 4. 密码管理
 * 5. Token 管理
 *
 * @author example
 * @version 1.0.0
 */
@Service
public class AuthService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisService redisService;

    @Value("${jwt.expiration:86400000}")
    private Long jwtExpiration;

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求
     * @param request      HTTP请求
     * @return 登录响应（包含Token）
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest loginRequest, HttpServletRequest request) {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();

        log.info("用户登录: {}", username);

        // 查找用户
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("用户名或密码错误"));

        // 检查用户状态
        if (user.getStatus() != 1) {
            throw new IllegalArgumentException("用户已被禁用");
        }
        if (user.getDeleted() == 1) {
            throw new IllegalArgumentException("用户已被删除");
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        // 生成 Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateToken(user.getId(), user.getUsername(), jwtExpiration * 7);

        // 存入 Redis
        redisService.set("auth:token:" + user.getId(), token, jwtExpiration / 1000);

        // 设置用户上下文
        UserContextHolder.setUserId(user.getId());
        UserContextHolder.setUsername(user.getUsername());

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtExpiration / 1000);
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setRoles(Collections.singletonList("ROLE_USER"));

        log.info("用户登录成功: {}", username);
        return response;
    }

    /**
     * 用户登出
     *
     * @param token Token
     */
    public void logout(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }
        Long userId = jwtUtil.getUserId(token);
        if (userId != null) {
            // 删除 Redis 中的 Token
            redisService.delete("auth:token:" + userId);
            // 将 Token 加入黑名单
            Long remainingTime = jwtUtil.getRemainingTime(token);
            if (remainingTime > 0) {
                redisService.set("auth:blacklist:" + token, "1", remainingTime / 1000);
            }
            log.info("用户登出: userId={}", userId);
        }
        UserContextHolder.clear();
    }

    /**
     * 获取当前用户信息
     *
     * @return 用户信息
     */
    public Map<String, Object> getCurrentUserInfo() {
        Long userId = UserContextHolder.getUserId();
        String username = UserContextHolder.getUsername();

        if (userId == null && username == null) {
            return Collections.emptyMap();
        }

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("userId", userId);
        userInfo.put("username", username);

        if (username != null) {
            userRepository.findByUsername(username).ifPresent(user -> {
                userInfo.put("nickname", user.getNickname());
                userInfo.put("email", user.getEmail());
                userInfo.put("avatar", user.getAvatar());
                userInfo.put("roles", Collections.singletonList("ROLE_USER"));
            });
        }

        return userInfo;
    }

    /**
     * 刷新 Token
     *
     * @param token 原 Token
     * @return 新的登录响应
     */
    public LoginResponse refreshToken(String token) {
        if (!jwtUtil.validateToken(token)) {
            throw new IllegalArgumentException("Token 无效或已过期");
        }

        // 检查 Token 是否在黑名单中
        if (Boolean.TRUE.equals(redisService.hasKey("auth:blacklist:" + token))) {
            throw new IllegalArgumentException("Token 已被注销");
        }

        Long userId = jwtUtil.getUserId(token);
        String username = jwtUtil.getUsername(token);

        if (userId == null || username == null) {
            throw new IllegalArgumentException("Token 无效");
        }

        // 生成新 Token
        String newToken = jwtUtil.generateToken(userId, username);
        String newRefreshToken = jwtUtil.generateToken(userId, username, jwtExpiration * 7);

        // 更新 Redis
        redisService.set("auth:token:" + userId, newToken, jwtExpiration / 1000);

        LoginResponse response = new LoginResponse();
        response.setToken(newToken);
        response.setRefreshToken(newRefreshToken);
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtExpiration / 1000);
        response.setUsername(username);

        userRepository.findByUsername(username).ifPresent(user -> {
            response.setNickname(user.getNickname());
        });
        response.setRoles(Collections.singletonList("ROLE_USER"));

        log.info("Token 刷新成功: {}", username);
        return response;
    }

    /**
     * 根据用户名加载用户详情
     *
     * 实现 Spring Security 的 UserDetailsService 接口
     * 用于认证过程中加载用户信息
     *
     * @param username 用户名
     * @return 用户详情
     * @throws UsernameNotFoundException 用户不存在异常
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("加载用户信息: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        if (user.getStatus() != 1) {
            throw new UsernameNotFoundException("用户已被禁用: " + username);
        }
        if (user.getDeleted() == 1) {
            throw new UsernameNotFoundException("用户已被删除: " + username);
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")))
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(user.getStatus() != 1)
                .build();
    }

    /**
     * 用户注册
     *
     * @param username 用户名
     * @param password 密码
     * @param email    邮箱
     * @return 注册成功的用户
     */
    @Transactional
    public User register(String username, String password, String email) {
        log.info("用户注册: {}", username);

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在: " + username);
        }
        if (email != null && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("邮箱已被注册: " + email);
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setNickname(username);
        user.setStatus(1);
        user.setDeleted(0);

        return userRepository.save(user);
    }

    /**
     * 根据用户名查找用户
     *
     * @param username 用户名
     * @return 用户实体
     */
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * 根据邮箱查找用户
     *
     * @param email 邮箱
     * @return 用户实体
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * 更新用户密码
     *
     * @param username    用户名
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否更新成功
     */
    @Transactional
    public boolean updatePassword(String username, String oldPassword, String newPassword) {
        log.info("更新用户密码: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + username));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return false;
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }

    /**
     * 更新用户信息
     *
     * @param username 用户名
     * @param nickname 昵称
     * @param avatar   头像URL
     * @return 更新后的用户
     */
    @Transactional
    public User updateUserInfo(String username, String nickname, String avatar) {
        log.info("更新用户信息: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + username));

        if (nickname != null) {
            user.setNickname(nickname);
        }
        if (avatar != null) {
            user.setAvatar(avatar);
        }

        return userRepository.save(user);
    }

    /**
     * 禁用用户
     *
     * @param username 用户名
     */
    @Transactional
    public void disableUser(String username) {
        log.info("禁用用户: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + username));

        user.setStatus(0);
        userRepository.save(user);
    }

    /**
     * 启用用户
     *
     * @param username 用户名
     */
    @Transactional
    public void enableUser(String username) {
        log.info("启用用户: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + username));

        user.setStatus(1);
        userRepository.save(user);
    }
}
