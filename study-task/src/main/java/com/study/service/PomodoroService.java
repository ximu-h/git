package com.study.service;

import com.study.common.BusinessException;
import com.study.common.Tx;
import com.study.dao.PomodoroDao;
import com.study.dao.TaskDao;
import com.study.entity.PomodoroSession;
import com.study.entity.StudyTask;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import javax.sql.DataSource;

/**
 * 番茄专注业务。一次只允许一个进行中的专注；
 * 页面加载时会自动结算已经到期的专注，避免用户关闭页面后记录一直停留在 RUNNING。
 */
public class PomodoroService {

    private final DataSource dataSource;
    private final PomodoroDao pomodoroDao;
    private final TaskDao taskDao;

    public PomodoroService(DataSource dataSource, PomodoroDao pomodoroDao, TaskDao taskDao) {
        this.dataSource = dataSource;
        this.pomodoroDao = pomodoroDao;
        this.taskDao = taskDao;
    }

    public PomodoroSession current(long userId) {
        PomodoroSession session = pomodoroDao.findRunning(userId);
        if (session == null) {
            return null;
        }
        if (session.getEndTime() != null && !session.getEndTime().isAfter(LocalDateTime.now())) {
            complete(userId, session, session.getEndTime());
            return null;
        }
        return session;
    }

    public PomodoroSession start(long userId, Long taskId, Integer durationMin) {
        int minutes = durationMin == null ? 25 : durationMin;
        if (minutes < 5 || minutes > 180) {
            throw new BusinessException("专注时长需在 5-180 分钟之间");
        }
        if (pomodoroDao.findRunning(userId) != null) {
            throw new BusinessException("已有进行中的专注，请先结束或取消");
        }
        if (taskId != null && taskId > 0) {
            StudyTask task = taskDao.findById(taskId);
            if (task == null || task.getStudentId() != userId) {
                throw new BusinessException("关联任务不存在或无权使用");
            }
        } else {
            taskId = null;
        }
        long id = pomodoroDao.start(userId, taskId, minutes);
        return pomodoroDao.findById(id);
    }

    public void finish(long userId, long sessionId) {
        PomodoroSession session = pomodoroDao.findById(sessionId);
        requireRunning(userId, session);
        LocalDateTime now = LocalDateTime.now();
        long elapsed = Duration.between(session.getStartTime(), now).toMinutes();
        int actual = (int) Math.max(1, Math.min(elapsed, session.getDurationMin()));
        complete(userId, session, now, actual);
    }

    public void cancel(long userId, long sessionId) {
        PomodoroSession session = pomodoroDao.findById(sessionId);
        requireRunning(userId, session);
        if (pomodoroDao.cancel(sessionId, userId) == 0) {
            throw new BusinessException("专注已结束，无法取消");
        }
    }

    private void complete(long userId, PomodoroSession session, LocalDateTime endTime) {
        complete(userId, session, endTime, session.getDurationMin());
    }

    private void complete(long userId, PomodoroSession session, LocalDateTime endTime, int actualMinutes) {
        Tx.run(dataSource, connection -> {
            int rows = pomodoroDao.finish(connection, session.getId(), userId, endTime);
            if (rows > 0 && session.getTaskId() != null) {
                taskDao.addActualMinutes(connection, session.getTaskId(), actualMinutes);
            }
            return rows;
        });
    }

    private void requireRunning(long userId, PomodoroSession session) {
        if (session == null || session.getUserId() != userId) {
            throw new BusinessException("专注记录不存在或无权操作", 404);
        }
        if (!"RUNNING".equals(session.getStatus())) {
            throw new BusinessException("该专注已结束");
        }
    }

    public List<PomodoroSession> recent(long userId, int limit) {
        return pomodoroDao.findRecent(userId, limit);
    }

    public long totalMinutes(long userId) {
        return pomodoroDao.sumCompletedMinutes(userId);
    }

    public long todayMinutes(long userId) {
        return pomodoroDao.sumTodayMinutes(userId);
    }

    public long completedCount(long userId) {
        return pomodoroDao.countCompleted(userId);
    }
}
