package com.study.dao;

import com.study.entity.Notice;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/**
 * 公告数据访问。
 */
public class NoticeDao extends DaoSupport {

    public NoticeDao(DataSource dataSource) {
        super(dataSource);
    }

    public List<Notice> findPublished(int limit) {
        return queryList("""
                SELECT n.*, u.real_name AS publisher_name
                FROM notice n
                LEFT JOIN sys_user u ON u.id = n.publisher_id
                WHERE n.status = 1
                ORDER BY n.pinned DESC, n.create_time DESC
                LIMIT ?
                """, Notice.class, limit);
    }

    public List<Notice> findPage(String keyword, Integer status, int offset, int size) {
        List<Object> params = new ArrayList<>();
        String where = buildWhere(keyword, status, params);
        params.add(size);
        params.add(offset);
        return queryList("""
                SELECT n.*, u.real_name AS publisher_name
                FROM notice n
                LEFT JOIN sys_user u ON u.id = n.publisher_id
                """ + where + " ORDER BY n.pinned DESC, n.create_time DESC LIMIT ? OFFSET ?",
                Notice.class, params.toArray());
    }

    public long count(String keyword, Integer status) {
        List<Object> params = new ArrayList<>();
        String where = buildWhere(keyword, status, params);
        return queryCount("SELECT COUNT(*) FROM notice n " + where, params.toArray());
    }

    private String buildWhere(String keyword, Integer status, List<Object> params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        if (keyword != null && !keyword.isBlank()) {
            where.append(" AND (n.title LIKE ? OR n.content LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (status != null && status >= 0) {
            where.append(" AND n.status = ?");
            params.add(status);
        }
        return where.toString();
    }

    public Notice findById(long id) {
        return queryOne("""
                SELECT n.*, u.real_name AS publisher_name
                FROM notice n LEFT JOIN sys_user u ON u.id = n.publisher_id
                WHERE n.id = ?
                """, Notice.class, id);
    }

    public long insert(Notice notice) {
        return insert("""
                INSERT INTO notice (title, content, type, pinned, status, publisher_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """, notice.getTitle(), notice.getContent(), notice.getType(), notice.getPinned(),
                notice.getStatus(), notice.getPublisherId());
    }

    public int update(Notice notice) {
        return update("""
                UPDATE notice
                   SET title = ?, content = ?, type = ?, pinned = ?, status = ?
                 WHERE id = ?
                """, notice.getTitle(), notice.getContent(), notice.getType(), notice.getPinned(),
                notice.getStatus(), notice.getId());
    }

    public int delete(long id) {
        return update("DELETE FROM notice WHERE id = ?", id);
    }

    /** 教师公告：只查看自己发布的公告。 */
    public List<Notice> findPageByPublisher(long publisherId, String keyword, int offset, int size) {
        List<Object> params = new ArrayList<>();
        String where = buildPublisherWhere(publisherId, keyword, params);
        params.add(size);
        params.add(offset);
        return queryList("""
                SELECT n.*, u.real_name AS publisher_name
                FROM notice n
                LEFT JOIN sys_user u ON u.id = n.publisher_id
                """ + where + " ORDER BY n.pinned DESC, n.create_time DESC LIMIT ? OFFSET ?",
                Notice.class, params.toArray());
    }

    public long countByPublisher(long publisherId, String keyword) {
        List<Object> params = new ArrayList<>();
        String where = buildPublisherWhere(publisherId, keyword, params);
        return queryCount("SELECT COUNT(*) FROM notice n " + where, params.toArray());
    }

    private String buildPublisherWhere(long publisherId, String keyword, List<Object> params) {
        StringBuilder where = new StringBuilder(" WHERE n.publisher_id = ?");
        params.add(publisherId);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" AND (n.title LIKE ? OR n.content LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        return where.toString();
    }

    public Notice findOwned(long id, long publisherId) {
        return queryOne("""
                SELECT n.*, u.real_name AS publisher_name
                FROM notice n LEFT JOIN sys_user u ON u.id = n.publisher_id
                WHERE n.id = ? AND n.publisher_id = ?
                """, Notice.class, id, publisherId);
    }

    public int deleteOwned(long id, long publisherId) {
        return update("DELETE FROM notice WHERE id = ? AND publisher_id = ?", id, publisherId);
    }

    public long countPublished() {
        return queryCount("SELECT COUNT(*) FROM notice WHERE status = 1");
    }
}
