package com.study.service;

import com.study.common.PageResult;
import com.study.dao.OperationLogDao;
import com.study.entity.OperationLog;
import java.time.LocalDateTime;
import java.util.List;
import javax.sql.DataSource;

/**
 * 操作日志查询与清理。
 */
public class LogService {

    private final OperationLogDao logDao;

    public LogService(DataSource dataSource, OperationLogDao logDao) {
        this.logDao = logDao;
    }

    public PageResult<OperationLog> page(String module, String keyword, Integer success, int page, int size) {
        int safePage = Math.max(page, 1);
        long total = logDao.count(module, keyword, success);
        return PageResult.of(logDao.findPage(module, keyword, success, (safePage - 1) * size, size),
                total, safePage, size);
    }

    public void record(OperationLog log) {
        logDao.insert(log);
    }

    public List<OperationLog> recent(int limit) {
        return logDao.findRecent(limit);
    }

    public long countToday() {
        return logDao.countToday();
    }

    public long countAll() {
        return logDao.countAll();
    }

    public int cleanBefore(int days) {
        return logDao.deleteBefore(LocalDateTime.now().minusDays(Math.max(days, 7)));
    }
}
