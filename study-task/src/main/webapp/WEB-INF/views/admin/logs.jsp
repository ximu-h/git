<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="操作日志"/>
<c:set var="nav" value="logs"/>
<%@ include file="/WEB-INF/views/common/admin-header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">AUDIT TRAIL</div>
        <h1>操作日志</h1>
        <p class="sub">记录登录与所有写操作，包含操作人、模块、参数（已脱敏）、IP、耗时与结果。</p>
    </div>
    <div class="page-actions">
        <form method="post" action="${ctx}/admin/logs/clean" data-confirm="确认清理历史日志吗？该操作不可恢复。"
              style="display:flex;gap:8px;align-items:center;">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <select class="select" name="days" style="width:auto;">
                <option value="30">保留 30 天</option>
                <option value="90">保留 90 天</option>
                <option value="180">保留 180 天</option>
                <option value="365">保留 365 天</option>
            </select>
            <button class="btn btn-danger" type="submit"><svg class="ico"><use href="#i-trash"/></svg>清理</button>
        </form>
    </div>
</div>

<div class="stats-grid cols-3" style="margin-bottom:16px;">
    <div class="stat-card"><span class="stat-icon sky"><svg class="ico"><use href="#i-history"/></svg></span><div><div class="stat-value">${todayCount}</div><div class="stat-label">今日操作</div></div></div>
    <div class="stat-card"><span class="stat-icon violet"><svg class="ico"><use href="#i-clipboard"/></svg></span><div><div class="stat-value">${totalCount}</div><div class="stat-label">日志总量</div></div></div>
    <div class="stat-card"><span class="stat-icon green"><svg class="ico"><use href="#i-shield"/></svg></span><div><div class="stat-value">${page.size}</div><div class="stat-label">每页条数</div></div></div>
</div>

<div class="panel">
    <div class="panel-body tight">
        <form method="get" action="${ctx}/admin/logs" class="filter-form">
            <div class="filter-search">
                <svg class="ico"><use href="#i-search"/></svg>
                <input class="input" type="search" name="keyword" placeholder="账号 / 动作 / URI" value="<c:out value='${keyword}'/>">
            </div>
            <select class="select" name="module">
                <option value="">全部模块</option>
                <c:forEach var="m" items="${modules}">
                    <option value="${m}" ${module eq m ? 'selected' : ''}>${m}</option>
                </c:forEach>
            </select>
            <select class="select" name="success">
                <option value="-1" ${empty success ? 'selected' : ''}>全部结果</option>
                <option value="1" ${success eq 1 ? 'selected' : ''}>成功</option>
                <option value="0" ${success eq 0 ? 'selected' : ''}>失败</option>
            </select>
            <button class="btn" type="submit"><svg class="ico"><use href="#i-filter"/></svg>筛选</button>
            <c:if test="${not empty keyword or not empty module or not empty success}"><a class="btn btn-ghost" href="${ctx}/admin/logs">重置</a></c:if>
        </form>
    </div>
</div>

<div class="panel" style="margin-top:16px;">
    <div class="panel-head"><h3 class="section-title" style="margin:0;">日志明细</h3><span class="pill">共 ${page.total} 条</span></div>
    <c:choose>
        <c:when test="${empty page.list}">
            <div class="empty"><div class="empty-icon"><svg class="ico"><use href="#i-inbox"/></svg></div><h3>没有匹配的日志</h3><p>调整筛选条件后重试。</p></div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead><tr><th>时间</th><th>操作人</th><th>模块 / 动作</th><th>请求</th><th>参数</th><th>IP</th><th>结果</th><th>耗时</th></tr></thead>
                    <tbody>
                    <c:forEach var="log" items="${page.list}">
                        <tr>
                            <td class="num small" style="white-space:nowrap;">${log.createTimeText}</td>
                            <td>
                                <div class="cell-title">${empty log.username ? '匿名' : log.username}</div>
                                <div class="cell-sub">${empty log.roleCode ? '—' : log.roleCode}</div>
                            </td>
                            <td><div class="cell-title">${log.action}</div><div class="cell-sub">${log.module}</div></td>
                            <td class="small"><span class="pill pill-todo">${log.method}</span><div class="cell-sub" style="max-width:220px;word-break:break-all;">${log.uri}</div></td>
                            <td class="small" style="max-width:260px;word-break:break-all;">${empty log.params ? '—' : log.params}</td>
                            <td class="num small">${empty log.ip ? '—' : log.ip}</td>
                            <td><span class="pill ${log.resultClass}">${log.resultText}</span><div class="cell-sub">HTTP ${log.statusCode}</div></td>
                            <td class="num small">${log.durationText}</td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
            <div class="panel-foot">
                <c:url var="pagerBase" value="/admin/logs">
                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                    <c:if test="${not empty module}"><c:param name="module" value="${module}"/></c:if>
                    <c:if test="${not empty success}"><c:param name="success" value="${success}"/></c:if>
                </c:url>
                <ui:pager page="${page}" base="${pagerBase}"/>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
