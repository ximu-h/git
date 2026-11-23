<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="公告"/>
<c:set var="nav" value="notices"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">ANNOUNCEMENTS</div>
        <h1>系统公告</h1>
        <p class="sub">来自管理员与审核教师的通知，置顶公告会优先展示。</p>
    </div>
</div>

<c:choose>
    <c:when test="${empty notices}">
        <div class="panel"><div class="empty">
            <div class="empty-icon"><svg class="ico"><use href="#i-bell"/></svg></div>
            <h3>暂无公告</h3><p>有新的通知时会显示在这里。</p>
        </div></div>
    </c:when>
    <c:otherwise>
        <div class="notice-list">
            <c:forEach var="notice" items="${notices}">
                <article class="notice-item ${notice.pinned ? 'pinned' : ''}">
                    <span class="notice-icon ${notice.typeClass}">
                        <svg class="ico"><use href="${notice.type eq 'REVIEW' ? '#i-check-circle' : notice.type eq 'COURSE' ? '#i-book' : '#i-bell'}"/></svg>
                    </span>
                    <div style="flex:1;min-width:0;">
                        <div class="notice-title">
                            <c:if test="${notice.pinned}"><span class="pin-flag">置顶</span></c:if>
                            <c:out value="${notice.title}"/>
                        </div>
                        <div class="notice-meta small muted" style="margin:4px 0 6px;">
                            <span class="pill ${notice.typeClass}">${notice.typeLabel}</span>
                            <span style="margin-left:8px;">${notice.publisherName}</span>
                            <span style="margin-left:8px;">${notice.createTimeText}</span>
                        </div>
                        <div class="notice-body small">
                            <c:choose>
                                <c:when test="${fn:length(notice.content) > 120}">
                                    <details>
                                        <summary style="cursor:pointer;color:var(--brand);">展开全文</summary>
                                        <p style="margin-top:8px;white-space:pre-wrap;"><c:out value="${notice.content}"/></p>
                                    </details>
                                    <p style="white-space:pre-wrap;margin:0;"><c:out value="${notice.summary}"/></p>
                                </c:when>
                                <c:otherwise><p style="white-space:pre-wrap;margin:0;"><c:out value="${notice.content}"/></p></c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </article>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
