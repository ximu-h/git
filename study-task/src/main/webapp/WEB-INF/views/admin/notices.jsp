<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="公告管理"/>
<c:set var="nav" value="notices"/>
<%@ include file="/WEB-INF/views/common/admin-header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">ANNOUNCEMENT CENTER</div>
        <h1>公告管理</h1>
        <p class="sub">发布系统通知、课程调整与审核提醒，可设置置顶与草稿状态。</p>
    </div>
    <div class="page-actions">
        <a class="btn btn-primary" href="${ctx}/admin/notices/new"><svg class="ico"><use href="#i-plus"/></svg>发布公告</a>
    </div>
</div>

<div class="panel">
    <div class="panel-body tight">
        <form method="get" action="${ctx}/admin/notices" class="filter-form">
            <div class="filter-search">
                <svg class="ico"><use href="#i-search"/></svg>
                <input class="input" type="search" name="keyword" placeholder="公告标题 / 内容" value="<c:out value='${keyword}'/>">
            </div>
            <select class="select" name="status">
                <option value="-1" ${empty status ? 'selected' : ''}>全部状态</option>
                <option value="1" ${status eq 1 ? 'selected' : ''}>已发布</option>
                <option value="0" ${status eq 0 ? 'selected' : ''}>草稿</option>
            </select>
            <button class="btn" type="submit"><svg class="ico"><use href="#i-filter"/></svg>筛选</button>
            <c:if test="${not empty keyword or not empty status}"><a class="btn btn-ghost" href="${ctx}/admin/notices">重置</a></c:if>
        </form>
    </div>
</div>

<div class="panel" style="margin-top:16px;">
    <div class="panel-head">
        <h3 class="section-title" style="margin:0;">公告列表</h3>
        <span class="pill">共 ${page.total} 条</span>
    </div>
    <c:choose>
        <c:when test="${empty page.list}">
            <div class="empty"><div class="empty-icon"><svg class="ico"><use href="#i-bell"/></svg></div><h3>暂无公告</h3><p>发布第一条系统公告。</p></div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead><tr><th>标题</th><th>类型</th><th>状态</th><th>发布人</th><th>发布时间</th><th>操作</th></tr></thead>
                    <tbody>
                    <c:forEach var="n" items="${page.list}">
                        <tr>
                            <td class="cell-title">
                                <c:if test="${n.pinned}"><span class="pin-flag">置顶</span></c:if>
                                <c:out value="${n.title}"/>
                                <div class="cell-sub"><c:out value="${n.summary}"/></div>
                            </td>
                            <td><span class="pill ${n.typeClass}">${n.typeLabel}</span></td>
                            <td><span class="pill ${n.published ? 'pill-approved' : 'pill-canceled'}">${n.published ? '已发布' : '草稿'}</span></td>
                            <td class="small">${empty n.publisherName ? '—' : n.publisherName}</td>
                            <td class="num small">${n.createTimeText}</td>
                            <td>
                                <div class="actions">
                                    <a class="btn btn-sm" href="${ctx}/admin/notices/edit?id=${n.id}"><svg class="ico"><use href="#i-edit"/></svg>编辑</a>
                                    <form method="post" action="${ctx}/admin/notices/delete" data-confirm="确认删除公告“<c:out value='${n.title}'/>”吗？">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${n.id}">
                                        <button class="btn btn-sm btn-danger" type="submit">删除</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
            <div class="panel-foot">
                <c:url var="pagerBase" value="/admin/notices">
                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                    <c:if test="${not empty status}"><c:param name="status" value="${status}"/></c:if>
                </c:url>
                <ui:pager page="${page}" base="${pagerBase}"/>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
