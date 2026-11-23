<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="个人中心"/>
<c:set var="nav" value="profile"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">MY ACCOUNT</div>
        <h1>个人中心</h1>
        <p class="sub">维护个人资料与账号安全，资料变更会同步到任务与审核页面。</p>
    </div>
</div>

<div class="profile-hero">
    <div class="avatar lg">${profileUser.initial}</div>
    <div style="flex:1;min-width:0;">
        <h2><c:out value="${profileUser.realName}"/> <span class="pill pill-approved">${profileUser.roleName}</span></h2>
        <p class="muted small" style="margin:4px 0 0;">
            @${profileUser.username}
            <c:if test="${not empty profileUser.studentNo}"> · 学号 ${profileUser.studentNo}</c:if>
            <c:if test="${not empty profileUser.email}"> · ${profileUser.email}</c:if>
        </p>
    </div>
    <div class="muted small" style="text-align:right;">
        <div>创建于 ${profileUser.createTimeText}</div>
        <div>最近登录 ${empty profileUser.lastLoginText ? '—' : profileUser.lastLoginText}</div>
    </div>
</div>

<c:if test="${profileUser.student and not empty stats}">
    <div class="stats-grid cols-5" style="margin:16px 0 18px;">
        <div class="stat-card"><span class="stat-icon violet"><svg class="ico"><use href="#i-layers"/></svg></span><div><div class="stat-value">${stats.total}</div><div class="stat-label">全部任务</div></div></div>
        <div class="stat-card"><span class="stat-icon green"><svg class="ico"><use href="#i-check-circle"/></svg></span><div><div class="stat-value">${stats.approved}</div><div class="stat-label">审核通过</div></div></div>
        <div class="stat-card"><span class="stat-icon amber"><svg class="ico"><use href="#i-clock"/></svg></span><div><div class="stat-value">${stats.pending}</div><div class="stat-label">待审核</div></div></div>
        <div class="stat-card"><span class="stat-icon sky"><svg class="ico"><use href="#i-flame"/></svg></span><div><div class="stat-value">${stats.focusMinutes}<small>分钟</small></div><div class="stat-label">累计专注</div></div></div>
        <div class="stat-card"><span class="stat-icon red"><svg class="ico"><use href="#i-alert"/></svg></span><div><div class="stat-value">${stats.overdue}</div><div class="stat-label">已逾期</div></div></div>
    </div>
</c:if>

<div class="profile-grid">
    <div class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">基本资料</h3><span class="pill">${profileUser.roleName}</span></div>
        <div class="panel-body">
            <form method="post" action="${ctx}/profile" data-once>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <div class="form-grid">
                    <div class="field">
                        <label>登录账号</label>
                        <input class="input" type="text" value="<c:out value='${profileUser.username}'/>" readonly>
                        <span class="hint">账号由管理员分配，不可修改。</span>
                    </div>
                    <div class="field">
                        <label for="realName">姓名<span class="req">*</span></label>
                        <input class="input" id="realName" type="text" name="realName" required maxlength="20"
                               value="<c:out value='${profileUser.realName}'/>">
                    </div>
                    <div class="field">
                        <label for="studentNo">学号</label>
                        <input class="input" id="studentNo" type="text" name="studentNo" maxlength="20"
                               value="<c:out value='${profileUser.studentNo}'/>">
                    </div>
                    <div class="field">
                        <label for="phone">手机号</label>
                        <input class="input" id="phone" type="tel" name="phone" maxlength="20"
                               value="<c:out value='${profileUser.phone}'/>">
                    </div>
                    <div class="field full">
                        <label for="email">邮箱</label>
                        <input class="input" id="email" type="email" name="email" maxlength="60"
                               value="<c:out value='${profileUser.email}'/>">
                    </div>
                </div>
                <div class="form-actions">
                    <button class="btn btn-primary" type="submit"><svg class="ico"><use href="#i-check"/></svg>保存资料</button>
                </div>
            </form>
        </div>
    </div>

    <div>
        <div class="panel">
            <div class="panel-head"><h3 class="section-title" style="margin:0;"><svg class="ico"><use href="#i-lock"/></svg>修改密码</h3></div>
            <div class="panel-body">
                <form method="post" action="${ctx}/profile/password" data-once>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <div class="field">
                        <label for="oldPassword">当前密码<span class="req">*</span></label>
                        <input class="input" id="oldPassword" type="password" name="oldPassword" required autocomplete="current-password">
                    </div>
                    <div class="field" style="margin-top:12px;">
                        <label for="newPassword">新密码<span class="req">*</span></label>
                        <input class="input" id="newPassword" type="password" name="newPassword" required minlength="6" maxlength="32" autocomplete="new-password">
                        <span class="hint">6-32 位，建议包含字母与数字。</span>
                    </div>
                    <div class="field" style="margin-top:12px;">
                        <label for="confirmPassword">确认新密码<span class="req">*</span></label>
                        <input class="input" id="confirmPassword" type="password" name="confirmPassword" required minlength="6" maxlength="32" autocomplete="new-password">
                    </div>
                    <div class="form-actions">
                        <button class="btn btn-dark" type="submit">更新密码</button>
                    </div>
                </form>
            </div>
        </div>
        <div class="help-box" style="margin-top:16px;">
            <strong>账号状态</strong><br>
            ${profileUser.statusText} · 修改密码后需要重新登录。若忘记密码，请联系管理员重置。
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
