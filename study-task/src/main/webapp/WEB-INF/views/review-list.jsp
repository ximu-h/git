<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="审核记录"/>
<c:set var="nav" value="review-list"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">REVIEW ARCHIVE</div>
        <h1>审核记录</h1>
        <p class="sub">查询所有进入审核环节的任务，跟踪通过与驳回结果。</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/review"><svg class="ico"><use href="#i-clipboard"/></svg>审核工作台</a>
    </div>
</div>

<div class="panel" style="margin-bottom:16px;">
    <div class="panel-body tight">
        <form class="filter-form" method="get" action="${ctx}/review/list">
            <div class="filter-search">
                <svg class="ico"><use href="#i-search"/></svg>
                <input class="input" type="search" name="keyword" maxlength="50"
                       placeholder="搜索任务标题、学生姓名或学号" value="<c:out value='${keyword}'/>">
            </div>
            <select class="select" name="status" aria-label="审核状态">
                <option value="">全部审核状态</option>
                <option value="PENDING" ${status eq 'PENDING' ? 'selected' : ''}>待审核</option>
                <option value="APPROVED" ${status eq 'APPROVED' ? 'selected' : ''}>已通过</option>
                <option value="REJECTED" ${status eq 'REJECTED' ? 'selected' : ''}>已驳回</option>
            </select>
            <button class="btn btn-primary" type="submit"><svg class="ico"><use href="#i-filter"/></svg>筛选</button>
            <a class="btn btn-ghost" href="${ctx}/review/list">重置</a>
        </form>
    </div>
</div>

<div class="panel">
    <c:choose>
        <c:when test="${empty page.list}">
            <div class="empty">
                <div class="empty-icon"><svg class="ico"><use href="#i-inbox"/></svg></div>
                <h3>暂无审核记录</h3>
                <p>学生提交任务后，这里会显示审核状态与处理结果。</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                    <tr><th>学生</th><th>任务</th><th>状态</th><th>提交时间</th><th>审核教师</th><th>审核意见</th><th style="text-align:right;">操作</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="t" items="${page.list}">
                        <tr>
                            <td>
                                <div class="cell-title"><c:out value="${t.studentName}"/></div>
                                <div class="cell-sub"><c:out value="${t.studentNo}"/></div>
                            </td>
                            <td>
                                <a class="cell-title" href="${ctx}/review/detail?id=${t.id}"><c:out value="${t.title}"/></a>
                                <div class="cell-sub"><c:out value="${empty t.courseName ? '未关联课程' : t.courseName}"/></div>
                            </td>
                            <td><span class="pill ${t.statusClass}">${t.statusLabel}</span></td>
                            <td class="num small">${empty t.submitTimeText ? '—' : t.submitTimeText}</td>
                            <td class="small"><c:out value="${empty t.reviewerName ? '—' : t.reviewerName}"/></td>
                            <td class="small muted" style="max-width:220px;">
                                <c:choose>
                                    <c:when test="${empty t.lastReviewComment}">—</c:when>
                                    <c:otherwise><c:out value="${t.lastReviewComment}"/></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <div class="actions">
                                    <a class="btn btn-sm" href="${ctx}/review/detail?id=${t.id}">
                                        ${t.status eq 'PENDING' ? '去审核' : '查看'}
                                    </a>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<c:url var="pagerBase" value="/review/list">
    <c:param name="keyword" value="${keyword}"/>
    <c:param name="status" value="${status}"/>
</c:url>
<c:if test="${not empty page.list}">
    <div class="panel" style="margin-top:14px;">
        <ui:pager page="${page}" base="${pagerBase}"/>
    </div>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
