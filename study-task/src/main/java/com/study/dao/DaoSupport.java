package com.study.dao;

import com.study.common.DataAccessException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.RowProcessor;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.MapHandler;
import org.apache.commons.dbutils.handlers.MapListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;

/**
 * DAO 基类：封装 DBUtils QueryRunner 的查询、更新、插入与分页计数。
 * 所有 SQL 均使用 PreparedStatement 参数，杜绝 SQL 注入。
 */
public abstract class DaoSupport {

    protected final DataSource dataSource;
    protected final RowProcessor rowProcessor = new BasicRowProcessor(new LocalBeanProcessor());

    protected DaoSupport(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private QueryRunner runner(Connection connection) {
        return connection == null ? new QueryRunner(dataSource) : new QueryRunner();
    }

    private <T> T execute(String action, SqlSupplier<T> supplier) {
        try {
            return supplier.get();
        } catch (SQLException e) {
            throw new DataAccessException(action + "失败：" + e.getMessage(), e);
        }
    }

    @FunctionalInterface
    private interface SqlSupplier<T> {
        T get() throws SQLException;
    }

    protected <T> T queryOne(String sql, Class<T> type, Object... params) {
        return queryOne(null, sql, type, params);
    }

    protected <T> T queryOne(Connection connection, String sql, Class<T> type, Object... params) {
        return execute("查询单条记录", () -> {
            QueryRunner queryRunner = runner(connection);
            return connection == null
                    ? queryRunner.query(sql, new BeanHandler<>(type, rowProcessor), params)
                    : queryRunner.query(connection, sql, new BeanHandler<>(type, rowProcessor), params);
        });
    }

    protected <T> List<T> queryList(String sql, Class<T> type, Object... params) {
        return queryList(null, sql, type, params);
    }

    protected <T> List<T> queryList(Connection connection, String sql, Class<T> type, Object... params) {
        return execute("查询列表", () -> {
            QueryRunner queryRunner = runner(connection);
            return connection == null
                    ? queryRunner.query(sql, new BeanListHandler<>(type, rowProcessor), params)
                    : queryRunner.query(connection, sql, new BeanListHandler<>(type, rowProcessor), params);
        });
    }

    protected long queryCount(String sql, Object... params) {
        return queryCount(null, sql, params);
    }

    protected long queryCount(Connection connection, String sql, Object... params) {
        return execute("统计记录数", () -> {
            QueryRunner queryRunner = runner(connection);
            Object value = connection == null
                    ? queryRunner.query(sql, new ScalarHandler<>(), params)
                    : queryRunner.query(connection, sql, new ScalarHandler<>(), params);
            return value == null ? 0L : ((Number) value).longValue();
        });
    }

    protected Map<String, Object> queryMap(String sql, Object... params) {
        return execute("查询映射", () -> runner(null).query(sql, new MapHandler(), params));
    }

    protected List<Map<String, Object>> queryMaps(String sql, Object... params) {
        return execute("查询映射列表", () -> runner(null).query(sql, new MapListHandler(), params));
    }

    protected int update(String sql, Object... params) {
        return update(null, sql, params);
    }

    protected int update(Connection connection, String sql, Object... params) {
        return execute("更新数据", () -> {
            QueryRunner queryRunner = runner(connection);
            return connection == null
                    ? queryRunner.update(sql, params)
                    : queryRunner.update(connection, sql, params);
        });
    }

    protected long insert(String sql, Object... params) {
        return insert(null, sql, params);
    }

    protected long insert(Connection connection, String sql, Object... params) {
        return execute("插入数据", () -> {
            QueryRunner queryRunner = runner(connection);
            Object key = connection == null
                    ? queryRunner.insert(sql, new ScalarHandler<>(), params)
                    : queryRunner.insert(connection, sql, new ScalarHandler<>(), params);
            return key == null ? 0L : ((Number) key).longValue();
        });
    }
}
