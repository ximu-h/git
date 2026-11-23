<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="课程模板"/>
<c:set var="nav" value="templates"/>
<%@ include file="/WEB-INF/views/common/admin-header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">COURSE TEMPLATES</div>
        <h1>课程模板</h1>
        <p class="sub">维护公共课程模板，学生可在课程表页面一键套用到自己的课表。</p>
    </div>
    <div class="page-actions">
        <a class="btn btn-primary" href="${ctx}/admin/templates/new"><svg class="ico"><use href="#i-plus"/></svg>新建模板</a>
    </div>
</div>

<div class="panel">
    <div class="panel-head"><h3 class="section-title" style="margin:0;">模板列表</h3><span class="pill">${fn:length(templates)} 个模板</span></div>
    <c:choose>
        <c:when test="${empty templates}">
            <div class="empty"><div class="empty-icon"><svg class="ico"><use href="#i-book-open"/></svg></div><h3>暂无课程模板</h3><p>创建模板后，学生可以快速生成自己的课程表。</p></div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead><tr><th>课程名称</th><th>教师</th><th>上课时间</th><th>地点</th><th>周次</th><th>创建人</th><th>操作</th></tr></thead>
                    <tbody>
                    <c:forEach var="t" items="${templates}">
                        <tr>
                            <td class="cell-title"><span class="tag-dot" style="background:${t.colorOrDefault};display:inline-block;margin-right:7px;"></span><c:out value="${t.name}"/></td>
                            <td class="small">${empty t.teacher ? '—' : t.teacher}</td>
                            <td class="small">${t.dayText} ${t.sectionText}</td>
                            <td class="small">${empty t.location ? '—' : t.location}</td>
                            <td class="small">${empty t.weeks ? '—' : t.weeks}</td>
                            <td class="small">${empty t.creatorName ? '—' : t.creatorName}</td>
                            <td>
                                <div class="actions">
                                    <a class="btn btn-sm" href="${ctx}/admin/templates/edit?id=${t.id}"><svg class="ico"><use href="#i-edit"/></svg>编辑</a>
                                    <form method="post" action="${ctx}/admin/templates/delete" data-confirm="确认删除模板“<c:out value='${t.name}'/>”吗？">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${t.id}">
                                        <button class="btn btn-sm btn-danger" type="submit">删除</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
