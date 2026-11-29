<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="任务列表"/>
<c:set var="nav" value="tasks"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">TASK LIBRARY</div>
        <h1>任务列表</h1>
        <p class="sub">按状态、课程与优先级筛选任务，查看计划与实际投入。</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/tasks"><svg class="ico"><use href="#i-grid"/></svg>看板视图</a>
        <a class="btn btn-primary" href="${ctx}/tasks/new"><svg class="ico"><use href="#i-plus"/></svg>新建任务</a>
    </div>
</div>

<div class="panel" style="margin-bottom:16px;">
    <div class="panel-body tight">
        <form class="filter-form" method="get" action="${ctx}/tasks/list">
            <div class="filter-search">
                <svg class="ico"><use href="#i-search"/></svg>
                <input class="input" type="search" name="keyword" maxlength="50"
                       placeholder="搜索任务标题或描述" value="<c:out value='${keyword}'/>">
            </div>
            <select class="select" name="status" aria-label="任务状态">
                <option value="">全部状态</option>
                <option value="TODO" ${status eq 'TODO' ? 'selected' : ''}>待办</option>
                <option value="DOING" ${status eq 'DOING' ? 'selected' : ''}>进行中</option>
                <option value="PENDING" ${status eq 'PENDING' ? 'selected' : ''}>待审核</option>
                <option value="APPROVED" ${status eq 'APPROVED' ? 'selected' : ''}>已通过</option>
                <option value="REJECTED" ${status eq 'REJECTED' ? 'selected' : ''}>已驳回</option>
                <option value="CANCELED" ${status eq 'CANCELED' ? 'selected' : ''}>已取消</option>
            </select>
            <select class="select" name="courseId" aria-label="课程">
                <option value="">全部课程</option>
                <c:forEach var="c" items="${courses}">
                    <option value="${c.id}" ${courseId eq c.id ? 'selected' : ''}><c:out value="${c.name}"/></option>
                </c:forEach>
            </select>
            <select class="select" name="priority" aria-label="优先级">
                <option value="">全部优先级</option>
                <option value="HIGH" ${priority eq 'HIGH' ? 'selected' : ''}>高</option>
                <option value="MEDIUM" ${priority eq 'MEDIUM' ? 'selected' : ''}>中</option>
                <option value="LOW" ${priority eq 'LOW' ? 'selected' : ''}>低</option>
            </select>
            <button class="btn btn-primary" type="submit"><svg class="ico"><use href="#i-filter"/></svg>筛选</button>
            <a class="btn btn-ghost" href="${ctx}/tasks/list">重置</a>
        </form>
    </div>
</div>

<div class="panel">
    <c:choose>
        <c:when test="${empty page.list}">
            <div class="empty">
                <div class="empty-icon"><svg class="ico"><use href="#i-inbox"/></svg></div>
                <h3>没有匹配的任务</h3>
                <p>调整筛选条件，或创建一个新的学习任务。</p>
                <a class="btn btn-primary" style="margin-top:14px;" href="${ctx}/tasks/new">新建任务</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>任务</th>
                        <th>状态</th>
                        <th>优先级</th>
                        <th>计划日期</th>
                        <th>截止时间</th>
                        <th>投入 / 预计</th>
                        <th style="text-align:right;">操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="t" items="${page.list}">
                        <tr>
                            <td>
                                <a class="cell-title" href="${ctx}/tasks/detail?id=${t.id}"><c:out value="${t.title}"/></a>
                                <div class="cell-sub">
                                    <c:if test="${t.teacherPublished}"><span class="pill pill-pending" style="margin-right:6px;">教师发布</span></c:if>
                                    <c:out value="${empty t.courseName ? '未关联课程' : t.courseName}"/>
                                </div>
                            </td>
                            <td><span class="pill ${t.statusClass}">${t.statusLabel}</span></td>
                            <td><span class="pill ${t.priorityClass}">${t.priorityLabel}</span></td>
                            <td class="num">${empty t.planDateText ? '—' : t.planDateText}</td>
                            <td class="num ${t.overdue ? 'overdue' : ''}">${empty t.dueTimeText ? '—' : t.dueTimeText}</td>
                            <td class="num">${t.actualText} / ${t.estimateText}</td>
                            <td>
                                <div class="actions">
                                    <a class="btn btn-sm" href="${ctx}/tasks/detail?id=${t.id}">详情</a>
                                    <c:if test="${t.editable and not t.teacherPublished}">
                                        <a class="btn btn-sm btn-ghost" href="${ctx}/tasks/edit?id=${t.id}">编辑</a>
                                    </c:if>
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

<c:url var="pagerBase" value="/tasks/list">
    <c:param name="keyword" value="${keyword}"/>
    <c:param name="status" value="${status}"/>
    <c:param name="courseId" value="${empty courseId ? '' : courseId}"/>
    <c:param name="priority" value="${priority}"/>
</c:url>
<c:if test="${not empty page.list}">
    <div class="panel" style="margin-top:14px;">
        <ui:pager page="${page}" base="${pagerBase}"/>
    </div>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
