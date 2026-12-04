package com.study.common;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Web 层小工具：参数解析、转发/重定向、Flash 消息、CSRF、客户端 IP。
 */
public final class WebUtils {

    public static final String SESSION_USER = "loginUser";
    public static final String SESSION_PERMISSIONS = "permissions";
    public static final String SESSION_CSRF = "csrfToken";
    public static final String FLASH = "flash";
    /** 请求级失败标记：供操作日志过滤器区分“页面 200 但业务失败”。 */
    public static final String FLASH_ERROR = "flashError";

    private WebUtils() {
    }

    public static String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    public static String param(HttpServletRequest request, String name, String defaultValue) {
        String value = param(request, name);
        return value.isEmpty() ? defaultValue : value;
    }

    public static int intParam(HttpServletRequest request, String name, int defaultValue) {
        try {
            return Integer.parseInt(param(request, name));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static Long longParam(HttpServletRequest request, String name) {
        try {
            String raw = param(request, name);
            return raw.isEmpty() ? null : Long.valueOf(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static long requiredLong(HttpServletRequest request, String name, String label) {
        Long value = longParam(request, name);
        if (value == null) {
            throw new BusinessException(label + "参数不合法");
        }
        return value;
    }

    public static LocalDate dateParam(HttpServletRequest request, String name) {
        String raw = param(request, name);
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            throw new BusinessException("日期格式不正确，应为 yyyy-MM-dd");
        }
    }

    public static LocalDateTime dateTimeParam(HttpServletRequest request, String name) {
        String raw = param(request, name).replace(' ', 'T');
        if (raw.isEmpty()) {
            return null;
        }
        try {
            if (raw.length() == 16) {
                return LocalDateTime.parse(raw + ":00");
            }
            return LocalDateTime.parse(raw);
        } catch (DateTimeParseException e) {
            throw new BusinessException("时间格式不正确");
        }
    }

    public static void forward(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp");
        dispatcher.forward(request, response);
    }

    public static void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    public static void flash(HttpServletRequest request, String type, String message) {
        Map<String, String> flash = new LinkedHashMap<>();
        flash.put("type", type);
        flash.put("message", message);
        request.getSession().setAttribute(FLASH, flash);
        if ("error".equals(type) || "danger".equals(type)) {
            request.setAttribute(FLASH_ERROR, Boolean.TRUE);
        }
    }

    public static String csrfToken(HttpServletRequest request) {
        String token = (String) request.getSession().getAttribute(SESSION_CSRF);
        if (token == null) {
            token = UUID.randomUUID().toString().replace("-", "");
            request.getSession().setAttribute(SESSION_CSRF, token);
        }
        return token;
    }

    /** 只允许站内绝对路径，避免登录后的开放重定向。 */
    public static String safeRedirect(String target, String fallback) {
        if (target == null || target.isBlank()) {
            return fallback;
        }
        String value = target.trim();
        if (!value.startsWith("/") || value.startsWith("//") || value.contains("\\")) {
            return fallback;
        }
        return value;
    }

    public static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int comma = forwarded.indexOf(',');
            return (comma > 0 ? forwarded.substring(0, comma) : forwarded).trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    /** 日志参数脱敏：密码、令牌只保留占位符。 */
    public static String describeParams(HttpServletRequest request) {
        StringBuilder sb = new StringBuilder();
        request.getParameterMap().forEach((key, values) -> {
            if (key == null || "_csrf".equals(key)) {
                return;
            }
            String lower = key.toLowerCase();
            String value;
            if (lower.contains("password") || lower.contains("pwd") || lower.contains("token")) {
                value = "******";
            } else {
                value = String.join(",", values);
                if (value.length() > 100) {
                    value = value.substring(0, 100) + "…";
                }
            }
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(key).append('=').append(value);
        });
        if (sb.length() > 750) {
            return sb.substring(0, 750) + "…";
        }
        return sb.toString();
    }

    public static int pageParam(HttpServletRequest request) {
        int page = intParam(request, "page", 1);
        return Math.max(1, page);
    }

    public static int sizeParam(HttpServletRequest request, int defaultSize) {
        int size = intParam(request, "size", defaultSize);
        return Math.min(50, Math.max(5, size));
    }
}
