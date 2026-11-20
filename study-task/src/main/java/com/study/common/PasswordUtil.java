package com.study.common;

import org.mindrot.jbcrypt.BCrypt;

/**
 * BCrypt 密码工具。数据库只保存散列，不保存明文。
 */
public final class PasswordUtil {

    private static final int ROUNDS = 10;

    private PasswordUtil() {
    }

    public static String hash(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessException("密码不能为空");
        }
        return BCrypt.hashpw(raw, BCrypt.gensalt(ROUNDS));
    }

    public static boolean matches(String raw, String hashed) {
        if (raw == null || hashed == null || hashed.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(raw, hashed);
        } catch (IllegalArgumentException e) {
            // 历史数据或手工改库造成的非法散列，按校验失败处理
            return false;
        }
    }

    /** 仅用于开发阶段生成演示密码散列。 */
    public static void main(String[] args) {
        System.out.println(hash(args.length > 0 ? args[0] : "123456"));
    }
}
