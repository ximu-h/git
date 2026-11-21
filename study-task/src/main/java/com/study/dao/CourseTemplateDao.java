package com.study.dao;

import com.study.entity.CourseTemplate;
import java.util.List;
import javax.sql.DataSource;

/**
 * 公共课程模板数据访问。
 */
public class CourseTemplateDao extends DaoSupport {

    public CourseTemplateDao(DataSource dataSource) {
        super(dataSource);
    }

    public List<CourseTemplate> findAll() {
        return queryList("""
                SELECT ct.*, u.real_name AS creator_name
                FROM course_template ct
                LEFT JOIN sys_user u ON u.id = ct.created_by
                ORDER BY ct.day_of_week, ct.start_section, ct.id
                """, CourseTemplate.class);
    }

    public CourseTemplate findById(long id) {
        return queryOne("SELECT * FROM course_template WHERE id = ?", CourseTemplate.class, id);
    }

    public long insert(CourseTemplate template) {
        return insert("""
                INSERT INTO course_template (name, teacher, location, day_of_week, start_section,
                                             end_section, weeks, color, created_by)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, template.getName(), template.getTeacher(), template.getLocation(),
                template.getDayOfWeek(), template.getStartSection(), template.getEndSection(),
                template.getWeeks(), template.getColor(), template.getCreatedBy());
    }

    public int update(CourseTemplate template) {
        return update("""
                UPDATE course_template
                   SET name = ?, teacher = ?, location = ?, day_of_week = ?,
                       start_section = ?, end_section = ?, weeks = ?, color = ?
                 WHERE id = ?
                """, template.getName(), template.getTeacher(), template.getLocation(),
                template.getDayOfWeek(), template.getStartSection(), template.getEndSection(),
                template.getWeeks(), template.getColor(), template.getId());
    }

    public int delete(long id) {
        return update("DELETE FROM course_template WHERE id = ?", id);
    }

    public long count() {
        return queryCount("SELECT COUNT(*) FROM course_template");
    }
}
