<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="公告管理"/>
<c:set var="nav" value="teacher-notices"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">TEACHER ANNOUNCEMENTS</div>
        <h1>公告管理</h1>
        <p class="sub">发布课程通知与审核提醒，学生和教师可在公告页查看；只能管理自己发布的公告。</p>
    </div>
    <div class="page-actions">
        <a class="btn btn-primary" href="${ctx}/teacher/notices/new">
            <svg class="ico"><use href="#i-plus"/></svg>发布公告
        </a>
    </div>
</div>

<div class="panel">
    <div class="panel-body tight">
        <form method="get" action="${ctx}/teacher/notices" class="filter-form">
            <div class="filter-search">
                <svg class="ico"><use href="#i-search"/></svg>
                <input class="input" type="search" name="keyword" placeholder="公告标题 / 内容"
                       value="<c:out value='${keyword}'/>">
            </div>
            <button class="btn" type="submit"><svg class="ico"><use href="#i-filter"/></svg>筛选</button>
            <c:if test="${not empty keyword}">
                <a class="btn btn-ghost" href="${ctx}/teacher/notices">重置</a>
            </c:if>
        </form>
    </div>
</div>

<div class="panel" style="margin-top:16px;">
    <div class="panel-head">
        <h3 class="section-title" style="margin:0;">我发布的公告</h3>
        <span class="pill">共 ${page.total} 条</span>
    </div>
    <c:choose>
        <c:when test="${empty page.list}">
            <div class="empty">
                <div class="empty-icon"><svg class="ico"><use href="#i-bell"/></svg></div>
                <h3>还没有发布公告</h3>
                <p>发布课程调整、作业提醒等通知，学生登录后即可看到。</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                    <tr><th>标题</th><th>类型</th><th>状态</th><th>发布时间</th><th>操作</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="n" items="${page.list}">
                        <tr>
                            <td class="cell-title">
                                <c:if test="${n.pinned}"><span class="pin-flag">置顶</span></c:if>
                                <c:out value="${n.title}"/>
                                <div class="cell-sub"><c:out value="${n.summary}"/></div>
                            </td>
                            <td><span class="pill ${n.typeClass}">${n.typeLabel}</span></td>
                            <td>
                                <span class="pill ${n.published ? 'pill-approved' : 'pill-canceled'}">
                                    ${n.published ? '已发布' : '草稿'}
                                </span>
                            </td>
                            <td class="num small">${n.createTimeText}</td>
                            <td>
                                <div class="actions">
                                    <a class="btn btn-sm" href="${ctx}/teacher/notices/edit?id=${n.id}">
                                        <svg class="ico"><use href="#i-edit"/></svg>编辑
                                    </a>
                                    <form method="post" action="${ctx}/teacher/notices/delete"
                                          data-confirm="确认删除公告“<c:out value='${n.title}'/>”吗？">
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
                <c:url var="pagerBase" value="/teacher/notices">
                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                </c:url>
                <ui:pager page="${page}" base="${pagerBase}"/>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
