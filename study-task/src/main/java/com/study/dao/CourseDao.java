package com.study.dao;

import com.study.entity.Course;
import java.util.List;
import javax.sql.DataSource;

/**
 * 学生课程表数据访问。
 */
public class CourseDao extends DaoSupport {

    public CourseDao(DataSource dataSource) {
        super(dataSource);
    }

    public List<Course> findByStudent(long studentId) {
        return queryList("""
                SELECT id, student_id, name, teacher, location, day_of_week, start_section,
                       end_section, weeks, color, create_time
                FROM course
                WHERE student_id = ?
                ORDER BY day_of_week, start_section, id
                """, Course.class, studentId);
    }

    public Course findById(long id) {
        return queryOne("""
                SELECT id, student_id, name, teacher, location, day_of_week, start_section,
                       end_section, weeks, color, create_time
                FROM course WHERE id = ?
                """, Course.class, id);
    }

    public long insert(Course course) {
        return insert("""
                INSERT INTO course (student_id, name, teacher, location, day_of_week,
                                    start_section, end_section, weeks, color)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, course.getStudentId(), course.getName(), course.getTeacher(), course.getLocation(),
                course.getDayOfWeek(), course.getStartSection(), course.getEndSection(),
                course.getWeeks(), course.getColor());
    }

    public int update(Course course) {
        return update("""
                UPDATE course
                   SET name = ?, teacher = ?, location = ?, day_of_week = ?,
                       start_section = ?, end_section = ?, weeks = ?, color = ?
                 WHERE id = ? AND student_id = ?
                """, course.getName(), course.getTeacher(), course.getLocation(), course.getDayOfWeek(),
                course.getStartSection(), course.getEndSection(), course.getWeeks(), course.getColor(),
                course.getId(), course.getStudentId());
    }

    public int delete(long id, long studentId) {
        return update("DELETE FROM course WHERE id = ? AND student_id = ?", id, studentId);
    }

    public long countByStudent(long studentId) {
        return queryCount("SELECT COUNT(*) FROM course WHERE student_id = ?", studentId);
    }

    /**
     * 判断同一学生的课程时间是否冲突（同一天且节次区间重叠）。
     */
    public boolean hasOverlap(long studentId, int dayOfWeek, int startSection, int endSection, Long excludeId) {
        String sql = """
                SELECT COUNT(*) FROM course
                WHERE student_id = ? AND day_of_week = ?
                  AND start_section <= ? AND end_section >= ?
                """;
        if (excludeId != null) {
            return queryCount(sql + " AND id <> ?", studentId, dayOfWeek, endSection, startSection, excludeId) > 0;
        }
        return queryCount(sql, studentId, dayOfWeek, endSection, startSection) > 0;
    }
}
