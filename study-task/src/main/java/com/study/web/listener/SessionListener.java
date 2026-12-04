package com.study.web.listener;

import com.study.common.WebUtils;
import jakarta.servlet.ServletContext;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 会话监听器：维护已登录用户会话数量，供管理端看板展示。
 * 匿名访问登录页也会创建会话，因此不能按 sessionCreated 计数；
 * 只有写入/移除 loginUser 时才增减在线数。
 */
@WebListener
public class SessionListener implements HttpSessionListener, HttpSessionAttributeListener {

    public static final String ONLINE_COUNT = "onlineCount";
    private static final String ONLINE_SESSIONS = "onlineSessions";

    @Override
    public void sessionCreated(HttpSessionEvent event) {
        // 仅初始化计数器，匿名会话不计入在线用户。
        online(event.getSession().getServletContext());
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        unmark(event.getSession().getServletContext(), event.getSession().getId());
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent event) {
        if (WebUtils.SESSION_USER.equals(event.getName()) && event.getValue() != null) {
            mark(event.getSession().getServletContext(), event.getSession().getId());
        }
    }

    @Override
    public void attributeReplaced(HttpSessionBindingEvent event) {
        if (WebUtils.SESSION_USER.equals(event.getName()) && event.getValue() != null) {
            mark(event.getSession().getServletContext(), event.getSession().getId());
        }
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent event) {
        if (WebUtils.SESSION_USER.equals(event.getName())) {
            unmark(event.getSession().getServletContext(), event.getSession().getId());
        }
    }

    public static int current(ServletContext context) {
        Object value = context.getAttribute(ONLINE_COUNT);
        return value instanceof AtomicInteger counter ? counter.get() : 0;
    }

    private void mark(ServletContext context, String sessionId) {
        if (sessions(context).add(sessionId)) {
            online(context).incrementAndGet();
        }
    }

    private void unmark(ServletContext context, String sessionId) {
        if (sessions(context).remove(sessionId)) {
            online(context).updateAndGet(value -> Math.max(0, value - 1));
        }
    }

    @SuppressWarnings("unchecked")
    private Set<String> sessions(ServletContext context) {
        synchronized (context) {
            Object value = context.getAttribute(ONLINE_SESSIONS);
            if (value instanceof Set<?> set) {
                return (Set<String>) set;
            }
            Set<String> set = Collections.synchronizedSet(new HashSet<>());
            context.setAttribute(ONLINE_SESSIONS, set);
            return set;
        }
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
