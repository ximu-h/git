<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="角色权限"/>
<c:set var="nav" value="roles"/>
<%@ include file="/WEB-INF/views/common/admin-header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">ACCESS CONTROL</div>
        <h1>角色权限</h1>
        <p class="sub">按角色配置功能权限，权限通过 Filter 在每次请求时校验，保存后相关账号重新登录生效。</p>
    </div>
</div>

<div class="detail-grid">
    <aside>
        <div class="panel">
            <div class="panel-head"><h3 class="section-title" style="margin:0;">角色列表</h3></div>
            <div class="panel-body tight">
                <c:forEach var="role" items="${roles}">
                    <a class="role-item ${selectedRole.id eq role.id ? 'active' : ''}" href="${ctx}/admin/roles?roleId=${role.id}"
                       style="display:flex;align-items:center;gap:11px;padding:12px 16px;border-bottom:1px dashed #edf1f7;text-decoration:none;color:inherit;${selectedRole.id eq role.id ? 'background:var(--brand-soft);' : ''}">
                        <span class="stat-icon violet" style="width:34px;height:34px;border-radius:10px;"><svg class="ico"><use href="#i-shield"/></svg></span>
                        <div style="flex:1;min-width:0;">
                            <div style="font-weight:750;font-size:13px;">${role.name}</div>
                            <div class="small muted">${role.code} · ${role.userCount} 个账号</div>
                        </div>
                        <c:if test="${selectedRole.id eq role.id}"><span class="pill pill-approved">当前</span></c:if>
                    </a>
                </c:forEach>
            </div>
        </div>
        <div class="help-box" style="margin-top:16px;">
            <strong>校验机制</strong><br>
            权限过滤器按请求路径匹配所需权限码；没有权限的账号将被拒绝访问并记录提示。
        </div>
    </aside>

    <div class="panel">
        <c:choose>
            <c:when test="${empty selectedRole}">
                <div class="empty"><h3>请选择一个角色</h3><p>在左侧选择角色后配置权限。</p></div>
            </c:when>
            <c:otherwise>
                <div class="panel-head">
                    <div>
                        <h3 class="section-title" style="margin:0;">${selectedRole.name}</h3>
                        <p class="panel-sub">${selectedRole.description}</p>
                    </div>
                    <span class="pill">${selectedRole.code}</span>
                </div>
                <div class="panel-body">
                    <form method="post" action="${ctx}/admin/roles/save" data-once>
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="roleId" value="${selectedRole.id}">
                        <c:forEach var="group" items="${permissionGroups}">
                            <div class="form-section">
                                <div class="perm-module">
                                    <span class="perm-module-name">${group.key}</span>
                                    <label class="check" style="margin:0;font-size:12px;color:var(--muted);">
                                        <input type="checkbox" class="perm-toggle-group"> 全选本组
                                    </label>
                                </div>
                                <div class="perm-grid">
                                    <c:forEach var="permission" items="${group.value}">
                                        <label class="check perm-item">
                                            <input type="checkbox" name="permissionIds" value="${permission.id}"
                                                   ${grantedIds.contains(permission.id) ? 'checked' : ''}>
                                            <span>
                                                <strong>${permission.name}</strong>
                                                <span class="small muted" style="display:block;">${permission.code}</span>
                                            </span>
                                        </label>
                                    </c:forEach>
                                </div>
                            </div>
                        </c:forEach>
                        <div class="form-actions">
                            <button class="btn btn-primary" type="submit"><svg class="ico"><use href="#i-check"/></svg>保存权限</button>
                        </div>
                    </form>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<script>
document.querySelectorAll('.perm-toggle-group').forEach(function (toggle) {
    toggle.addEventListener('change', function () {
        var section = toggle.closest('.form-section');
        section.querySelectorAll('input[name="permissionIds"]').forEach(function (box) {
            box.checked = toggle.checked;
        });
    });
});
</script>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
