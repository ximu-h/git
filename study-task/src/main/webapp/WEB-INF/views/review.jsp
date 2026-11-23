<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="审核工作台"/>
<c:set var="nav" value="review"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">TEACHER REVIEW</div>
        <h1>审核工作台</h1>
        <p class="sub">处理学生提交的学习任务，给出通过与驳回意见，形成完整审核闭环。</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/review/list"><svg class="ico"><use href="#i-history"/></svg>审核记录</a>
    </div>
</div>

<div class="stats-grid cols-4" style="margin-bottom:18px;">
    <div class="stat-card">
        <span class="stat-icon amber"><svg class="ico"><use href="#i-clipboard"/></svg></span>
        <div><div class="stat-value">${workspace.pendingCount}</div><div class="stat-label">待审核任务</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon sky"><svg class="ico"><use href="#i-history"/></svg></span>
        <div><div class="stat-value">${workspace.todayReviewed}</div><div class="stat-label">我今日已审核</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon violet"><svg class="ico"><use href="#i-check-circle"/></svg></span>
        <div><div class="stat-value">${workspace.reviewedByMe}</div><div class="stat-label">我累计审核</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon green"><svg class="ico"><use href="#i-target"/></svg></span>
        <div><div class="stat-value">${workspace.approvedTotal}</div><div class="stat-label">系统累计通过</div></div>
    </div>
</div>

<div class="detail-grid">
    <div class="panel">
        <div class="panel-head">
            <div>
                <h3 class="section-title" style="margin:0;"><svg class="ico"><use href="#i-inbox"/></svg>待审核队列</h3>
                <p class="panel-sub">按提交时间排序，先提交先处理。</p>
            </div>
            <a class="btn btn-sm btn-ghost" href="${ctx}/review/list?status=PENDING">查看全部<svg class="ico"><use href="#i-arrow-right"/></svg></a>
        </div>
        <c:choose>
            <c:when test="${empty workspace.queue}">
                <div class="empty">
                    <div class="empty-icon"><svg class="ico"><use href="#i-check-circle"/></svg></div>
                    <h3>待审核队列已清空</h3>
                    <p>学生提交新任务后会出现在这里。</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead><tr><th>学生</th><th>任务</th><th>优先级</th><th>提交时间</th><th style="text-align:right;">操作</th></tr></thead>
                        <tbody>
                        <c:forEach var="t" items="${workspace.queue}">
                            <tr>
                                <td>
                                    <div class="cell-title"><c:out value="${t.studentName}"/></div>
                                    <div class="cell-sub"><c:out value="${t.studentNo}"/></div>
                                </td>
                                <td>
                                    <a class="cell-title" href="${ctx}/review/detail?id=${t.id}"><c:out value="${t.title}"/></a>
                                    <div class="cell-sub"><c:out value="${empty t.courseName ? '未关联课程' : t.courseName}"/></div>
                                </td>
                                <td><span class="pill ${t.priorityClass}">${t.priorityLabel}</span></td>
                                <td class="num small">${empty t.submitTimeText ? '—' : t.submitTimeText}</td>
                                <td>
                                    <div class="actions">
                                        <a class="btn btn-sm btn-primary" href="${ctx}/review/detail?id=${t.id}">审核</a>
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

    <aside>
        <div class="panel">
            <div class="panel-head"><h3 class="section-title" style="margin:0;">我的最近审核</h3></div>
            <div class="panel-body">
                <c:choose>
                    <c:when test="${empty workspace.recent}">
                        <p class="small muted" style="text-align:center;padding:12px 0;">还没有审核记录</p>
                    </c:when>
                    <c:otherwise>
                        <div class="timeline">
                            <c:forEach var="r" items="${workspace.recent}">
                                <div class="timeline-item ${r.action eq 'APPROVE' ? 'ok' : 'bad'}">
                                    <div class="timeline-head">
                                        <span class="timeline-title"><c:out value="${r.taskTitle}"/></span>
                                        <span class="timeline-time">${r.createTimeText}</span>
                                    </div>
                                    <div class="small muted" style="margin-top:3px;">
                                        <c:out value="${r.studentName}"/> · ${r.actionLabel}
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="panel" style="margin-top:16px;">
            <div class="panel-head"><h3 class="section-title" style="margin:0;">在学学生</h3><span class="hint">${fn:length(students)} 人</span></div>
            <div class="panel-body tight">
                <c:choose>
                    <c:when test="${empty students}">
                        <p class="small muted" style="padding:10px;">暂无启用状态的学生账号</p>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="s" items="${students}">
                            <div style="display:flex;align-items:center;gap:9px;padding:7px 8px;border-bottom:1px dashed #edf1f7;">
                                <span class="avatar sm">${s.initial}</span>
                                <span style="flex:1;min-width:0;">
                                    <span style="font-weight:650;font-size:12.5px;display:block;"><c:out value="${s.realName}"/></span>
                                    <span class="cell-sub"><c:out value="${s.studentNo}"/></span>
                                </span>
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
