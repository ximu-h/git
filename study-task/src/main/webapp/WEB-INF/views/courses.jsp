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
        <p class="sub">课程表由教师统一维护，学生只读；新建任务时仍可关联课程。</p>
    </div>
    <div class="page-actions">
        <span class="pill pill-pending"><svg class="ico"><use href="#i-lock"/></svg>只读</span>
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
                <h3 class="section-title" style="margin:0;"><svg class="ico"><use href="#i-lock"/></svg>课表维护说明</h3>
                <p class="panel-sub">学生账号不能新增、编辑或删除课程。</p>
            </div>
        </div>
        <div class="panel-body">
            <div class="help-box">
                <strong>课程由教师维护</strong><br>
                任课教师会在“课程管理”中为每位学生维护课程表，学生端只读展示。<br><br>
                <strong>需要调整？</strong><br>
                如课程时间、地点有误，请联系任课教师在教师端修改。
            </div>
        </div>
    </div>

    <aside class="panel">
        <div class="panel-head"><h3 class="section-title" style="margin:0;">关联任务</h3></div>
        <div class="panel-body">
            <div class="help-box">
                新建个人任务时可选择已关联课程，任务详情会显示课程名称，便于按课程复盘学习投入。
            </div>
            <a class="btn btn-block" style="margin-top:14px;" href="${ctx}/tasks/new">
                <svg class="ico"><use href="#i-plus"/></svg>基于课程创建任务
            </a>
        </div>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
