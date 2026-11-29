<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="数据统计"/>
<c:set var="nav" value="stats"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">REVIEW ANALYTICS</div>
        <h1>审核数据统计</h1>
        <p class="sub">关注待审核积压与自己的审核节奏，最近 ${days} 天的审核趋势。</p>
    </div>
    <div class="page-actions">
        <form method="get" action="${ctx}/stats" class="filter-form" style="margin:0;">
            <select class="select" name="days" onchange="this.form.submit()">
                <option value="7" ${days eq 7 ? 'selected' : ''}>最近 7 天</option>
                <option value="14" ${days eq 14 ? 'selected' : ''}>最近 14 天</option>
                <option value="30" ${days eq 30 ? 'selected' : ''}>最近 30 天</option>
            </select>
        </form>
        <a class="btn btn-primary" href="${ctx}/review"><svg class="ico"><use href="#i-check-circle"/></svg>去审核</a>
    </div>
</div>

<div class="stats-grid cols-5" style="margin-bottom:18px;">
    <div class="stat-card">
        <span class="stat-icon amber"><svg class="ico"><use href="#i-clock"/></svg></span>
        <div><div class="stat-value">${stats.pendingCount}</div><div class="stat-label">待审核</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon violet"><svg class="ico"><use href="#i-clipboard"/></svg></span>
        <div><div class="stat-value">${stats.reviewedByMe}</div><div class="stat-label">我审核过</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon sky"><svg class="ico"><use href="#i-calendar"/></svg></span>
        <div><div class="stat-value">${stats.todayReviewed}</div><div class="stat-label">今日审核</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon green"><svg class="ico"><use href="#i-check"/></svg></span>
        <div><div class="stat-value">${stats.approvedTotal}</div><div class="stat-label">累计通过</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon red"><svg class="ico"><use href="#i-x"/></svg></span>
        <div><div class="stat-value">${stats.rejectedTotal}</div><div class="stat-label">累计驳回</div></div>
    </div>
</div>

<div class="chart-grid">
    <div class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">每日审核量</h3></div>
        <div class="panel-body"><div class="chart" id="reviewChart"></div></div>
    </div>
    <div class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">审核结果占比</h3></div>
        <div class="panel-body"><div class="chart" id="actionChart"></div></div>
    </div>
    <div class="panel span-2">
        <div class="panel-head">
            <div>
                <h3 class="section-title" style="margin:0;">学生学习排行榜</h3>
                <p class="panel-sub">按审核通过任务数与累计专注分钟排序。</p>
            </div>
            <span class="pill pill-approved">共 ${stats.totalReviews} 次审核</span>
        </div>
        <div class="panel-body">
            <c:choose>
                <c:when test="${empty stats.ranking}">
                    <p class="muted small">暂无学生数据。</p>
                </c:when>
                <c:otherwise>
                    <div class="rank-list">
                        <c:forEach var="row" items="${stats.ranking}" varStatus="st">
                            <div class="rank-row">
                                <span class="rank-no">${st.index + 1}</span>
                                <div class="rank-main">
                                    <div class="rank-name"><c:out value="${row.real_name}"/></div>
                                    <div class="rank-sub">${row.student_no} · 通过 ${row.approved} 个任务</div>
                                </div>
                                <span class="rank-value">${row.minutes} 分钟</span>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<script src="${ctx}/assets/js/echarts.min.js"></script>
<script>
window.addEventListener("load", function () {
    var review = ${stats.reviewJson};
    var actions = ${stats.actionJson};

    renderChart('reviewChart', {
        tooltip: {trigger: 'axis'},
        grid: {left: 38, right: 16, top: 24, bottom: 30},
        xAxis: {type: 'category', data: review.labels, axisLine: {lineStyle: {color: '#dbe3ef'}}, axisLabel: {fontSize: 10}},
        yAxis: {type: 'value', splitLine: {lineStyle: {color: '#eef2f8'}}, axisLabel: {fontSize: 10}},
        series: [{type: 'bar', data: review.values, barMaxWidth: 22,
            itemStyle: {borderRadius: [6, 6, 0, 0], color: '#4f46e5'}}]
    });

    renderChart('actionChart', {
        tooltip: {trigger: 'item'},
        legend: {bottom: 0, itemWidth: 9, itemHeight: 9, textStyle: {fontSize: 11}},
        series: [{
            type: 'pie', radius: ['42%', '66%'], center: ['50%', '44%'],
            data: actions,
            label: {show: true, formatter: '{b}\n{d}%', fontSize: 11},
            itemStyle: {borderRadius: 6, borderColor: '#fff', borderWidth: 2}
        }]
    });
});
</script>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
