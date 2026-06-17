package com.example.common.aop;

import java.lang.annotation.*;

/**
 * 登录校验注解
 * 标记在方法或类上，表示需要登录才能访问
 *
 * @author example
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresLogin {

    /**
     * 提示消息
     *
     * @return 提示消息
     */
    String message() default "请先登录";
}