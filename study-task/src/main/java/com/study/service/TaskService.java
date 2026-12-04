package com.study.service;

import com.study.common.BusinessException;
import com.study.common.PageResult;
import com.study.common.Tx;
import com.study.dao.CourseDao;
import com.study.dao.ReviewDao;
import com.study.dao.TagDao;
import com.study.dao.TaskDao;
import com.study.entity.Course;
import com.study.entity.StudyTask;
import com.study.entity.Tag;
import com.study.entity.TaskReview;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

/**
 * 学习任务业务。状态机：
 * TODO → DOING → PENDING → APPROVED / REJECTED；REJECTED 可重新开始或直接再次提交；
 * TODO/DOING/REJECTED → CANCELED；APPROVED 与 CANCELED 为终态。
 */
public class TaskService {

    public record TaskDetail(StudyTask task, List<Tag> tags, List<TaskReview> reviews) {
    }

    private final DataSource dataSource;
    private final TaskDao taskDao;
    private final CourseDao courseDao;
    private final TagDao tagDao;
    private final ReviewDao reviewDao;

    public TaskService(DataSource dataSource, TaskDao taskDao, CourseDao courseDao,
                       TagDao tagDao, ReviewDao reviewDao) {
        this.dataSource = dataSource;
        this.taskDao = taskDao;
        this.courseDao = courseDao;
        this.tagDao = tagDao;
        this.reviewDao = reviewDao;
    }

    public PageResult<StudyTask> page(long studentId, String keyword, String status, Long courseId,
                                      String priority, int page, int size) {
        int safePage = Math.max(page, 1);
        String safeStatus = allowedStatus(status) ? status : null;
        long total = taskDao.countPage(studentId, keyword, safeStatus, courseId, priority);
        List<StudyTask> list = taskDao.findPage(studentId, keyword, safeStatus, courseId, priority,
                (safePage - 1) * size, size);
        return PageResult.of(list, total, safePage, size);
    }

    public StudyTask findOwned(long taskId, long studentId) {
        StudyTask task = taskDao.findById(taskId);
        if (task == null || task.getStudentId() != studentId) {
            throw new BusinessException("任务不存在或无权访问", 404);
        }
        return task;
    }

    public TaskDetail detailForStudent(long taskId, long studentId) {
        StudyTask task = findOwned(taskId, studentId);
        return new TaskDetail(task, tagDao.findByTask(taskId), reviewDao.findByTask(taskId));
    }

