<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="管理看板"/>
<c:set var="nav" value="dashboard"/>
<%@ include file="/WEB-INF/views/common/admin-header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">OPERATIONS OVERVIEW</div>
        <h1>管理看板</h1>
        <p class="sub">平台运行概览：用户规模、任务流转、审核积压与安全审计。</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/admin/logs"><svg class="ico"><use href="#i-history"/></svg>操作日志</a>
        <a class="btn btn-primary" href="${ctx}/stats"><svg class="ico"><use href="#i-chart"/></svg>更多统计</a>
    </div>
</div>

<div class="stats-grid cols-5" style="margin-bottom:18px;">
    <div class="stat-card"><span class="stat-icon violet"><svg class="ico"><use href="#i-users"/></svg></span><div><div class="stat-value">${stats.totalUsers}</div><div class="stat-label">用户总数</div></div></div>
    <div class="stat-card"><span class="stat-icon sky"><svg class="ico"><use href="#i-layers"/></svg></span><div><div class="stat-value">${stats.totalTasks}</div><div class="stat-label">任务总数</div></div></div>
    <div class="stat-card"><span class="stat-icon amber"><svg class="ico"><use href="#i-clock"/></svg></span><div><div class="stat-value">${stats.pendingTasks}</div><div class="stat-label">待审核</div></div></div>
    <div class="stat-card"><span class="stat-icon green"><svg class="ico"><use href="#i-check-circle"/></svg></span><div><div class="stat-value">${stats.todayReviews}</div><div class="stat-label">今日审核</div></div></div>
    <div class="stat-card"><span class="stat-icon red"><svg class="ico"><use href="#i-user"/></svg></span><div><div class="stat-value">${onlineCount}</div><div class="stat-label">当前在线</div></div></div>
</div>

<div class="chart-grid">
    <div class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">任务状态分布</h3></div>
        <div class="panel-body"><div class="chart sm" id="dashStatus"></div></div>
    </div>
    <div class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">最近 7 天审核量</h3></div>
        <div class="panel-body"><div class="chart sm" id="dashReview"></div></div>
    </div>
</div>

<div class="detail-grid" style="margin-top:18px;">
    <div class="panel">
        <div class="panel-head">
            <div>
                <h3 class="section-title" style="margin:0;">待审核队列</h3>
                <p class="panel-sub">学生已提交、等待教师处理的任务。</p>
            </div>
            <a class="btn btn-sm" href="${ctx}/review">审核工作台</a>
        </div>
        <c:choose>
            <c:when test="${empty queue}">
                <div class="empty"><div class="empty-icon"><svg class="ico"><use href="#i-check-circle"/></svg></div><h3>队列已清空</h3><p>当前没有待审核任务。</p></div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead><tr><th>学生</th><th>任务</th><th>提交时间</th><th>操作</th></tr></thead>
                        <tbody>
                        <c:forEach var="task" items="${queue}">
                            <tr>
                                <td><div class="cell-title"><c:out value="${task.studentName}"/></div><div class="cell-sub">${task.studentNo}</div></td>
                                <td><div class="cell-title"><c:out value="${task.title}"/></div><div class="cell-sub">${empty task.courseName ? '未关联课程' : task.courseName}</div></td>
                                <td class="num small">${task.submitTimeText}</td>
                                <td><a class="btn btn-sm btn-primary" href="${ctx}/review/detail?id=${task.id}">审核</a></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="panel">
        <div class="panel-head">
            <h3 class="section-title" style="margin:0;">最近操作</h3>
            <a class="btn btn-sm" href="${ctx}/admin/logs">查看全部</a>
        </div>
        <div class="panel-body tight">
            <c:choose>
                <c:when test="${empty logs}"><p class="muted small" style="padding:12px;">暂无日志。</p></c:when>
                <c:otherwise>
                    <c:forEach var="log" items="${logs}">
                        <div style="display:flex;gap:10px;padding:9px 14px;border-bottom:1px dashed #edf1f7;">
                            <span class="pill ${log.resultClass}">${log.resultText}</span>
                            <div style="flex:1;min-width:0;">
                                <div class="small"><strong><c:out value="${log.username}"/></strong> ${log.action}</div>
                                <div class="small muted">${log.module} · ${log.createTimeText}</div>
                            </div>
                        </div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<script src="${ctx}/assets/js/echarts.min.js"></script>
<script>
window.addEventListener("load", function () {
    var statusData = ${stats.statusJson};
    var review = ${stats.reviewJson};

    renderChart('dashStatus', {
        tooltip: {trigger: 'item'},
        legend: {bottom: 0, itemWidth: 9, itemHeight: 9, textStyle: {fontSize: 11}},
        series: [{type: 'pie', radius: ['44%', '68%'], center: ['50%', '44%'], data: statusData,
            label: {show: true, formatter: '{b}\n{c}', fontSize: 11},
            itemStyle: {borderRadius: 6, borderColor: '#fff', borderWidth: 2}}]
    });

    renderChart('dashReview', {
        tooltip: {trigger: 'axis'},
        grid: {left: 38, right: 16, top: 20, bottom: 28},
        xAxis: {type: 'category', data: review.labels, axisLine: {lineStyle: {color: '#dbe3ef'}}, axisLabel: {fontSize: 10}},
        yAxis: {type: 'value', splitLine: {lineStyle: {color: '#eef2f8'}}, axisLabel: {fontSize: 10}},
        series: [{type: 'bar', data: review.values, barMaxWidth: 22,
            itemStyle: {borderRadius: [6, 6, 0, 0], color: '#4f46e5'}}]
    });
});
</script>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
