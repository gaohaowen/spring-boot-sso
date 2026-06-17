package com.example.book.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

/**
 * OAuth2 Resource Server 配置类
 * 
 * 配置 JWT Token 解析和权限转换
 * 从 JWT Token 中提取用户权限信息
 * 
 * @author example
 * @version 1.0.0
 */
@Configuration
public class ResourceServerConfig {

    /**
     * JWT 认证转换器
     * 
     * 配置如何从 JWT Token 中提取权限信息
     * 默认从 "scope" 或 "scp" 声明中提取权限
     * 
     * @return JwtAuthenticationConverter JWT 认证转换器
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        // 设置权限前缀
        grantedAuthoritiesConverter.setAuthorityPrefix("SCOPE_");
        // 设置从 JWT 的哪个声明中获取权限
        grantedAuthoritiesConverter.setAuthoritiesClaimName("scope");

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        
        return jwtAuthenticationConverter;
    }

}