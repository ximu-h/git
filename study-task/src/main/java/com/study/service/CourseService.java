package com.study.service;

import com.study.common.BusinessException;
import com.study.dao.CourseDao;
import com.study.dao.CourseTemplateDao;
import com.study.entity.Course;
import com.study.entity.CourseTemplate;
import java.util.List;
import javax.sql.DataSource;

/**
 * 课程表与公共课程模板业务。同一学生的课程时间不允许重叠。
 */
public class CourseService {

    private final CourseDao courseDao;
    private final CourseTemplateDao templateDao;

    public CourseService(DataSource dataSource, CourseDao courseDao, CourseTemplateDao templateDao) {
        this.courseDao = courseDao;
        this.templateDao = templateDao;
    }

    public List<Course> listOf(long studentId) {
        return courseDao.findByStudent(studentId);
    }

    public Course find(long id) {
        return courseDao.findById(id);
    }

    public long save(long studentId, Long id, String name, String teacher, String location,
                     Integer dayOfWeek, Integer startSection, Integer endSection, String weeks, String color) {
        Course course = new Course();
        course.setId(id == null ? 0 : id);
        course.setStudentId(studentId);
        course.setName(requireName(name));
        course.setTeacher(blankToNull(teacher));
        course.setLocation(blankToNull(location));
        course.setDayOfWeek(requireRange(dayOfWeek, 1, 7, "星期"));
        int start = requireRange(startSection, 1, 12, "开始节次");
        int end = requireRange(endSection, 1, 12, "结束节次");
        if (end < start) {
            throw new BusinessException("结束节次不能早于开始节次");
        }
        course.setStartSection(start);
        course.setEndSection(end);
        course.setWeeks(blankToNull(weeks));
        course.setColor(normalizeColor(color));
        if (courseDao.hasOverlap(studentId, course.getDayOfWeek(), start, end, id)) {
            throw new BusinessException("该时间段与已有课程冲突，请检查课表");
        }
        if (id == null) {
            return courseDao.insert(course);
        }
        if (courseDao.update(course) == 0) {
            throw new BusinessException("课程不存在或无权修改", 404);
        }
        return id;
    }

    public void delete(long id, long studentId) {
        if (courseDao.delete(id, studentId) == 0) {
            throw new BusinessException("课程不存在或无权删除", 404);
        }
    }

    /** 教师维护学生课程表：可删除任意学生的课程。 */
    public void deleteAsTeacher(long id) {
        Course course = courseDao.findById(id);
        if (course == null) {
            throw new BusinessException("课程不存在", 404);
        }
        if (courseDao.delete(id, course.getStudentId()) == 0) {
            throw new BusinessException("课程删除失败，请刷新后重试");
        }
    }

    public List<CourseTemplate> templates() {
        return templateDao.findAll();
    }

    public void saveTemplate(Long id, String name, String teacher, String location, Integer dayOfWeek,
                             Integer startSection, Integer endSection, String weeks, String color,
                             long createdBy) {
        CourseTemplate template = new CourseTemplate();
        template.setId(id == null ? 0 : id);
        template.setName(requireName(name));
        template.setTeacher(blankToNull(teacher));
        template.setLocation(blankToNull(location));
        template.setDayOfWeek(requireRange(dayOfWeek, 1, 7, "星期"));
        int start = requireRange(startSection, 1, 12, "开始节次");
        int end = requireRange(endSection, 1, 12, "结束节次");
        if (end < start) {
            throw new BusinessException("结束节次不能早于开始节次");
        }
        template.setStartSection(start);
        template.setEndSection(end);
        template.setWeeks(blankToNull(weeks));
        template.setColor(normalizeColor(color));
        template.setCreatedBy(createdBy);
        if (id == null) {
            templateDao.insert(template);
        } else {
            templateDao.update(template);
        }
    }

    public void deleteTemplate(long id) {
        templateDao.delete(id);
    }

    /** 学生把公共模板一键加入自己的课表。 */
    public long applyTemplate(long templateId, long studentId) {
        CourseTemplate template = templateDao.findById(templateId);
        if (template == null) {
            throw new BusinessException("课程模板不存在", 404);
        }
        return save(studentId, null, template.getName(), template.getTeacher(), template.getLocation(),
                template.getDayOfWeek(), template.getStartSection(), template.getEndSection(),
                template.getWeeks(), template.getColor());
    }

    private String requireName(String name) {
        String value = name == null ? "" : name.trim();
        if (value.length() < 2 || value.length() > 80) {
            throw new BusinessException("课程名称需为 2-80 个字符");
        }
        return value;
    }

    private int requireRange(Integer value, int min, int max, String label) {
        if (value == null || value < min || value > max) {
            throw new BusinessException(label + "需在 " + min + "-" + max + " 之间");
        }
        return value;
    }

    private String normalizeColor(String color) {
        if (color == null || !color.matches("#[0-9a-fA-F]{6}")) {
            return "#5b7cfa";
        }
        return color;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
