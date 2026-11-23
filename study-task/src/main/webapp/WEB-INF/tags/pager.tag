<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="page" required="true" type="com.study.common.PageResult" %>
<%@ attribute name="base" required="true" type="java.lang.String" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="sep" value="${fn:contains(base, '?') ? '&' : '?'}"/>
<div class="pager">
    <span class="pager-info">共 <strong>${page.total}</strong> 条 · 第 ${page.page} / ${page.totalPages} 页</span>
    <div class="pager-links">
        <c:choose>
            <c:when test="${page.hasPrev}">
                <a href="${base}${sep}page=${page.prevPage}" title="上一页">‹</a>
            </c:when>
            <c:otherwise><span class="disabled">‹</span></c:otherwise>
        </c:choose>
        <span class="current">${page.page}</span>
        <c:choose>
            <c:when test="${page.hasNext}">
                <a href="${base}${sep}page=${page.nextPage}" title="下一页">›</a>
            </c:when>
            <c:otherwise><span class="disabled">›</span></c:otherwise>
        </c:choose>
    </div>
</div>
