package com.example.common.log;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * 用于标记需要记录操作日志的方法
 *
 * @author example
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface LogOperation {

    /**
     * 操作模块
     *
     * @return 模块名称
     */
    String module() default "";

    /**
     * 操作类型
     *
     * @return 操作类型
     */
    OperationType type() default OperationType.OTHER;

    /**
     * 操作描述
     *
     * @return 操作描述
     */
    String description() default "";

    /**
     * 是否保存请求参数
     *
     * @return 是否保存
     */
    boolean saveRequestData() default true;

    /**
     * 是否保存响应结果
     *
     * @return 是否保存
     */
    boolean saveResponseData() default true;

    /**
     * 排除的请求参数字段
     *
     * @return 排除字段数组
     */
    String[] excludeRequestParams() default {};

    /**
     * 操作类型枚举
     */
    enum OperationType {
        /**
         * 新增
         */
        INSERT("新增"),

        /**
         * 修改
         */
        UPDATE("修改"),

        /**
         * 删除
         */
        DELETE("删除"),

        /**
         * 查询
         */
        SELECT("查询"),

        /**
         * 导出
         */
        EXPORT("导出"),

        /**
         * 导入
         */
        IMPORT("导入"),

        /**
         * 登录
         */
        LOGIN("登录"),

        /**
         * 登出
         */
        LOGOUT("登出"),

        /**
         * 其他
         */
        OTHER("其他");

        private final String description;

        OperationType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}