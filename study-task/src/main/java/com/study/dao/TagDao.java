package com.study.dao;

import com.study.entity.Tag;
import java.sql.Connection;
import java.util.List;
import javax.sql.DataSource;

/**
 * 标签与任务标签数据访问。
 */
public class TagDao extends DaoSupport {

    public TagDao(DataSource dataSource) {
        super(dataSource);
    }

    public List<Tag> findByUser(long userId) {
        return queryList("""
                SELECT id, user_id, name, color, create_time
                FROM tag WHERE user_id = ? ORDER BY name
                """, Tag.class, userId);
    }

    public List<Tag> findByTask(long taskId) {
        return queryList("""
                SELECT t.id, t.user_id, t.name, t.color, t.create_time
                FROM tag t JOIN task_tag tt ON tt.tag_id = t.id
                WHERE tt.task_id = ? ORDER BY t.name
                """, Tag.class, taskId);
    }

    public List<Long> findTagIdsByTask(long taskId) {
        List<java.util.Map<String, Object>> rows = queryMaps("""
                SELECT tag_id FROM task_tag WHERE task_id = ?
                """, taskId);
        return rows.stream().map(row -> ((Number) row.get("tag_id")).longValue()).toList();
    }

    public Tag findByName(long userId, String name) {
        return queryOne("""
                SELECT id, user_id, name, color, create_time
                FROM tag WHERE user_id = ? AND name = ?
                """, Tag.class, userId, name);
    }

    public long insert(Tag tag) {
        return insert("""
                INSERT INTO tag (user_id, name, color) VALUES (?, ?, ?)
                """, tag.getUserId(), tag.getName(), tag.getColor());
    }

    public int delete(long id, long userId) {
        return update("DELETE FROM tag WHERE id = ? AND user_id = ?", id, userId);
    }

    public void replaceTaskTags(Connection connection, long taskId, List<Long> tagIds) {
        update(connection, "DELETE FROM task_tag WHERE task_id = ?", taskId);
        for (Long tagId : tagIds) {
            insert(connection, "INSERT INTO task_tag (task_id, tag_id) VALUES (?, ?)", taskId, tagId);
        }
    }

    public long countByUser(long userId) {
        return queryCount("SELECT COUNT(*) FROM tag WHERE user_id = ?", userId);
    }
}
