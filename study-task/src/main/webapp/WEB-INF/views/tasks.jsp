<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="任务看板"/>
<c:set var="nav" value="board"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">STUDENT WORKSPACE</div>
        <h1>任务看板</h1>
        <p class="sub">拖住节奏：从待办到提交审核，再到教师评定，每一步都留痕可查。</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/tasks/list">
            <svg class="ico"><use href="#i-list"/></svg>任务列表
        </a>
        <a class="btn btn-primary" href="${ctx}/tasks/new">
            <svg class="ico"><use href="#i-plus"/></svg>新建任务
        </a>
    </div>
</div>

<div class="stats-grid cols-4" style="margin-bottom:18px;">
    <div class="stat-card">
        <span class="stat-icon violet"><svg class="ico"><use href="#i-layers"/></svg></span>
        <div><div class="stat-value">${board.totalCount}</div><div class="stat-label">全部任务</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon sky"><svg class="ico"><use href="#i-play"/></svg></span>
        <div><div class="stat-value">${board.doingCount}</div><div class="stat-label">进行中</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon amber"><svg class="ico"><use href="#i-clipboard"/></svg></span>
        <div><div class="stat-value">${board.pendingCount}</div><div class="stat-label">待教师审核</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon red"><svg class="ico"><use href="#i-alert"/></svg></span>
        <div><div class="stat-value">${board.overdueCount}</div><div class="stat-label">已超时任务</div></div>
    </div>
</div>

<c:if test="${board.overdueCount > 0 and not empty board.upcoming}">
    <div class="alert alert-warn" style="margin-bottom:16px;">
        <svg class="ico"><use href="#i-flame"/></svg>
        <span>有 ${board.overdueCount} 个任务已超过截止时间，建议优先处理。</span>
    </div>
</c:if>

<div class="board">
    <section class="board-col">
        <div class="board-col-head">
            <span class="board-col-title"><span class="board-dot todo"></span>待办</span>
            <span class="board-count">${board.todoCount}</span>
        </div>
        <div class="board-list">
            <c:forEach var="t" items="${board.todo}"><ui:task-card task="${t}"/></c:forEach>
            <c:if test="${empty board.todo}">
                <div class="board-empty">暂无待办任务<br><a href="${ctx}/tasks/new">创建一个</a></div>
            </c:if>
        </div>
    </section>
    <section class="board-col">
        <div class="board-col-head">
            <span class="board-col-title"><span class="board-dot doing"></span>进行中</span>
            <span class="board-count">${board.doingCount}</span>
        </div>
        <div class="board-list">
            <c:forEach var="t" items="${board.doing}"><ui:task-card task="${t}"/></c:forEach>
            <c:if test="${empty board.doing}"><div class="board-empty">开始一个待办任务吧</div></c:if>
        </div>
    </section>
    <section class="board-col">
        <div class="board-col-head">
            <span class="board-col-title"><span class="board-dot pending"></span>待审核</span>
            <span class="board-count">${board.pendingCount}</span>
        </div>
        <div class="board-list">
            <c:forEach var="t" items="${board.pending}"><ui:task-card task="${t}"/></c:forEach>
            <c:if test="${empty board.pending}"><div class="board-empty">暂无待审核任务</div></c:if>
        </div>
    </section>
    <section class="board-col">
        <div class="board-col-head">
            <span class="board-col-title"><span class="board-dot rejected"></span>已驳回</span>
            <span class="board-count">${board.rejectedCount}</span>
        </div>
        <div class="board-list">
            <c:forEach var="t" items="${board.rejected}"><ui:task-card task="${t}"/></c:forEach>
            <c:if test="${empty board.rejected}"><div class="board-empty">没有被驳回的任务</div></c:if>
        </div>
    </section>
    <section class="board-col">
        <div class="board-col-head">
            <span class="board-col-title"><span class="board-dot approved"></span>已通过</span>
            <span class="board-count">${board.approvedCount}</span>
        </div>
        <div class="board-list">
            <c:forEach var="t" items="${board.approved}"><ui:task-card task="${t}"/></c:forEach>
            <c:if test="${empty board.approved}"><div class="board-empty">完成的审核任务会在这里</div></c:if>
        </div>
    </section>
</div>

<div class="panel" style="margin-top:18px;">
    <div class="panel-head">
        <div>
            <h3 class="section-title"><svg class="ico"><use href="#i-clock"/></svg>近期截止</h3>
            <p class="panel-sub">按照截止时间排序的 5 个未完成任务。</p>
        </div>
        <a class="btn btn-sm btn-ghost" href="${ctx}/tasks/list">全部任务<svg class="ico"><use href="#i-arrow-right"/></svg></a>
    </div>
    <div class="panel-body tight">
        <c:choose>
            <c:when test="${empty board.upcoming}">
                <div class="empty"><svg class="ico"><use href="#i-inbox"/></svg><span>暂无临近截止的任务</span></div>
            </c:when>
            <c:otherwise>
                <div class="upcoming-list">
                    <c:forEach var="t" items="${board.upcoming}">
                        <a class="upcoming-row" href="${ctx}/tasks/detail?id=${t.id}">
                            <span class="pill ${t.statusClass}">${t.statusLabel}</span>
                            <span class="upcoming-title"><c:out value="${t.title}"/></span>
                            <span class="muted small"><c:out value="${empty t.courseName ? '未关联课程' : t.courseName}"/></span>
                            <span class="small ${t.overdue ? 'overdue' : 'muted'}">${t.dueTimeText}</span>
                        </a>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
