package com.study.web.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 会话监听器：维护在线会话数量，供管理端看板展示。
 */
@WebListener
public class SessionListener implements HttpSessionListener {

    public static final String ONLINE_COUNT = "onlineCount";

    @Override
    public void sessionCreated(HttpSessionEvent event) {
        ServletContext context = event.getSession().getServletContext();
        online(context).incrementAndGet();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        ServletContext context = event.getSession().getServletContext();
        AtomicInteger counter = online(context);
        counter.updateAndGet(value -> Math.max(0, value - 1));
    }

    public static int current(ServletContext context) {
        Object value = context.getAttribute(ONLINE_COUNT);
        return value instanceof AtomicInteger counter ? counter.get() : 0;
    }

    private AtomicInteger online(ServletContext context) {
        synchronized (context) {
            Object value = context.getAttribute(ONLINE_COUNT);
            if (value instanceof AtomicInteger counter) {
                return counter;
            }
            AtomicInteger counter = new AtomicInteger();
            context.setAttribute(ONLINE_COUNT, counter);
            return counter;
        }
    }
}
