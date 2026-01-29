package com.mall.parent.common;

/**
 * 线程隔离的用户信息上下文
 * 作用：在 Controller 的任何地方，直接调用 UserContext.getUserId() 就能拿到当前登录的用户ID
 */
public class UserContext {
    private static final ThreadLocal<Long> userHolder = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        userHolder.set(userId);
    }

    public static Long getUserId() {
        return userHolder.get();
    }

    public static void remove() {
        userHolder.remove();
    }
}