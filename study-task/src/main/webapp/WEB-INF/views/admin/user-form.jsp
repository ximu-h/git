<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="editing" value="${not empty editUser}"/>
<c:set var="pageTitle" value="${editing ? '编辑用户' : '新增用户'}"/>
<c:set var="nav" value="users"/>
<%@ include file="/WEB-INF/views/common/admin-header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">ACCOUNT EDITOR</div>
        <h1>${editing ? '编辑用户' : '新增用户'}</h1>
        <p class="sub">${editing ? '修改账号资料、角色与启用状态。登录名创建后不可修改。' : '创建账号并分配角色，初始密码留空时默认为 123456。'}</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/admin/users"><svg class="ico"><use href="#i-arrow-left"/></svg>返回列表</a>
    </div>
</div>

<div class="detail-grid">
    <div class="panel">
        <div class="panel-body">
            <form method="post" action="${ctx}/admin/users/${editing ? 'update' : 'create'}" data-once>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${editing}"><input type="hidden" name="id" value="${editUser.id}"></c:if>
                <div class="form-grid">
                    <div class="field">
                        <label for="username">登录名<span class="req">*</span></label>
                        <input class="input" id="username" type="text" name="username" required pattern="[A-Za-z0-9_]{3,20}"
                               minlength="3" maxlength="20" ${editing ? 'readonly' : ''}
                               value="<c:out value='${editUser.username}'/>" placeholder="3-20 位字母、数字或下划线">
                        <c:if test="${editing}"><span class="hint">登录名不可修改。</span></c:if>
                    </div>
                    <div class="field">
                        <label for="realName">姓名<span class="req">*</span></label>
                        <input class="input" id="realName" type="text" name="realName" required maxlength="20"
                               value="<c:out value='${editUser.realName}'/>">
                    </div>
                    <c:if test="${not editing}">
                        <div class="field">
                            <label for="password">初始密码</label>
                            <input class="input" id="password" type="text" name="password" minlength="6" maxlength="32"
                                   placeholder="留空则为 123456" autocomplete="off">
                        </div>
                    </c:if>
                    <div class="field">
                        <label for="studentNo">学号</label>
                        <input class="input" id="studentNo" type="text" name="studentNo" maxlength="20"
                               value="<c:out value='${editUser.studentNo}'/>">
                    </div>
                    <div class="field">
                        <label for="roleId">角色<span class="req">*</span></label>
                        <select class="select" id="roleId" name="roleId" required>
                            <c:forEach var="role" items="${roles}">
                                <option value="${role.id}" ${editUser.roleId eq role.id ? 'selected' : ''}>${role.name}（${role.code}）</option>
                            </c:forEach>
                        </select>
                        <span class="hint">角色决定可访问的菜单与操作权限。</span>
                    </div>
                    <div class="field">
                        <label for="status">账号状态</label>
                        <select class="select" id="status" name="status">
                            <option value="1" ${empty editUser or editUser.status eq 1 ? 'selected' : ''}>启用</option>
                            <option value="0" ${editUser.status eq 0 ? 'selected' : ''}>停用</option>
                        </select>
                    </div>
                    <div class="field">
                        <label for="email">邮箱</label>
                        <input class="input" id="email" type="email" name="email" maxlength="60"
                               value="<c:out value='${editUser.email}'/>">
                    </div>
                    <div class="field">
                        <label for="phone">手机号</label>
                        <input class="input" id="phone" type="tel" name="phone" maxlength="20"
                               value="<c:out value='${editUser.phone}'/>">
                    </div>
                </div>
                <div class="form-actions">
                    <button class="btn btn-primary" type="submit"><svg class="ico"><use href="#i-check"/></svg>${editing ? '保存修改' : '创建账号'}</button>
                    <a class="btn" href="${ctx}/admin/users">取消</a>
                </div>
            </form>
        </div>
    </div>

    <aside>
        <div class="help-box">
            <strong>账号规则</strong><br>
            <ul style="margin:8px 0 0;padding-left:18px;">
                <li>登录名唯一，创建后不可更改。</li>
                <li>停用账号将立即无法登录，但历史任务与审核记录保留。</li>
                <li>系统至少保留一名启用状态的管理员。</li>
                <li>不能停用自己的账号或修改自己的角色。</li>
            </ul>
        </div>
        <c:if test="${editing}">
            <div class="panel" style="margin-top:16px;">
                <div class="panel-head"><h3 class="section-title" style="margin:0;">账号信息</h3></div>
                <div class="panel-body">
                    <div class="meta-list">
                        <div class="meta-row"><span>最近登录</span><strong>${empty editUser.lastLoginText ? '—' : editUser.lastLoginText}</strong></div>
                        <div class="meta-row"><span>创建时间</span><strong>${empty editUser.createTimeText ? '—' : editUser.createTimeText}</strong></div>
                    </div>
                    <form method="post" action="${ctx}/admin/users/reset-password" data-confirm="确认将该账号密码重置为 123456 吗？" style="margin-top:12px;">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="id" value="${editUser.id}">
                        <button class="btn btn-sm" type="submit"><svg class="ico"><use href="#i-lock"/></svg>重置密码</button>
                    </form>
                </div>
            </div>
        </c:if>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
