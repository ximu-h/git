<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="学习统计"/>
<c:set var="nav" value="stats"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">LEARNING INSIGHTS</div>
        <h1>学习统计</h1>
        <p class="sub">把任务推进与专注投入变成看得见的趋势，最近 ${days} 天的数据实时汇总。</p>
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

<div class="stats-grid cols-3" style="margin-bottom:18px;">
    <div class="stat-card">
        <span class="stat-icon violet"><svg class="ico"><use href="#i-layers"/></svg></span>
        <div><div class="stat-value">${stats.total}</div><div class="stat-label">全部任务</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon green"><svg class="ico"><use href="#i-check-circle"/></svg></span>
        <div><div class="stat-value">${stats.approved}</div><div class="stat-label">审核通过</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon amber"><svg class="ico"><use href="#i-clock"/></svg></span>
        <div><div class="stat-value">${stats.pending}</div><div class="stat-label">待审核</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon red"><svg class="ico"><use href="#i-alert"/></svg></span>
        <div><div class="stat-value">${stats.overdue}</div><div class="stat-label">已逾期</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon sky"><svg class="ico"><use href="#i-flame"/></svg></span>
        <div><div class="stat-value">${stats.focusMinutes}<small>分钟</small></div><div class="stat-label">累计专注</div></div>
    </div>
</div>

<div class="chart-grid">
    <div class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">任务状态分布</h3></div>
        <div class="panel-body"><div class="chart sm" id="statusChart"></div></div>
    </div>
    <div class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">每日完成任务</h3></div>
        <div class="panel-body"><div class="chart sm" id="completedChart"></div></div>
    </div>
    <div class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">每日专注分钟</h3></div>
        <div class="panel-body"><div class="chart sm" id="focusChart"></div></div>
    </div>
    <div class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">各课程专注投入</h3></div>
        <div class="panel-body"><div class="chart sm" id="courseChart"></div></div>
    </div>
</div>

<div class="detail-grid" style="margin-top:18px;">
    <div class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">最近审核动态</h3></div>
        <div class="panel-body">
            <c:choose>
                <c:when test="${empty stats.recentReviews}">
                    <p class="muted small">暂无审核记录，提交任务后可在这里查看审核结果。</p>
                </c:when>
                <c:otherwise>
                    <div class="timeline">
                        <c:forEach var="r" items="${stats.recentReviews}">
                            <div class="timeline-item ${r.action eq 'APPROVE' ? 'ok' : 'bad'}">
                                <div class="timeline-dot"></div>
                                <div class="timeline-body">
                                    <div class="timeline-title">
                                        <c:out value="${r.taskTitle}"/>
                                        <span class="pill ${r.action eq 'APPROVE' ? 'pill-approved' : 'pill-rejected'}">${r.actionLabel}</span>
                                    </div>
                                    <div class="timeline-meta">${r.reviewerName} · ${r.createTimeText}</div>
                                    <c:if test="${not empty r.comment}"><div class="timeline-comment"><c:out value="${r.comment}"/></div></c:if>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
    <div>
        <div class="panel">
            <div class="panel-head"><h3 class="section-title" style="margin:0;">学习资产</h3></div>
            <div class="panel-body">
                <div class="meta-list">
                    <div class="meta-row"><span>完成番茄</span><strong>${stats.sessions} 次</strong></div>
                    <div class="meta-row"><span>今日专注</span><strong>${stats.todayMinutes} 分钟</strong></div>
                    <div class="meta-row"><span>课程数量</span><strong>${stats.courses} 门</strong></div>
                    <div class="meta-row"><span>任务标签</span><strong>${stats.tags} 个</strong></div>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="${ctx}/assets/js/echarts.min.js"></script>
<script>
window.addEventListener("load", function () {
    var statusData = ${stats.statusJson};
    var completed = ${stats.completedJson};
    var focus = ${stats.focusJson};
    var courseFocus = ${stats.courseFocusJson};

    renderChart('statusChart', {
        tooltip: {trigger: 'item'},
        legend: {bottom: 0, itemWidth: 9, itemHeight: 9, textStyle: {fontSize: 11}},
        series: [{
            type: 'pie', radius: ['46%', '70%'], center: ['50%', '45%'],
            data: statusData, avoidLabelOverlap: true,
            label: {show: true, fontSize: 11, formatter: '{b}\n{c}'},
            itemStyle: {borderRadius: 6, borderColor: '#fff', borderWidth: 2}
        }]
    });

    renderChart('completedChart', {
        tooltip: {trigger: 'axis'},
        grid: {left: 38, right: 16, top: 20, bottom: 28},
        xAxis: {type: 'category', data: completed.labels, axisLine: {lineStyle: {color: '#dbe3ef'}}, axisLabel: {fontSize: 10}},
        yAxis: {type: 'value', splitLine: {lineStyle: {color: '#eef2f8'}}, axisLabel: {fontSize: 10}},
        series: [{type: 'line', data: completed.values, smooth: true, symbolSize: 6, lineStyle: {width: 2.5},
            areaStyle: {color: 'rgba(79,70,229,.10)'}}]
    });

    renderChart('focusChart', {
        tooltip: {trigger: 'axis'},
        grid: {left: 38, right: 16, top: 20, bottom: 28},
        xAxis: {type: 'category', data: focus.labels, axisLine: {lineStyle: {color: '#dbe3ef'}}, axisLabel: {fontSize: 10}},
        yAxis: {type: 'value', splitLine: {lineStyle: {color: '#eef2f8'}}, axisLabel: {fontSize: 10}},
        series: [{type: 'line', data: focus.values, smooth: true, symbolSize: 6, lineStyle: {width: 2.5, color: '#0ea5e9'},
            areaStyle: {color: 'rgba(14,165,233,.12)'}}]
    });

    renderChart('courseChart', {
        tooltip: {trigger: 'axis'},
        grid: {left: 38, right: 16, top: 20, bottom: 28},
        xAxis: {type: 'category', data: (courseFocus || []).map(function (d) { return d.name; }),
            axisLine: {lineStyle: {color: '#dbe3ef'}}, axisLabel: {fontSize: 10, interval: 0, rotate: 12}},
        yAxis: {type: 'value', splitLine: {lineStyle: {color: '#eef2f8'}}, axisLabel: {fontSize: 10}},
        series: [{type: 'bar', barMaxWidth: 28,
            data: (courseFocus || []).map(function (d) { return d.total; }),
            itemStyle: {borderRadius: [6, 6, 0, 0], color: '#4f46e5'}}]
    });
});
</script>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
