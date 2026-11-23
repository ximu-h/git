<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="用户管理"/>
<c:set var="nav" value="users"/>
<%@ include file="/WEB-INF/views/common/admin-header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">USER DIRECTORY</div>
        <h1>用户管理</h1>
        <p class="sub">管理系统账号、角色分配与启停用状态，账号停用后无法登录。</p>
    </div>
    <div class="page-actions">
        <a class="btn btn-primary" href="${ctx}/admin/users/new"><svg class="ico"><use href="#i-plus"/></svg>新增用户</a>
    </div>
</div>

<div class="panel">
    <div class="panel-body tight">
        <form method="get" action="${ctx}/admin/users" class="filter-form">
            <div class="filter-search">
                <svg class="ico"><use href="#i-search"/></svg>
                <input class="input" type="search" name="keyword" placeholder="账号 / 姓名 / 学号" value="<c:out value='${keyword}'/>">
            </div>
            <select class="select" name="roleId">
                <option value="">全部角色</option>
                <c:forEach var="role" items="${roles}">
                    <option value="${role.id}" ${roleId eq role.id ? 'selected' : ''}>${role.name}</option>
                </c:forEach>
            </select>
            <select class="select" name="status">
                <option value="-1" ${empty status ? 'selected' : ''}>全部状态</option>
                <option value="1" ${status eq 1 ? 'selected' : ''}>启用</option>
                <option value="0" ${status eq 0 ? 'selected' : ''}>停用</option>
            </select>
            <button class="btn" type="submit"><svg class="ico"><use href="#i-filter"/></svg>筛选</button>
            <c:if test="${not empty keyword or not empty roleId or not empty status}">
                <a class="btn btn-ghost" href="${ctx}/admin/users">重置</a>
            </c:if>
        </form>
    </div>
</div>

<div class="panel" style="margin-top:16px;">
    <div class="panel-head">
        <h3 class="section-title" style="margin:0;">账号列表</h3>
        <span class="pill">共 ${page.total} 个账号</span>
    </div>
    <c:choose>
        <c:when test="${empty page.list}">
            <div class="empty"><div class="empty-icon"><svg class="ico"><use href="#i-users"/></svg></div><h3>没有匹配的账号</h3><p>调整筛选条件，或新增一个用户。</p></div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                    <tr><th>用户</th><th>学号</th><th>角色</th><th>状态</th><th>最近登录</th><th>创建时间</th><th>操作</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="u" items="${page.list}">
                        <tr>
                            <td>
                                <div style="display:flex;align-items:center;gap:9px;">
                                    <span class="avatar sm">${u.initial}</span>
                                    <div>
                                        <div class="cell-title"><c:out value="${u.realName}"/></div>
                                        <div class="cell-sub">@${u.username}${not empty u.email ? ' · '.concat(u.email) : ''}</div>
                                    </div>
                                </div>
                            </td>
                            <td class="num small">${empty u.studentNo ? '—' : u.studentNo}</td>
                            <td><span class="pill ${u.roleCode eq 'ADMIN' ? 'pill-approved' : u.roleCode eq 'TEACHER' ? 'pill-doing' : 'pill-todo'}">${u.roleName}</span></td>
                            <td><span class="pill ${u.active ? 'pill-approved' : 'pill-canceled'}">${u.statusText}</span></td>
                            <td class="num small">${empty u.lastLoginText ? '—' : u.lastLoginText}</td>
                            <td class="num small">${empty u.createTimeText ? '—' : u.createTimeText}</td>
                            <td>
                                <div class="actions">
                                    <a class="btn btn-sm" href="${ctx}/admin/users/edit?id=${u.id}"><svg class="ico"><use href="#i-edit"/></svg>编辑</a>
                                    <form method="post" action="${ctx}/admin/users/toggle" data-confirm="确认${u.active ? '停用' : '启用'}账号 @${u.username} 吗？">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${u.id}">
                                        <button class="btn btn-sm ${u.active ? 'btn-danger' : ''}" type="submit">${u.active ? '停用' : '启用'}</button>
                                    </form>
                                    <form method="post" action="${ctx}/admin/users/reset-password" data-confirm="确认将 @${u.username} 的密码重置为 123456 吗？">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${u.id}">
                                        <button class="btn btn-sm btn-ghost" type="submit">重置密码</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
            <div class="panel-foot">
                <c:url var="pagerBase" value="/admin/users">
                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                    <c:if test="${not empty roleId}"><c:param name="roleId" value="${roleId}"/></c:if>
                    <c:if test="${not empty status}"><c:param name="status" value="${status}"/></c:if>
                </c:url>
                <ui:pager page="${page}" base="${pagerBase}"/>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
