package com.example.common.aop;

import java.lang.annotation.*;

/**
 * 角色校验注解
 * 标记在方法或类上，表示需要指定角色才能访问
 *
 * @author example
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresRole {

    /**
     * 需要的角色列表
     *
     * @return 角色列表
     */
    String[] value() default {};

    /**
     * 多个角色的逻辑关系
     *
     * @return 逻辑关系，AND表示需要同时拥有所有角色，OR表示拥有任一角色即可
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
         * 且，需要同时拥有所有角色
         */
        AND,

        /**
         * 或，拥有任一角色即可
         */
        OR
    }
}