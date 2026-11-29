<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="全局统计"/>
<c:set var="nav" value="dashboard"/>
<%@ include file="/WEB-INF/views/common/admin-header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">SYSTEM ANALYTICS</div>
        <h1>全局数据统计</h1>
        <p class="sub">平台用户、任务与审核的整体运行情况，最近 ${days} 天。</p>
    </div>
    <div class="page-actions">
        <form method="get" action="${ctx}/stats" class="filter-form" style="margin:0;">
            <select class="select" name="days" onchange="this.form.submit()">
                <option value="7" ${days eq 7 ? 'selected' : ''}>最近 7 天</option>
                <option value="14" ${days eq 14 ? 'selected' : ''}>最近 14 天</option>
                <option value="30" ${days eq 30 ? 'selected' : ''}>最近 30 天</option>
            </select>
        </form>
    </div>
</div>

<div class="stats-grid cols-5" style="margin-bottom:16px;">
    <div class="stat-card">
        <span class="stat-icon violet"><svg class="ico"><use href="#i-users"/></svg></span>
        <div><div class="stat-value">${stats.totalUsers}</div><div class="stat-label">用户总数</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon green"><svg class="ico"><use href="#i-check-circle"/></svg></span>
        <div><div class="stat-value">${stats.activeUsers}</div><div class="stat-label">启用账号</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon sky"><svg class="ico"><use href="#i-layers"/></svg></span>
        <div><div class="stat-value">${stats.totalTasks}</div><div class="stat-label">任务总数</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon amber"><svg class="ico"><use href="#i-clock"/></svg></span>
        <div><div class="stat-value">${stats.pendingTasks}</div><div class="stat-label">待审核任务</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon red"><svg class="ico"><use href="#i-history"/></svg></span>
        <div><div class="stat-value">${stats.totalReviews}</div><div class="stat-label">审核记录</div></div>
    </div>
</div>

<div class="stats-grid cols-5" style="margin-bottom:18px;">
    <div class="stat-card">
        <span class="stat-icon sky"><svg class="ico"><use href="#i-file"/></svg></span>
        <div><div class="stat-value">${stats.todayTasks}</div><div class="stat-label">今日新建任务</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon violet"><svg class="ico"><use href="#i-clipboard"/></svg></span>
        <div><div class="stat-value">${stats.todayReviews}</div><div class="stat-label">今日审核</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon green"><svg class="ico"><use href="#i-flame"/></svg></span>
        <div><div class="stat-value">${stats.todayFocus}<small>分钟</small></div><div class="stat-label">今日专注</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon amber"><svg class="ico"><use href="#i-user"/></svg></span>
        <div><div class="stat-value">${stats.activeToday}</div><div class="stat-label">今日活跃用户</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon violet"><svg class="ico"><use href="#i-shield"/></svg></span>
        <div><div class="stat-value">${stats.adminCount} / ${stats.teacherCount} / ${stats.studentCount}</div><div class="stat-label">管理员 / 教师 / 学生</div></div>
    </div>
</div>

<div class="chart-grid">
    <div class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">任务状态分布</h3></div>
        <div class="panel-body"><div class="chart" id="statusChart"></div></div>
    </div>
    <div class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">每日审核量</h3></div>
        <div class="panel-body"><div class="chart" id="reviewChart"></div></div>
    </div>
    <div class="panel span-2">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">每日活跃用户</h3></div>
        <div class="panel-body"><div class="chart sm" id="userChart"></div></div>
    </div>
</div>

<div class="detail-grid" style="margin-top:18px;">
    <div class="panel">
        <div class="panel-head">
            <h3 class="section-title" style="margin:0;">学生学习排行榜</h3>
            <a class="btn btn-sm" href="${ctx}/admin/users">用户管理</a>
        </div>
        <c:choose>
            <c:when test="${empty stats.ranking}"><div class="empty"><p>暂无学生数据。</p></div></c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead><tr><th>#</th><th>学生</th><th>学号</th><th>通过任务</th><th>专注分钟</th></tr></thead>
                        <tbody>
                        <c:forEach var="row" items="${stats.ranking}" varStatus="st">
                            <tr>
                                <td><span class="rank-no" style="display:inline-grid;">${st.index + 1}</span></td>
                                <td class="cell-title"><c:out value="${row.real_name}"/></td>
                                <td class="num small">${row.student_no}</td>
                                <td class="num">${row.approved}</td>
                                <td class="num">${row.minutes}</td>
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
            <h3 class="section-title" style="margin:0;">最近操作日志</h3>
            <a class="btn btn-sm" href="${ctx}/admin/logs">全部日志</a>
        </div>
        <div class="panel-body tight">
            <c:choose>
                <c:when test="${empty logs}"><p class="muted small" style="padding:12px;">暂无日志。</p></c:when>
                <c:otherwise>
                    <c:forEach var="log" items="${logs}">
                        <div class="log-row" style="display:flex;gap:10px;padding:9px 14px;border-bottom:1px dashed #edf1f7;">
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
    var users = ${stats.userJson};

    renderChart('statusChart', {
        tooltip: {trigger: 'item'},
        legend: {bottom: 0, itemWidth: 9, itemHeight: 9, textStyle: {fontSize: 11}},
        series: [{type: 'pie', radius: ['44%', '68%'], center: ['50%', '44%'], data: statusData,
            label: {show: true, formatter: '{b}\n{c}', fontSize: 11},
            itemStyle: {borderRadius: 6, borderColor: '#fff', borderWidth: 2}}]
    });

    renderChart('reviewChart', {
        tooltip: {trigger: 'axis'},
        grid: {left: 38, right: 16, top: 24, bottom: 30},
        xAxis: {type: 'category', data: review.labels, axisLine: {lineStyle: {color: '#dbe3ef'}}, axisLabel: {fontSize: 10}},
        yAxis: {type: 'value', splitLine: {lineStyle: {color: '#eef2f8'}}, axisLabel: {fontSize: 10}},
        series: [{type: 'line', data: review.values, smooth: true, symbolSize: 6,
            lineStyle: {width: 2.5, color: '#4f46e5'}, areaStyle: {color: 'rgba(79,70,229,.10)'}}]
    });

    renderChart('userChart', {
        tooltip: {trigger: 'axis'},
        grid: {left: 38, right: 16, top: 24, bottom: 30},
        xAxis: {type: 'category', data: users.labels, axisLine: {lineStyle: {color: '#dbe3ef'}}, axisLabel: {fontSize: 10}},
        yAxis: {type: 'value', splitLine: {lineStyle: {color: '#eef2f8'}}, axisLabel: {fontSize: 10}},
        series: [{type: 'bar', data: users.values, barMaxWidth: 24,
            itemStyle: {borderRadius: [6, 6, 0, 0], color: '#0ea5e9'}}]
    });
});
</script>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
