package com.example.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * OAuth 2.0 Authorization Server 启动类
 * 
 * 该模块作为 SSO 系统的认证中心，提供以下功能：
 * 1. OAuth 2.0 授权码流程 + PKCE
 * 2. OpenID Connect (OIDC) 支持
 * 3. JWT Token 签发
 * 4. 用户登录认证
 * 
 * @author example
 * @version 1.0.0
 */
@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = "com.example")
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
        System.out.println("========================================");
        System.out.println("  Authorization Server 启动成功!");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("========================================");
    }

}