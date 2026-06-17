package com.example.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * CORS 跨域配置类
 * 配置允许跨域访问的规则
 *
 * @author example
 */
@Configuration
public class CorsConfig {

    /**
     * 是否允许跨域
     */
    @Value("${cors.enabled:true}")
    private Boolean enabled;

    /**
     * 允许的域名
     */
    @Value("${cors.allowed-origins:*}")
    private String allowedOrigins;

    /**
     * 允许的请求方法
     */
    @Value("${cors.allowed-methods:GET,POST,PUT,DELETE,OPTIONS}")
    private String allowedMethods;

    /**
     * 允许的请求头
     */
    @Value("${cors.allowed-headers:*}")
    private String allowedHeaders;

    /**
     * 是否允许携带凭证
     */
    @Value("${cors.allow-credentials:true}")
    private Boolean allowCredentials;

    /**
     * 预检请求缓存时间（秒）
     */
    @Value("${cors.max-age:3600}")
    private Long maxAge;

    /**
     * 配置 CORS 过滤器
     *
     * @return CorsFilter
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // 是否启用跨域
        if (!enabled) {
            return new CorsFilter(new UrlBasedCorsConfigurationSource());
        }

        // 允许的域名
        if ("*".equals(allowedOrigins)) {
            config.addAllowedOriginPattern("*");
        } else {
            for (String origin : allowedOrigins.split(",")) {
                config.addAllowedOrigin(origin.trim());
            }
        }

        // 允许的请求方法
        for (String method : allowedMethods.split(",")) {
            config.addAllowedMethod(method.trim());
        }

        // 允许的请求头
        if ("*".equals(allowedHeaders)) {
            config.addAllowedHeader("*");
        } else {
            for (String header : allowedHeaders.split(",")) {
                config.addAllowedHeader(header.trim());
            }
        }

        // 是否允许携带凭证
        config.setAllowCredentials(allowCredentials);

        // 预检请求缓存时间
        config.setMaxAge(maxAge);

        // 暴露的响应头
        config.addExposedHeader("Authorization");
        config.addExposedHeader("Content-Disposition");
        config.addExposedHeader("X-Request-Id");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}