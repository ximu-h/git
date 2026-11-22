package com.study.web.listener;

import com.study.web.AppContext;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import org.apache.commons.dbcp2.BasicDataSource;

/**
 * 应用启动监听器：
 * 1) 读取 db.properties 创建 DBCP 连接池；
 * 2) 检查数据库脚本是否已执行；
 * 3) 首次启动写入演示数据；
 * 4) 构建 Service 容器并放入 ServletContext；
 * 5) 应用停止时关闭连接池。
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private AppContext appContext;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        Properties properties = loadProperties();
        BasicDataSource dataSource = createDataSource(properties);
        try {
            verifySchema(dataSource);
            seedIfEmpty(dataSource, context);
        } catch (SQLException e) {
            closeQuietly(dataSource);
            throw new IllegalStateException(
                    "数据库初始化失败。请确认 MySQL 已启动、study_task 库已创建，并先执行 sql/schema.sql。原因："
                            + e.getMessage(), e);
        }
        appContext = new AppContext(dataSource);
        context.setAttribute(AppContext.ATTRIBUTE, appContext);
        context.log("[学习任务管理系统] 启动完成，数据库 " + properties.getProperty("jdbc.url"));
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (appContext != null) {
            appContext.close();
            event.getServletContext().log("[学习任务管理系统] 连接池已关闭");
        }
    }

    private Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new IllegalStateException("未找到 db.properties");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("读取 db.properties 失败", e);
        }
        override(properties, "jdbc.url", "STUDY_DB_URL", "study.db.url");
        override(properties, "jdbc.username", "STUDY_DB_USER", "study.db.user");
        override(properties, "jdbc.password", "STUDY_DB_PASSWORD", "study.db.password");
        return properties;
    }

    private void override(Properties properties, String key, String envName, String systemName) {
        String value = System.getenv(envName);
        if (value == null || value.isBlank()) {
            value = System.getProperty(systemName);
        }
        if (value != null && !value.isBlank()) {
            properties.setProperty(key, value);
        }
    }

    private BasicDataSource createDataSource(Properties properties) {
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setDriverClassName(properties.getProperty("jdbc.driver", "com.mysql.cj.jdbc.Driver"));
        dataSource.setUrl(properties.getProperty("jdbc.url"));
        dataSource.setUsername(properties.getProperty("jdbc.username"));
        dataSource.setPassword(properties.getProperty("jdbc.password"));
        dataSource.setInitialSize(intValue(properties, "pool.initialSize", 3));
        dataSource.setMaxTotal(intValue(properties, "pool.maxTotal", 20));
        dataSource.setMinIdle(intValue(properties, "pool.minIdle", 3));
        dataSource.setMaxIdle(intValue(properties, "pool.maxIdle", 10));
        dataSource.setMaxWaitMillis(longValue(properties, "pool.maxWaitMillis", 5000));
        dataSource.setValidationQuery("SELECT 1");
        dataSource.setTestOnBorrow(true);
        dataSource.setTestWhileIdle(true);
        dataSource.setTimeBetweenEvictionRunsMillis(60_000);
        dataSource.setMinEvictableIdleTimeMillis(300_000);
        dataSource.setDefaultAutoCommit(true);
        dataSource.setPoolPreparedStatements(true);
        dataSource.setMaxOpenPreparedStatements(50);
        return dataSource;
    }

    private void verifySchema(BasicDataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeQuery("SELECT COUNT(*) FROM sys_role").close();
            statement.executeQuery("SELECT COUNT(*) FROM sys_permission").close();
        }
    }

    private void seedIfEmpty(BasicDataSource dataSource, ServletContext context) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM sys_user")) {
            if (result.next() && result.getLong(1) == 0) {
                DataInitializer.seed(dataSource);
                context.log("[学习任务管理系统] 已写入演示账号：admin/admin123、teacher01/123456、student01/123456");
            }
        }
    }

    private int intValue(Properties properties, String key, int fallback) {
        try {
            return Integer.parseInt(properties.getProperty(key, String.valueOf(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private long longValue(Properties properties, String key, long fallback) {
        try {
            return Long.parseLong(properties.getProperty(key, String.valueOf(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private void closeQuietly(BasicDataSource dataSource) {
        try {
            dataSource.close();
        } catch (SQLException ignored) {
            // 启动失败场景，关闭异常不覆盖原始错误
        }
    }
}
