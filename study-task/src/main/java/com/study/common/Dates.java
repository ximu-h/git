package com.study.common;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 日期格式化工具，供实体类的 *Text 只读属性调用，便于 JSP 使用 EL 输出。
 */
public final class Dates {

    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter INPUT_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private Dates() {
    }

    public static String format(LocalDate value) {
        return value == null ? "" : value.format(DATE);
    }

    public static String format(LocalDateTime value) {
        return value == null ? "" : value.format(DATE_TIME);
    }

    public static String input(LocalDateTime value) {
        return value == null ? "" : value.format(INPUT_DATE_TIME);
    }

    public static String formatDuration(int minutes) {
        if (minutes <= 0) {
            return "0 分钟";
        }
        int hours = minutes / 60;
        int rest = minutes % 60;
        if (hours == 0) {
            return rest + " 分钟";
        }
        return rest == 0 ? hours + " 小时" : hours + " 小时 " + rest + " 分钟";
    }
}