    public TaskDetail detailForReview(long taskId) {
        StudyTask task = taskDao.findById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在", 404);
        }
        return new TaskDetail(task, tagDao.findByTask(taskId), reviewDao.findByTask(taskId));
    }

    public List<Course> courses(long studentId) {
        return courseDao.findByStudent(studentId);
    }

    public List<Tag> tags(long studentId) {
        return tagDao.findByUser(studentId);
    }

    public long create(long studentId, String title, String description, String priority,
                       Long courseId, LocalDate planDate, LocalDateTime dueTime, Integer estimateMin,
                       List<Long> tagIds) {
        StudyTask task = new StudyTask();
        task.setStudentId(studentId);
        task.setPublisherId(studentId);
        task.setOrigin("STUDENT");
        task.setTitle(requireTitle(title));
        task.setDescription(blankToNull(description));
        task.setPriority(requirePriority(priority));
        task.setStatus("TODO");
        task.setCourseId(validCourse(courseId, studentId));
        task.setPlanDate(planDate == null ? LocalDate.now() : planDate);
        task.setDueTime(dueTime);
        task.setEstimateMin(normalizeEstimate(estimateMin));
        return Tx.run(dataSource, connection -> {
            long id = taskDao.insert(connection, task);
            tagDao.replaceTaskTags(connection, id, safeTagIds(studentId, tagIds));
            return id;
        });
    }

    /** 教师面向指定学生发布任务，学生只能执行、提交，不能编辑或删除。 */
    public long publish(long teacherId, long studentId, String title, String description, String priority,
                        Long courseId, LocalDate planDate, LocalDateTime dueTime, Integer estimateMin) {
        StudyTask task = new StudyTask();
        task.setStudentId(studentId);
        task.setPublisherId(teacherId);
        task.setOrigin("TEACHER");
        task.setTitle(requireTitle(title));
        task.setDescription(blankToNull(description));
        task.setPriority(requirePriority(priority));
        task.setStatus("TODO");
        task.setCourseId(validCourse(courseId, studentId));
        task.setPlanDate(planDate == null ? LocalDate.now() : planDate);
        task.setDueTime(dueTime);
        task.setEstimateMin(normalizeEstimate(estimateMin));
        return Tx.run(dataSource, connection -> taskDao.insert(connection, task));
    }

    public PageResult<StudyTask> publishedPage(long teacherId, String keyword, Long studentId,
                                               String status, int page, int size) {
        int safePage = Math.max(page, 1);
        String safeStatus = allowedStatus(status) ? status : null;
        long total = taskDao.countPublishedPage(teacherId, keyword, studentId, safeStatus);
        return PageResult.of(taskDao.findPublishedPage(teacherId, keyword, studentId, safeStatus,
                (safePage - 1) * size, size), total, safePage, size);
    }

    public void deletePublished(long taskId, long teacherId) {
        if (taskDao.softDeleteByPublisher(taskId, teacherId) == 0) {
            throw new BusinessException("任务不存在或不是由你发布");
        }
    }

    public StudyTask findPublished(long taskId, long teacherId) {
        StudyTask task = taskDao.findById(taskId);
        if (task == null || !task.isTeacherPublished()
                || task.getPublisherId() == null || task.getPublisherId().longValue() != teacherId) {
            throw new BusinessException("任务不存在或不是由你发布", 404);
        }
        return task;
    }

    /** 教师修改自己发布的任务，接收学生与任务状态保持不变。 */
    public void updatePublished(long taskId, long teacherId, String title, String description,
                                String priority, Long courseId, LocalDate planDate,
                                LocalDateTime dueTime, Integer estimateMin) {
        StudyTask existing = findPublished(taskId, teacherId);
        if (!existing.isTeacherEditable()) {
            throw new BusinessException("当前状态（" + existing.getStatusLabel()
                    + "）不允许修改，请先完成审核流程");
        }
        StudyTask task = new StudyTask();
        task.setId(taskId);
        task.setPublisherId(teacherId);
        task.setStudentId(existing.getStudentId());
        task.setTitle(requireTitle(title));
        task.setDescription(blankToNull(description));
        task.setPriority(requirePriority(priority));
        task.setCourseId(validCourse(courseId, existing.getStudentId()));
        task.setPlanDate(planDate == null ? LocalDate.now() : planDate);
        task.setDueTime(dueTime);
        task.setEstimateMin(normalizeEstimate(estimateMin));
        if (taskDao.updatePublished(task) == 0) {
            throw new BusinessException("任务状态已变化，请刷新后重试");
        }
    }

    public void update(long taskId, long studentId, String title, String description, String priority,
                       Long courseId, LocalDate planDate, LocalDateTime dueTime, Integer estimateMin,
                       List<Long> tagIds) {
        StudyTask existing = findOwned(taskId, studentId);
        if (existing.isTeacherPublished()) {
            throw new BusinessException("该任务由教师发布，学生不能编辑");
        }
        if (!existing.isEditable()) {
            throw new BusinessException("当前状态（" + existing.getStatusLabel() + "）不允许编辑任务");
        }
        StudyTask task = new StudyTask();
        task.setId(taskId);
        task.setStudentId(studentId);
        task.setTitle(requireTitle(title));
        task.setDescription(blankToNull(description));
        task.setPriority(requirePriority(priority));
        task.setCourseId(validCourse(courseId, studentId));
        task.setPlanDate(planDate == null ? LocalDate.now() : planDate);
        task.setDueTime(dueTime);
        task.setEstimateMin(normalizeEstimate(estimateMin));
        Tx.run(dataSource, connection -> {
            int rows = taskDao.updateBasic(task);
            if (rows == 0) {
                throw new BusinessException("任务状态已变化，请刷新后重试");
            }
            tagDao.replaceTaskTags(connection, taskId, safeTagIds(studentId, tagIds));
            return null;
        });
    }

    public void start(long taskId, long studentId) {
        transition(taskId, studentId, connection -> taskDao.start(connection, taskId, studentId));
    }

    public void reopen(long taskId, long studentId) {
        transition(taskId, studentId, connection -> taskDao.reopen(connection, taskId, studentId));
    }

    public void submit(long taskId, long studentId) {
        StudyTask task = findOwned(taskId, studentId);
        if (task.getEstimateMin() <= 0 && task.getDescription() == null) {
            throw new BusinessException("提交审核前请补充任务说明或预计时长");
        }
        transition(taskId, studentId, connection ->
                taskDao.submit(connection, taskId, studentId, LocalDateTime.now()));
    }

    public void withdraw(long taskId, long studentId) {
        transition(taskId, studentId, connection -> taskDao.withdraw(connection, taskId, studentId));
    }

    public void cancel(long taskId, long studentId) {
        transition(taskId, studentId, connection -> taskDao.cancel(connection, taskId, studentId));
    }

    public void delete(long taskId, long studentId) {
        StudyTask task = findOwned(taskId, studentId);
        if (task.isTeacherPublished()) {
            throw new BusinessException("该任务由教师发布，学生不能删除");
        }
        int rows = taskDao.softDelete(taskId, studentId);
        if (rows == 0) {
            throw new BusinessException("只有待办、已驳回或已取消的任务可以删除");
        }
    }

    private void transition(long taskId, long studentId, Transition work) {
        StudyTask task = findOwned(taskId, studentId);
        Integer rows = Tx.run(dataSource, work::run);
        if (rows == null || rows == 0) {
            throw new BusinessException("当前状态（" + task.getStatusLabel()
                    + "）不允许该操作，请刷新后重试");
        }
    }

    @FunctionalInterface
    private interface Transition {
        int run(java.sql.Connection connection);
    }

    /** 首页看板：各状态数量与前若干条任务。 */
    public Map<String, Object> board(long studentId) {
        Map<String, Object> model = new LinkedHashMap<>();
        model.put("todo", taskDao.findByStudentAndStatus(studentId, "TODO", 6));
        model.put("doing", taskDao.findByStudentAndStatus(studentId, "DOING", 6));
        model.put("pending", taskDao.findByStudentAndStatus(studentId, "PENDING", 6));
        model.put("rejected", taskDao.findByStudentAndStatus(studentId, "REJECTED", 6));
        model.put("approved", taskDao.findByStudentAndStatus(studentId, "APPROVED", 6));
        model.put("todoCount", taskDao.countByStudentAndStatus(studentId, "TODO"));
        model.put("doingCount", taskDao.countByStudentAndStatus(studentId, "DOING"));
        model.put("pendingCount", taskDao.countByStudentAndStatus(studentId, "PENDING"));
        model.put("rejectedCount", taskDao.countByStudentAndStatus(studentId, "REJECTED"));
        model.put("approvedCount", taskDao.countByStudentAndStatus(studentId, "APPROVED"));
        model.put("canceledCount", taskDao.countByStudentAndStatus(studentId, "CANCELED"));
        model.put("totalCount", taskDao.countByStudent(studentId));
        model.put("overdueCount", taskDao.countOverdue(studentId));
        model.put("upcoming", taskDao.findUpcoming(studentId, 5));
        return model;
    }

    public Map<String, Long> statusCounts(long studentId) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String status : List.of("TODO", "DOING", "PENDING", "APPROVED", "REJECTED", "CANCELED")) {
            counts.put(status, taskDao.countByStudentAndStatus(studentId, status));
        }
        return counts;
    }

    public List<Long> tagIdsOf(long taskId) {
        return tagDao.findTagIdsByTask(taskId);
    }

    public long createTag(long userId, String name, String color) {
        String value = name == null ? "" : name.trim();
        if (value.isEmpty() || value.length() > 10) {
            throw new BusinessException("标签名称需为 1-10 个字符");
        }
        if (tagDao.findByName(userId, value) != null) {
            throw new BusinessException("标签已存在");
        }
        Tag tag = new Tag();
        tag.setUserId(userId);
        tag.setName(value);
        tag.setColor(color == null || color.isBlank() ? "#5b7cfa" : color);
        return tagDao.insert(tag);
    }

    public void deleteTag(long tagId, long userId) {
        if (tagDao.delete(tagId, userId) == 0) {
            throw new BusinessException("标签不存在或无权删除");
        }
    }

    private Long validCourse(Long courseId, long studentId) {
        if (courseId == null || courseId <= 0) {
            return null;
        }
        Course course = courseDao.findById(courseId);
        if (course == null || course.getStudentId() != studentId) {
            throw new BusinessException("所选课程不存在");
        }
        return courseId;
    }

    private List<Long> safeTagIds(long studentId, List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return List.of();
        }
        List<Long> owned = tagDao.findByUser(studentId).stream().map(Tag::getId).toList();
        return tagIds.stream().filter(owned::contains).distinct().toList();
    }

    private String requireTitle(String title) {
        String value = title == null ? "" : title.trim();
        if (value.length() < 2 || value.length() > 120) {
            throw new BusinessException("任务标题需为 2-120 个字符");
        }
        return value;
    }

    private String requirePriority(String priority) {
        if ("HIGH".equals(priority) || "MEDIUM".equals(priority) || "LOW".equals(priority)) {
            return priority;
        }
        return "MEDIUM";
    }

    private int normalizeEstimate(Integer minutes) {
        if (minutes == null || minutes < 0) {
            return 0;
        }
        return Math.min(minutes, 6000);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private boolean allowedStatus(String status) {
        return status != null && List.of("TODO", "DOING", "PENDING", "APPROVED", "REJECTED", "CANCELED")
                .contains(status);
    }
}
