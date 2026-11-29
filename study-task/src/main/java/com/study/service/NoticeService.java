package com.study.service;

import com.study.common.BusinessException;
import com.study.common.PageResult;
import com.study.dao.NoticeDao;
import com.study.entity.Notice;
import java.util.List;
import javax.sql.DataSource;

/**
 * 公告业务。公告分为系统、课程、审核三类，支持置顶与草稿。
 */
public class NoticeService {

    private final NoticeDao noticeDao;

    public NoticeService(DataSource dataSource, NoticeDao noticeDao) {
        this.noticeDao = noticeDao;
    }

    public List<Notice> published(int limit) {
        return noticeDao.findPublished(limit);
    }

    public PageResult<Notice> page(String keyword, Integer status, int page, int size) {
        int safePage = Math.max(page, 1);
        long total = noticeDao.count(keyword, status);
        return PageResult.of(noticeDao.findPage(keyword, status, (safePage - 1) * size, size),
                total, safePage, size);
    }

    public Notice find(long id) {
        return noticeDao.findById(id);
    }

    public PageResult<Notice> pageByPublisher(long publisherId, String keyword, int page, int size) {
        int safePage = Math.max(page, 1);
        long total = noticeDao.countByPublisher(publisherId, keyword);
        return PageResult.of(noticeDao.findPageByPublisher(publisherId, keyword,
                (safePage - 1) * size, size), total, safePage, size);
    }

    public Notice findOwned(long id, long publisherId) {
        return noticeDao.findOwned(id, publisherId);
    }

    public void deleteOwned(long id, long publisherId) {
        if (noticeDao.deleteOwned(id, publisherId) == 0) {
            throw new BusinessException("公告不存在或不是由你发布");
        }
    }

    public void save(Long id, String title, String content, String type, boolean pinned,
                     boolean published, long publisherId) {
        String safeTitle = title == null ? "" : title.trim();
        if (safeTitle.length() < 2 || safeTitle.length() > 120) {
            throw new BusinessException("公告标题需为 2-120 个字符");
        }
        String safeContent = content == null ? "" : content.trim();
        if (safeContent.length() < 2) {
            throw new BusinessException("公告内容不能为空");
        }
        String safeType = List.of("SYSTEM", "COURSE", "REVIEW").contains(type) ? type : "SYSTEM";
        Notice notice = new Notice();
        notice.setId(id == null ? 0 : id);
        notice.setTitle(safeTitle);
        notice.setContent(safeContent);
        notice.setType(safeType);
        notice.setPinned(pinned ? 1 : 0);
        notice.setStatus(published ? 1 : 0);
        notice.setPublisherId(publisherId);
        if (id == null) {
            noticeDao.insert(notice);
        } else {
            if (noticeDao.findById(id) == null) {
                throw new BusinessException("公告不存在", 404);
            }
            noticeDao.update(notice);
        }
    }

    public void delete(long id) {
        noticeDao.delete(id);
    }
}
