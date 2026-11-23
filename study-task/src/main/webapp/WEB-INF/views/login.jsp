<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>登录 · 学业任务台</title>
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
            <h1>让每一次学习<br><span>都有计划、有反馈</span></h1>
            <p>从任务创建、执行、提交审核，到教师评定与数据复盘，一条完整的学习闭环。</p>
        </div>
        <div class="auth-points">
            <div class="auth-point">
                <span class="point-ico"><svg class="ico"><use href="#i-list"/></svg></span>
                <span>任务看板与状态流转：待办、进行中、待审核、已通过、已驳回。</span>
            </div>
            <div class="auth-point">
                <span class="point-ico"><svg class="ico"><use href="#i-shield"/></svg></span>
                <span>学生、教师、管理员三类角色，登录鉴权与权限过滤双层校验。</span>
            </div>
            <div class="auth-point">
                <span class="point-ico"><svg class="ico"><use href="#i-clock"/></svg></span>
                <span>番茄专注计时与学习统计，专注时长自动记入任务实际投入。</span>
            </div>
        </div>
        <div class="auth-aside-foot">JAVA WEB 课程设计 · Servlet + JSP + JDBC</div>
    </aside>
    <main class="auth-main">
        <div>
            <h2>欢迎回来</h2>
            <p class="auth-sub">使用学习账号登录，继续你的学习计划。</p>
        </div>
        <c:if test="${not empty error}">
            <div class="alert alert-danger" style="margin-top:18px;">
                <svg class="ico"><use href="#i-alert"/></svg>
                <span><c:out value="${error}"/></span>
            </div>
        </c:if>
        <c:if test="${not empty sessionScope.flash}">
            <div class="alert alert-info" style="margin-top:18px;">
                <svg class="ico"><use href="#i-check-circle"/></svg>
                <span><c:out value="${sessionScope.flash.message}"/></span>
            </div>
            <c:remove var="flash" scope="session"/>
        </c:if>
        <form class="auth-form" method="post" action="${ctx}/login" data-once>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="redirect" value="<c:out value='${redirect}'/>">
            <div class="field">
                <label for="username">用户名 / 学号</label>
                <input class="input" id="username" type="text" name="username" required maxlength="20"
                       autocomplete="username" placeholder="请输入用户名"
                       value="<c:out value='${username}'/>">
            </div>
            <div class="field">
                <label for="password">密码</label>
                <input class="input" id="password" type="password" name="password" required maxlength="32"
                       autocomplete="current-password" placeholder="请输入密码">
            </div>
            <button class="btn btn-primary btn-block" type="submit">
                <svg class="ico"><use href="#i-lock"/></svg>登 录
            </button>
        </form>
        <p class="auth-foot">还没有账号？<a href="${ctx}/register">注册学生账号</a> · <a href="${ctx}/notices">查看公告</a></p>
        <div class="auth-demo">
            <div class="auth-demo-title">演示账号</div>
            <div class="auth-demo-row">管理员 <code>admin</code> / <code>admin123</code></div>
            <div class="auth-demo-row">教师 <code>teacher01</code> / <code>123456</code></div>
            <div class="auth-demo-row">学生 <code>student01</code> / <code>123456</code></div>
        </div>
    </main>
</div>
<script src="${ctx}/assets/js/app.js"></script>
</body>
</html>
