package com.study.common;

import java.util.regex.Pattern;

/**
 * 公共字段格式校验：注册、管理员建号与个人资料更新共用，避免各入口规则不一致。
 */
public final class Validation {

    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final Pattern PHONE = Pattern.compile("[0-9+\\- ]{6,20}");

    private Validation() {
    }

    public static boolean email(String value) {
        return value == null || value.isBlank() || EMAIL.matcher(value.trim()).matches();
    }

    public static boolean phone(String value) {
        return value == null || value.isBlank() || PHONE.matcher(value.trim()).matches();
    }
}
