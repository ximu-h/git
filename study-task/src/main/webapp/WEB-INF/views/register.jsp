<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>注册 · 学业任务台</title>
    <link rel="stylesheet" href="${ctx}/assets/css/app.css">
</head>
<body class="auth-body">
<%@ include file="/WEB-INF/views/common/icons.jspf" %>
<div class="auth-shell">
    <aside class="auth-aside">
        <div class="auth-brand">
            <span class="brand-mark"><svg class="ico"><use href="#i-logo"/></svg></span>
            学业任务台
        </div>
        <div class="auth-copy">
            <h1>从今天开始<br><span>管理你的学习节奏</span></h1>
            <p>注册学生账号后，即可创建课程表、拆解学习任务、使用番茄钟专注，并把完成的任务提交给教师审核。</p>
        </div>
        <div class="auth-points">
            <div class="auth-point">
                <span class="point-ico"><svg class="ico"><use href="#i-calendar"/></svg></span>
                <span>按周维护课程表，任务可关联具体课程。</span>
            </div>
            <div class="auth-point">
                <span class="point-ico"><svg class="ico"><use href="#i-check-circle"/></svg></span>
                <span>任务完成后提交审核，教师给出通过与驳回意见。</span>
            </div>
            <div class="auth-point">
                <span class="point-ico"><svg class="ico"><use href="#i-chart"/></svg></span>
                <span>学习统计与专注趋势，帮助你复盘每周投入。</span>
            </div>
        </div>
        <div class="auth-aside-foot">学生自助注册 · 教师与管理员账号由管理员创建</div>
    </aside>
    <main class="auth-main">
        <div>
            <h2>创建学生账号</h2>
            <p class="auth-sub">带 <span style="color:var(--red)">*</span> 为必填项，用户名注册后不可修改。</p>
        </div>
        <c:if test="${not empty error}">
            <div class="alert alert-danger" style="margin-top:18px;">
                <svg class="ico"><use href="#i-alert"/></svg>
                <span><c:out value="${error}"/></span>
            </div>
        </c:if>
        <form class="auth-form" method="post" action="${ctx}/register" data-once>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <div class="field-row">
                <div class="field">
                    <label for="username">用户名<span class="req">*</span></label>
                    <input class="input" id="username" type="text" name="username" required
                           minlength="3" maxlength="20" pattern="[A-Za-z0-9_]{3,20}"
                           autocomplete="username" placeholder="3-20 位字母数字下划线"
                           value="<c:out value='${username}'/>">
                </div>
                <div class="field">
                    <label for="realName">姓名<span class="req">*</span></label>
                    <input class="input" id="realName" type="text" name="realName" required maxlength="20"
                           placeholder="请输入真实姓名" value="<c:out value='${realName}'/>">
                </div>
            </div>
            <div class="field-row">
                <div class="field">
                    <label for="studentNo">学号</label>
                    <input class="input" id="studentNo" type="text" name="studentNo" maxlength="20"
                           placeholder="如 20230101" value="<c:out value='${studentNo}'/>">
                </div>
                <div class="field">
                    <label for="email">邮箱</label>
                    <input class="input" id="email" type="email" name="email" maxlength="80"
                           placeholder="name@example.com" value="<c:out value='${email}'/>">
                </div>
            </div>
            <div class="field-row">
                <div class="field">
                    <label for="password">密码<span class="req">*</span></label>
                    <input class="input" id="password" type="password" name="password" required
                           minlength="6" maxlength="32" autocomplete="new-password" placeholder="6-32 位">
                </div>
                <div class="field">
                    <label for="confirmPassword">确认密码<span class="req">*</span></label>
                    <input class="input" id="confirmPassword" type="password" name="confirmPassword" required
                           minlength="6" maxlength="32" autocomplete="new-password" placeholder="再次输入密码">
                </div>
            </div>
            <button class="btn btn-primary btn-block" type="submit">
                <svg class="ico"><use href="#i-user"/></svg>注册学生账号
            </button>
        </form>
        <p class="auth-foot">已有账号？<a href="${ctx}/login">返回登录</a></p>
    </main>
</div>
<script src="${ctx}/assets/js/app.js"></script>
</body>
</html>
