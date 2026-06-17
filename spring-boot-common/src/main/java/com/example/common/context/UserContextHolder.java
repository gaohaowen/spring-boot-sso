package com.example.common.context;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户上下文持有者
 * 基于 ThreadLocal 存储当前登录用户信息
 */
public class UserContextHolder {

    private static final ThreadLocal<Map<String, Object>> CONTEXT = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        getContext().put("userId", userId);
    }

    public static Long getUserId() {
        Object userId = getContext().get("userId");
        if (userId instanceof Long) {
            return (Long) userId;
        }
        return null;
    }

    public static void setUsername(String username) {
        getContext().put("username", username);
    }

    public static String getUsername() {
        return (String) getContext().get("username");
    }

    public static void setRoles(String roles) {
        getContext().put("roles", roles);
    }

    public static String getRoles() {
        return (String) getContext().get("roles");
    }

    public static void set(String key, Object value) {
        getContext().put(key, value);
    }

    public static Object get(String key) {
        return getContext().get(key);
    }

    public static Map<String, Object> getContext() {
        Map<String, Object> map = CONTEXT.get();
        if (map == null) {
            map = new HashMap<>();
            CONTEXT.set(map);
        }
        return map;
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
