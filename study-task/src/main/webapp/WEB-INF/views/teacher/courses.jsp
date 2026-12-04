<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="课程管理"/>
<c:set var="nav" value="teacher-courses"/>
<c:set var="dayNames" value="${fn:split('周一,周二,周三,周四,周五,周六,周日', ',')}"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">COURSE ADMIN</div>
        <h1>课程管理</h1>
        <p class="sub">选择学生后维护其课程表；学生端课程表为只读。</p>
    </div>
    <div class="page-actions">
        <c:if test="${not empty selectedStudentId}">
            <a class="btn btn-primary" href="${ctx}/teacher/courses/new?studentId=${selectedStudentId}">
                <svg class="ico"><use href="#i-plus"/></svg>添加课程
            </a>
        </c:if>
    </div>
</div>

<div class="panel" style="margin-bottom:16px;">
    <div class="panel-body">
        <form method="get" action="${ctx}/teacher/courses" style="display:flex;gap:12px;align-items:flex-end;flex-wrap:wrap;">
            <div class="field" style="min-width:280px;margin:0;">
                <label for="studentPicker">选择学生</label>
                <select class="select" id="studentPicker" name="studentId" onchange="this.form.submit()">
                    <c:forEach var="s" items="${students}">
                        <option value="${s.id}" ${selectedStudentId eq s.id ? 'selected' : ''}>
                            <c:out value="${s.realName}"/>（<c:out value="${s.studentNo}"/>）
                        </option>
                    </c:forEach>
                </select>
            </div>
            <button class="btn btn-primary" type="submit"><svg class="ico"><use href="#i-search"/></svg>查看课表</button>
        </form>
    </div>
</div>

<c:if test="${not empty templates and not empty selectedStudentId}">
    <div class="panel" style="margin-bottom:16px;">
        <div class="panel-body">
            <form method="post" action="${ctx}/teacher/courses/apply-template"
                  style="display:flex;gap:12px;align-items:flex-end;flex-wrap:wrap;">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="studentId" value="${selectedStudentId}">
                <div class="field" style="min-width:320px;margin:0;">
                    <label for="templatePicker">从管理员课程模板添加</label>
                    <select class="select" id="templatePicker" name="templateId" required>
                        <c:forEach var="t" items="${templates}">
                            <option value="${t.id}">
                                <c:out value="${t.name}"/> · ${t.dayText} ${t.sectionText}
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <button class="btn" type="submit">
                    <svg class="ico"><use href="#i-layers"/></svg>套用模板
                </button>
            </form>
            <p class="panel-sub" style="margin:10px 0 0;">模板由管理员在“课程模板”中维护；套用后会检查时段冲突。</p>
        </div>
    </div>
</c:if>

<c:choose>
    <c:when test="${empty students}">
        <div class="empty"><h3>暂无启用学生</h3><p>请先在用户管理中创建学生账号。</p></div>
    </c:when>
    <c:when test="${empty selectedStudent}">
        <div class="empty"><h3>请选择学生</h3><p>选择后可查看并维护该学生的课程表。</p></div>
    </c:when>
    <c:otherwise>
        <div class="panel">
            <div class="panel-head">
                <div>
                    <h3 class="section-title" style="margin:0;">
                        <svg class="ico"><use href="#i-calendar"/></svg>
                        <c:out value="${selectedStudent.realName}"/>的课程表
                    </h3>
                    <p class="panel-sub">学号 <c:out value="${selectedStudent.studentNo}"/> · 共 ${fn:length(courses)} 门课程</p>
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
                                                    <a class="btn btn-sm btn-ghost"
                                                       href="${ctx}/teacher/courses/edit?id=${c.id}">编辑</a>
                                                    <form method="post" action="${ctx}/teacher/courses/delete"
                                                          data-confirm="确定删除课程「${fn:escapeXml(c.name)}」吗？关联任务的课程会被清空。">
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
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
