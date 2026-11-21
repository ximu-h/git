package com.study.dao;

import com.study.entity.OperationLog;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

/**
 * 操作日志数据访问。
 */
public class OperationLogDao extends DaoSupport {

    public OperationLogDao(DataSource dataSource) {
        super(dataSource);
    }

    public void insert(OperationLog log) {
        insert("""
                INSERT INTO operation_log (user_id, username, role_code, module, action, method,
                                           uri, params, ip, status_code, success, duration_ms, create_time)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, log.getUserId(), log.getUsername(), log.getRoleCode(), log.getModule(),
                log.getAction(), log.getMethod(), log.getUri(), log.getParams(), log.getIp(),
                log.getStatusCode(), log.getSuccess(), log.getDurationMs(),
                log.getCreateTime() == null ? LocalDateTime.now() : log.getCreateTime());
    }

    public List<OperationLog> findPage(String module, String keyword, Integer success, int offset, int size) {
        List<Object> params = new ArrayList<>();
        String where = buildWhere(module, keyword, success, params);
        params.add(size);
        params.add(offset);
        return queryList("SELECT * FROM operation_log " + where
                + " ORDER BY id DESC LIMIT ? OFFSET ?", OperationLog.class, params.toArray());
    }

    public long count(String module, String keyword, Integer success) {
        List<Object> params = new ArrayList<>();
        String where = buildWhere(module, keyword, success, params);
        return queryCount("SELECT COUNT(*) FROM operation_log " + where, params.toArray());
    }

    private String buildWhere(String module, String keyword, Integer success, List<Object> params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        if (module != null && !module.isBlank()) {
            where.append(" AND module = ?");
            params.add(module);
        }
        if (keyword != null && !keyword.isBlank()) {
            where.append(" AND (username LIKE ? OR action LIKE ? OR uri LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (success != null && success >= 0) {
            where.append(" AND success = ?");
            params.add(success);
        }
        return where.toString();
    }

    public List<OperationLog> findRecent(int limit) {
        return queryList("SELECT * FROM operation_log ORDER BY id DESC LIMIT ?", OperationLog.class, limit);
    }

    public long countToday() {
        return queryCount("SELECT COUNT(*) FROM operation_log WHERE DATE(create_time) = CURDATE()");
    }

    public long countAll() {
        return queryCount("SELECT COUNT(*) FROM operation_log");
    }

    public List<Map<String, Object>> dailyCount(int days) {
        return queryMaps("""
                SELECT DATE(create_time) AS day, COUNT(*) AS total
                FROM operation_log
                WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL ? DAY)
                GROUP BY DATE(create_time)
                ORDER BY day
                """, days - 1);
    }

    public int deleteBefore(LocalDateTime time) {
        return update("DELETE FROM operation_log WHERE create_time < ?", time);
    }
}
