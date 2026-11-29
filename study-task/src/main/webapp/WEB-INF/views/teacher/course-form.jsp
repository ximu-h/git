<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="editing" value="${not empty course}"/>
<c:set var="pageTitle" value="${editing ? '编辑课程' : '添加课程'}"/>
<c:set var="nav" value="teacher-courses"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">COURSE EDITOR</div>
        <h1>${editing ? '编辑课程' : '添加课程'}</h1>
        <p class="sub">
            <c:out value="${selectedStudent.realName}"/>（<c:out value="${selectedStudent.studentNo}"/>）的课程表
        </p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/teacher/courses?studentId=${selectedStudentId}">
            <svg class="ico"><use href="#i-arrow-left"/></svg>返回课表
        </a>
    </div>
</div>

<div class="detail-grid">
    <div class="panel">
        <div class="panel-body">
            <form method="post" action="${ctx}/teacher/courses/save" data-once>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="studentId" value="${selectedStudentId}">
                <c:if test="${editing}"><input type="hidden" name="id" value="${course.id}"></c:if>
                <div class="form-grid">
                    <div class="field full">
                        <label for="name">课程名称<span class="req">*</span></label>
                        <input class="input" id="name" type="text" name="name" required maxlength="80"
                               placeholder="例如：JavaWeb 应用开发" value="<c:out value='${course.name}'/>">
                    </div>
                    <div class="field">
                        <label for="teacher">任课教师</label>
                        <input class="input" id="teacher" type="text" name="teacher" maxlength="40"
                               value="<c:out value='${course.teacher}'/>">
                    </div>
                    <div class="field">
                        <label for="location">上课地点</label>
                        <input class="input" id="location" type="text" name="location" maxlength="80"
                               value="<c:out value='${course.location}'/>">
                    </div>
                    <div class="field">
                        <label for="dayOfWeek">星期</label>
                        <select class="select" id="dayOfWeek" name="dayOfWeek">
                            <c:forEach begin="1" end="7" var="day">
                                <option value="${day}" ${course.dayOfWeek eq day ? 'selected' : ''}>周${day}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="startSection">开始节次</label>
                        <select class="select" id="startSection" name="startSection">
                            <c:forEach begin="1" end="12" var="sec">
                                <option value="${sec}" ${course.startSection eq sec ? 'selected' : ''}>第 ${sec} 节</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="endSection">结束节次</label>
                        <select class="select" id="endSection" name="endSection">
                            <c:forEach begin="1" end="12" var="sec">
                                <option value="${sec}" ${course.endSection eq sec ? 'selected' : ''}>第 ${sec} 节</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="weeks">上课周次</label>
                        <input class="input" id="weeks" type="text" name="weeks" maxlength="40"
                               placeholder="例如：1-16周" value="<c:out value='${course.weeks}'/>">
                    </div>
                    <div class="field">
                        <label for="color">课程颜色</label>
                        <input class="input" id="color" type="color" name="color"
                               value="${empty course ? '#5b7cfa' : course.colorOrDefault}"
                               style="height:39px;padding:4px;">
                    </div>
                </div>
                <div class="form-actions">
                    <button class="btn btn-primary" type="submit">
                        <svg class="ico"><use href="#i-check"/></svg>${editing ? '保存修改' : '添加课程'}
                    </button>
                    <a class="btn" href="${ctx}/teacher/courses?studentId=${selectedStudentId}">取消</a>
                </div>
            </form>
        </div>
    </div>

    <aside>
        <div class="help-box">
            <strong>时间冲突校验</strong><br>
            同一学生同一天节次重叠时保存会被拒绝，请调整后再试。<br><br>
            <strong>学生只读</strong><br>
            保存后学生端课程表立即更新，学生不能自行增删改。
        </div>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
