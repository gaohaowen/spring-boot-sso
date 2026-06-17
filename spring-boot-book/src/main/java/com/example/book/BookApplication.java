package com.example.book;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 图书管理服务启动类
 * 
 * OAuth 2.0 Resource Server 模块
 * 提供图书管理、借阅管理、分类管理、报表统计等功能
 * 
 * @author example
 * @version 1.0.0
 */
@EnableDiscoveryClient
@SpringBootApplication
@MapperScan("com.example.book.mapper")
public class BookApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookApplication.class, args);
    }

}