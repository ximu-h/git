<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="任务发布"/>
<c:set var="nav" value="teacher-tasks"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">TEACHER PUBLISH</div>
        <h1>任务发布</h1>
        <p class="sub">向指定学生发布学习任务；学生只能执行和提交，不能编辑或删除。</p>
    </div>
    <div class="page-actions">
        <a class="btn btn-primary" href="${ctx}/teacher/tasks/new"><svg class="ico"><use href="#i-plus"/></svg>发布任务</a>
    </div>
</div>

<div class="panel" style="margin-bottom:16px;">
    <div class="panel-body tight">
        <form class="filter-form" method="get" action="${ctx}/teacher/tasks">
            <div class="filter-search">
                <svg class="ico"><use href="#i-search"/></svg>
                <input class="input" type="search" name="keyword" maxlength="50"
                       placeholder="搜索任务标题或描述" value="<c:out value='${keyword}'/>">
            </div>
            <select class="select" name="studentId" aria-label="学生">
                <option value="">全部学生</option>
                <c:forEach var="s" items="${students}">
                    <option value="${s.id}" ${studentId eq s.id ? 'selected' : ''}>
                        <c:out value="${s.realName}"/>（<c:out value="${s.studentNo}"/>）
                    </option>
                </c:forEach>
            </select>
            <select class="select" name="status" aria-label="任务状态">
                <option value="">全部状态</option>
                <option value="TODO" ${status eq 'TODO' ? 'selected' : ''}>待开始</option>
                <option value="DOING" ${status eq 'DOING' ? 'selected' : ''}>进行中</option>
                <option value="PENDING" ${status eq 'PENDING' ? 'selected' : ''}>待审核</option>
                <option value="APPROVED" ${status eq 'APPROVED' ? 'selected' : ''}>已通过</option>
                <option value="REJECTED" ${status eq 'REJECTED' ? 'selected' : ''}>已驳回</option>
                <option value="CANCELED" ${status eq 'CANCELED' ? 'selected' : ''}>已取消</option>
            </select>
            <button class="btn btn-primary" type="submit"><svg class="ico"><use href="#i-filter"/></svg>筛选</button>
            <a class="btn btn-ghost" href="${ctx}/teacher/tasks">重置</a>
        </form>
    </div>
</div>

<div class="panel">
    <c:choose>
        <c:when test="${empty page.list}">
            <div class="empty">
                <div class="empty-icon"><svg class="ico"><use href="#i-inbox"/></svg></div>
                <h3>还没有发布任务</h3>
                <p>选择学生并发布第一条学习任务。</p>
                <a class="btn btn-primary" style="margin-top:14px;" href="${ctx}/teacher/tasks/new">发布任务</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>任务</th>
                        <th>学生</th>
                        <th>状态</th>
                        <th>计划日期</th>
                        <th>截止时间</th>
                        <th>提交时间</th>
                        <th style="text-align:right;">操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="t" items="${page.list}">
                        <tr>
                            <td>
                                <div class="cell-title"><c:out value="${t.title}"/></div>
                                <div class="cell-sub"><c:out value="${empty t.courseName ? '未关联课程' : t.courseName}"/></div>
                            </td>
                            <td>
                                <div><c:out value="${t.studentName}"/></div>
                                <div class="cell-sub"><c:out value="${t.studentNo}"/></div>
                            </td>
                            <td><span class="pill ${t.statusClass}">${t.statusLabel}</span></td>
                            <td class="num">${empty t.planDateText ? '—' : t.planDateText}</td>
                            <td class="num ${t.overdue ? 'overdue' : ''}">${empty t.dueTimeText ? '—' : t.dueTimeText}</td>
                            <td class="num">${empty t.submitTime ? '—' : t.submitTimeText}</td>
                            <td>
                                <div class="actions">
                                    <c:if test="${t.teacherEditable}">
                                        <a class="btn btn-sm" href="${ctx}/teacher/tasks/edit?id=${t.id}">
                                            <svg class="ico"><use href="#i-edit"/></svg>编辑
                                        </a>
                                    </c:if>
                                    <form method="post" action="${ctx}/teacher/tasks/delete"
                                          data-confirm="确定删除任务「${fn:escapeXml(t.title)}」吗？学生端将不再显示。">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${t.id}">
                                        <button class="btn btn-sm btn-danger" type="submit">
                                            <svg class="ico"><use href="#i-trash"/></svg>删除
                                        </button>
                                    </form>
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

<c:url var="pagerBase" value="/teacher/tasks">
    <c:param name="keyword" value="${keyword}"/>
    <c:param name="studentId" value="${empty studentId ? '' : studentId}"/>
    <c:param name="status" value="${status}"/>
</c:url>
<c:if test="${not empty page.list}">
    <div class="panel" style="margin-top:14px;">
        <ui:pager page="${page}" base="${pagerBase}"/>
    </div>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
