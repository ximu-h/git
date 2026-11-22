package com.study.web;

import com.study.dao.CourseDao;
import com.study.dao.CourseTemplateDao;
import com.study.dao.NoticeDao;
import com.study.dao.OperationLogDao;
import com.study.dao.PomodoroDao;
import com.study.dao.ReviewDao;
import com.study.dao.RoleDao;
import com.study.dao.StatsDao;
import com.study.dao.TagDao;
import com.study.dao.TaskDao;
import com.study.dao.UserDao;
import com.study.service.AuthService;
import com.study.service.CourseService;
import com.study.service.LogService;
import com.study.service.NoticeService;
import com.study.service.PomodoroService;
import com.study.service.ReviewService;
import com.study.service.RoleService;
import com.study.service.StatsService;
import com.study.service.TaskService;
import com.study.service.UserService;
import javax.sql.DataSource;
import org.apache.commons.dbcp2.BasicDataSource;

/**
 * 应用级对象容器，由 AppContextListener 创建并放入 ServletContext。
 * 所有 DAO 共享同一个 DBCP 连接池；Service 无状态，可被并发请求复用。
 */
public class AppContext {

    public static final String ATTRIBUTE = "app";

    private final BasicDataSource dataSource;
    private final AuthService authService;
    private final UserService userService;
    private final TaskService taskService;
    private final ReviewService reviewService;
    private final CourseService courseService;
    private final PomodoroService pomodoroService;
    private final StatsService statsService;
    private final NoticeService noticeService;
    private final LogService logService;
    private final RoleService roleService;

    public AppContext(BasicDataSource dataSource) {
        this.dataSource = dataSource;
        UserDao userDao = new UserDao(dataSource);
        RoleDao roleDao = new RoleDao(dataSource);
        CourseDao courseDao = new CourseDao(dataSource);
        CourseTemplateDao templateDao = new CourseTemplateDao(dataSource);
        TaskDao taskDao = new TaskDao(dataSource);
        ReviewDao reviewDao = new ReviewDao(dataSource);
        TagDao tagDao = new TagDao(dataSource);
        PomodoroDao pomodoroDao = new PomodoroDao(dataSource);
        NoticeDao noticeDao = new NoticeDao(dataSource);
        OperationLogDao logDao = new OperationLogDao(dataSource);
        StatsDao statsDao = new StatsDao(dataSource);

        this.authService = new AuthService(dataSource, userDao, roleDao);
        this.userService = new UserService(dataSource, userDao, roleDao);
        this.taskService = new TaskService(dataSource, taskDao, courseDao, tagDao, reviewDao);
        this.reviewService = new ReviewService(dataSource, taskDao, reviewDao, userDao);
        this.courseService = new CourseService(dataSource, courseDao, templateDao);
        this.pomodoroService = new PomodoroService(dataSource, pomodoroDao, taskDao);
        this.statsService = new StatsService(dataSource, statsDao, taskDao, reviewDao, pomodoroDao,
                userDao, tagDao, courseDao, logDao);
        this.noticeService = new NoticeService(dataSource, noticeDao);
        this.logService = new LogService(dataSource, logDao);
        this.roleService = new RoleService(dataSource, roleDao);
    }

    public DataSource getDataSource() {
        return dataSource;
    }

    public AuthService auth() {
        return authService;
    }

    public UserService users() {
        return userService;
    }

    public TaskService tasks() {
        return taskService;
    }

    public ReviewService reviews() {
        return reviewService;
    }

    public CourseService courses() {
        return courseService;
    }

    public PomodoroService pomodoro() {
        return pomodoroService;
    }

    public StatsService stats() {
        return statsService;
    }

    public NoticeService notices() {
        return noticeService;
    }

    public LogService logs() {
        return logService;
    }

    public RoleService roles() {
        return roleService;
    }

    public void close() {
        try {
            dataSource.close();
        } catch (Exception ignored) {
            // 容器关闭阶段忽略连接池关闭异常
        }
    }
}
