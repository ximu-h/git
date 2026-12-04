<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="explicitCode" value="${requestScope.errorCode}"/>
<c:set var="statusCode" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<c:set var="code" value="${not empty explicitCode ? explicitCode : (not empty statusCode ? statusCode : '500')}"/>
<c:set var="title" value="${empty errorTitle ? (code eq '404' ? '页面走丢了' : code eq '403' ? '没有访问权限' : '系统开小差了') : errorTitle}"/>
<c:set var="message" value="${empty errorMessage ? (code eq '404' ? '你访问的页面不存在，可能已被移动或删除。' : code eq '403' ? '当前账号没有访问该功能的权限，请联系管理员分配角色权限。' : '服务器处理请求时出现异常，请稍后重试。') : errorMessage}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${code} · <c:out value="${title}"/></title>
    <link rel="stylesheet" href="${ctx}/assets/css/app.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/icons.jspf" %>
<div class="error-page">
    <div class="error-card">
        <div class="error-code">${code}</div>
        <h1><c:out value="${title}"/></h1>
        <p><c:out value="${message}"/></p>
        <div style="display:flex;gap:10px;justify-content:center;flex-wrap:wrap;">
            <a class="btn btn-primary" href="${ctx}/home">
                <svg class="ico"><use href="#i-home"/></svg>返回首页
            </a>
            <button class="btn" type="button" onclick="history.length > 1 ? history.back() : location.href='${ctx}/home'">
                <svg class="ico"><use href="#i-arrow-left"/></svg>返回上一页
            </button>
        </div>
    </div>
</div>
<script src="${ctx}/assets/js/app.js"></script>
</body>
</html>
