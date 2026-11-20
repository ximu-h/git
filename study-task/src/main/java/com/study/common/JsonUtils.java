package com.study.common;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * JSON 输出工具，用于统计图表与计时器接口。
 */
public final class JsonUtils {

    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    private JsonUtils() {
    }

    public static String toJson(Object data) {
        return GSON.toJson(data);
    }

    public static void write(HttpServletResponse response, Object data) throws IOException {
        write(response, HttpServletResponse.SC_OK, data);
    }

    public static void write(HttpServletResponse response, int status, Object data) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        try (PrintWriter writer = response.getWriter()) {
            writer.write(GSON.toJson(data));
        }
    }
}
