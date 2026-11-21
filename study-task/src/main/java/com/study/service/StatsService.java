package com.study.service;

import com.study.common.JsonUtils;
import com.study.dao.CourseDao;
import com.study.dao.OperationLogDao;
import com.study.dao.PomodoroDao;
import com.study.dao.ReviewDao;
import com.study.dao.StatsDao;
import com.study.dao.TagDao;
import com.study.dao.TaskDao;
import com.study.dao.UserDao;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

/**
 * 统计业务：把 DAO 的明细行补齐成连续日期序列，并生成 ECharts 需要的 JSON。
 */
public class StatsService {

    private static final Map<String, String> STATUS_NAMES = Map.of(
            "TODO", "待办", "DOING", "进行中", "PENDING", "待审核",
            "APPROVED", "已通过", "REJECTED", "已驳回", "CANCELED", "已取消");

    private final StatsDao statsDao;
    private final TaskDao taskDao;
    private final ReviewDao reviewDao;
    private final PomodoroDao pomodoroDao;
    private final UserDao userDao;
    private final TagDao tagDao;
    private final CourseDao courseDao;
    private final OperationLogDao logDao;

    public StatsService(DataSource dataSource, StatsDao statsDao, TaskDao taskDao, ReviewDao reviewDao,
                        PomodoroDao pomodoroDao, UserDao userDao, TagDao tagDao, CourseDao courseDao,
                        OperationLogDao logDao) {
        this.statsDao = statsDao;
        this.taskDao = taskDao;
        this.reviewDao = reviewDao;
        this.pomodoroDao = pomodoroDao;
        this.userDao = userDao;
        this.tagDao = tagDao;
        this.courseDao = courseDao;
        this.logDao = logDao;
    }

    public Map<String, Object> studentStats(long studentId, int days) {
        Map<String, Object> model = new LinkedHashMap<>();
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String status : List.of("TODO", "DOING", "PENDING", "APPROVED", "REJECTED", "CANCELED")) {
            counts.put(status, taskDao.countByStudentAndStatus(studentId, status));
        }
        model.put("counts", counts);
        model.put("total", taskDao.countByStudent(studentId));
        model.put("approved", counts.get("APPROVED"));
        model.put("pending", counts.get("PENDING"));
        model.put("overdue", taskDao.countOverdue(studentId));
        model.put("focusMinutes", pomodoroDao.sumCompletedMinutes(studentId));
        model.put("todayMinutes", pomodoroDao.sumTodayMinutes(studentId));
        model.put("sessions", pomodoroDao.countCompleted(studentId));
        model.put("tags", tagDao.countByUser(studentId));
        model.put("courses", courseDao.countByStudent(studentId));
        model.put("statusJson", JsonUtils.toJson(statusDistribution(counts)));
        model.put("completedJson", JsonUtils.toJson(series(statsDao.dailyCompleted(studentId, days), days)));
        model.put("focusJson", JsonUtils.toJson(series(pomodoroDao.dailyMinutes(studentId, days), days)));
        model.put("courseFocusJson", JsonUtils.toJson(statsDao.courseFocusMinutes(studentId)));
        model.put("recentReviews", reviewDao.findRecentByStudent(studentId, 6));
        return model;
    }

    public Map<String, Object> teacherStats(long reviewerId, int days) {
        Map<String, Object> model = new LinkedHashMap<>();
        model.put("pendingCount", taskDao.countPending());
        model.put("reviewedByMe", reviewDao.countByReviewer(reviewerId));
        model.put("todayReviewed", reviewDao.countTodayByReviewer(reviewerId));
        model.put("approvedTotal", reviewDao.countByAction("APPROVE"));
        model.put("rejectedTotal", reviewDao.countByAction("REJECT"));
        model.put("totalReviews", reviewDao.countAll());
        model.put("reviewJson", JsonUtils.toJson(series(statsDao.reviewDaily(days), days)));
        model.put("actionJson", JsonUtils.toJson(actionDistribution()));
        model.put("ranking", statsDao.studentRanking(5));
        return model;
    }

    public Map<String, Object> adminStats(int days) {
        Map<String, Object> model = new LinkedHashMap<>();
        model.put("totalUsers", userDao.countAll());
        model.put("activeUsers", userDao.countActive());
        model.put("adminCount", userDao.countByRole("ADMIN"));
        model.put("teacherCount", userDao.countByRole("TEACHER"));
        model.put("studentCount", userDao.countByRole("STUDENT"));
        model.put("totalTasks", taskDao.countAll());
        model.put("pendingTasks", taskDao.countPending());
        model.put("totalReviews", reviewDao.countAll());
        model.put("todayTasks", statsDao.countTodayTasks());
        model.put("todayReviews", statsDao.countTodayReviews());
        model.put("todayFocus", statsDao.countTodayFocusMinutes());
        model.put("activeToday", statsDao.countActiveUsersToday());
        Map<String, Long> statusCounts = new LinkedHashMap<>();
        for (String status : List.of("TODO", "DOING", "PENDING", "APPROVED", "REJECTED", "CANCELED")) {
            statusCounts.put(status, taskDao.countByStatus(status));
        }
        model.put("statusJson", JsonUtils.toJson(statusDistribution(statusCounts)));
        model.put("reviewJson", JsonUtils.toJson(series(statsDao.reviewDaily(days), days)));
        model.put("userJson", JsonUtils.toJson(series(statsDao.dailyUsers(days), days)));
        model.put("ranking", statsDao.studentRanking(8));
        model.put("recentLogs", logDao.findRecent(8));
        return model;
    }

    private List<Map<String, Object>> statusDistribution(Map<String, Long> counts) {
        List<Map<String, Object>> data = new ArrayList<>();
        counts.forEach((status, total) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", STATUS_NAMES.getOrDefault(status, status));
            item.put("value", total);
            data.add(item);
        });
        return data;
    }

    private List<Map<String, Object>> actionDistribution() {
        List<Map<String, Object>> data = new ArrayList<>();
        for (Map<String, Object> row : statsDao.reviewActionCounts()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", "APPROVE".equals(String.valueOf(row.get("action"))) ? "审核通过" : "审核驳回");
            item.put("value", row.get("total"));
            data.add(item);
        }
        return data;
    }

    /** 把稀疏的按天统计补齐为连续序列。 */
    private Map<String, Object> series(List<Map<String, Object>> rows, int days) {
        Map<String, Long> byDay = new LinkedHashMap<>();
        LocalDate start = LocalDate.now().minusDays(days - 1L);
        for (int i = 0; i < days; i++) {
            byDay.put(start.plusDays(i).toString(), 0L);
        }
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                String day = String.valueOf(row.get("day"));
                if (byDay.containsKey(day)) {
                    byDay.put(day, ((Number) row.get("total")).longValue());
                }
            }
        }
        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        byDay.forEach((day, total) -> {
            labels.add(day.substring(5));
            values.add(total);
        });
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("labels", labels);
        result.put("values", values);
        return result;
    }
}
