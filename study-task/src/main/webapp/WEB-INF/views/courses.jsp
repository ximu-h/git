<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="课程表"/>
<c:set var="nav" value="courses"/>
<c:set var="dayNames" value="${fn:split('周一,周二,周三,周四,周五,周六,周日', ',')}"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">WEEKLY SCHEDULE</div>
        <h1>课程表</h1>
        <p class="sub">按周维护课程安排，新建任务时可直接关联课程。</p>
    </div>
    <div class="page-actions">
        <a class="btn btn-primary" href="${ctx}/courses/new"><svg class="ico"><use href="#i-plus"/></svg>添加课程</a>
    </div>
</div>

<div class="panel">
    <div class="panel-head">
        <div>
            <h3 class="section-title" style="margin:0;"><svg class="ico"><use href="#i-calendar"/></svg>本周安排</h3>
            <p class="panel-sub">共 ${fn:length(courses)} 门课程，按星期与节次展示。</p>
        </div>
    </div>
    <div class="panel-body">
        <div class="week-scroll">
            <div class="week-grid">
                <c:forEach begin="1" end="7" var="day">
                    <div class="day-col">
                        <div class="day-head">
                            <span>${dayNames[day - 1]}</span>
                            <span class="day-count">${fn:length(coursesByDay[day])} 门</span>
                        </div>
                        <c:choose>
                            <c:when test="${empty coursesByDay[day]}">
                                <div class="board-empty" style="min-height:74px;display:grid;place-items:center;">无课程</div>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="c" items="${coursesByDay[day]}">
                                    <div class="course-chip" style="--course-color:${c.colorOrDefault};">
                                        <div class="course-chip-name"><c:out value="${c.name}"/></div>
                                        <div class="course-chip-meta">
                                            ${c.sectionText} · ${c.timeText}<br>
                                            <c:out value="${empty c.location ? '地点待定' : c.location}"/>
                                            <c:if test="${not empty c.teacher}"> · <c:out value="${c.teacher}"/></c:if>
                                        </div>
                                        <div class="course-actions">
                                            <a class="btn btn-sm btn-ghost" href="${ctx}/courses/edit?id=${c.id}">编辑</a>
                                            <form method="post" action="${ctx}/courses/delete" data-confirm="确定删除课程「${fn:escapeXml(c.name)}」吗？关联任务的课程会被清空。">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${c.id}">
                                                <button class="btn btn-sm btn-danger" type="submit">删除</button>
                                            </form>
                                        </div>
                                    </div>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
</div>

<div class="detail-grid" style="margin-top:18px;">
    <div class="panel">
        <div class="panel-head">
            <div>
                <h3 class="section-title" style="margin:0;"><svg class="ico"><use href="#i-layers"/></svg>课程模板</h3>
                <p class="panel-sub">管理员维护的公共课程，可一键套用到自己的课表。</p>
            </div>
        </div>
        <div class="panel-body">
            <c:choose>
                <c:when test="${empty templates}">
                    <p class="small muted">暂无公共课程模板。</p>
                </c:when>
                <c:otherwise>
                    <div class="template-list">
                        <c:forEach var="tpl" items="${templates}">
                            <div class="template-card">
                                <div style="min-width:0;">
                                    <div class="name"><c:out value="${tpl.name}"/></div>
                                    <div class="meta">${tpl.dayText} ${tpl.sectionText} · <c:out value="${empty tpl.teacher ? '教师待定' : tpl.teacher}"/></div>
                                </div>
                                <form method="post" action="${ctx}/courses/apply-template">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="templateId" value="${tpl.id}">
                                    <button class="btn btn-sm" type="submit">套用</button>
                                </form>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <aside class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">使用说明</h3></div>
        <div class="panel-body">
            <div class="help-box">
                <strong>课程冲突校验</strong><br>
                同一星期、同一时间段内不能安排两门课程，保存时会自动检查。<br><br>
                <strong>关联任务</strong><br>
                在任务表单中选择课程后，任务详情会显示课程名称，便于按课程复盘学习投入。
            </div>
            <a class="btn btn-block" style="margin-top:14px;" href="${ctx}/tasks/new">
                <svg class="ico"><use href="#i-plus"/></svg>基于课程创建任务
            </a>
        </div>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
