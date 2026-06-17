package com.example.common.aop;

import java.lang.annotation.*;

/**
 * 权限校验注解
 * 标记在方法或类上，表示需要指定权限才能访问
 *
 * @author example
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {

    /**
     * 需要的权限列表
     *
     * @return 权限列表
     */
    String[] value() default {};

    /**
     * 多个权限的逻辑关系
     *
     * @return 逻辑关系，AND表示需要同时拥有所有权限，OR表示拥有任一权限即可
     */
    Logical logical() default Logical.OR;

    /**
     * 提示消息
     *
     * @return 提示消息
     */
    String message() default "无权限访问";

    /**
     * 逻辑关系枚举
     */
    enum Logical {
        /**
         * 且，需要同时拥有所有权限
         */
        AND,

        /**
         * 或，拥有任一权限即可
         */
        OR
    }
}