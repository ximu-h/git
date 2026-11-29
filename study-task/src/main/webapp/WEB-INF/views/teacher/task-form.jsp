<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="发布任务"/>
<c:set var="nav" value="teacher-tasks"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">PUBLISH TASK</div>
        <h1>发布任务</h1>
        <p class="sub">任务将出现在所选学生的任务看板中，学生不能编辑或删除。</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/teacher/tasks"><svg class="ico"><use href="#i-arrow-left"/></svg>返回列表</a>
    </div>
</div>

<div class="panel" style="margin-bottom:16px;">
    <div class="panel-body">
        <form method="get" action="${ctx}/teacher/tasks/new" style="display:flex;gap:12px;align-items:flex-end;flex-wrap:wrap;">
            <div class="field" style="min-width:280px;margin:0;">
                <label for="studentPicker">选择学生</label>
                <select class="select" id="studentPicker" name="studentId" required>
                    <option value="">请选择学生</option>
                    <c:forEach var="s" items="${students}">
                        <option value="${s.id}" ${selectedStudentId eq s.id ? 'selected' : ''}>
                            <c:out value="${s.realName}"/>（<c:out value="${s.studentNo}"/>）
                        </option>
                    </c:forEach>
                </select>
            </div>
            <button class="btn btn-primary" type="submit"><svg class="ico"><use href="#i-search"/></svg>选择学生</button>
        </form>
    </div>
</div>

<c:choose>
    <c:when test="${empty selectedStudentId}">
        <div class="panel">
            <div class="empty">
                <div class="empty-icon"><svg class="ico"><use href="#i-users"/></svg></div>
                <h3>先选择一名学生</h3>
                <p>发布任务需要指定接收学生，选择后可关联该学生的课程。</p>
            </div>
        </div>
    </c:when>
    <c:otherwise>
        <div class="detail-grid">
            <div class="panel">
                <div class="panel-body">
                    <form method="post" action="${ctx}/teacher/tasks" data-once>
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="studentId" value="${selectedStudentId}">
                        <div class="form-grid">
                            <div class="field full">
                                <label for="title">任务标题<span class="req">*</span></label>
                                <input class="input" id="title" type="text" name="title" required maxlength="120"
                                       placeholder="例如：完成 Filter 与 Listener 实验报告">
                            </div>
                            <div class="field full">
                                <label for="description">任务要求</label>
                                <textarea class="textarea" id="description" name="description" rows="5" maxlength="1000"
                                          placeholder="写清楚任务目标、验收标准或参考资料。"></textarea>
                            </div>
                            <div class="field">
                                <label for="courseId">关联课程</label>
                                <select class="select" id="courseId" name="courseId">
                                    <option value="">不关联课程</option>
                                    <c:forEach var="c" items="${courses}">
                                        <option value="${c.id}"><c:out value="${c.name}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="field">
                                <label for="priority">优先级</label>
                                <select class="select" id="priority" name="priority">
                                    <option value="HIGH">高</option>
                                    <option value="MEDIUM" selected>中</option>
                                    <option value="LOW">低</option>
                                </select>
                            </div>
                            <div class="field">
                                <label for="planDate">计划日期</label>
                                <input class="input" id="planDate" type="date" name="planDate">
                            </div>
                            <div class="field">
                                <label for="dueTime">截止时间</label>
                                <input class="input" id="dueTime" type="datetime-local" name="dueTime">
                            </div>
                            <div class="field">
                                <label for="estimateMin">预计时长（分钟）</label>
                                <input class="input" id="estimateMin" type="number" name="estimateMin"
                                       min="0" max="6000" step="5" value="0">
                            </div>
                        </div>
                        <div class="form-actions">
                            <button class="btn btn-primary" type="submit">
                                <svg class="ico"><use href="#i-check"/></svg>发布任务
                            </button>
                            <a class="btn" href="${ctx}/teacher/tasks">取消</a>
                        </div>
                    </form>
                </div>
            </div>

            <aside>
                <div class="help-box">
                    <strong>教师发布规则</strong><br>
                    任务发布后自动进入学生“待开始”列表；学生可开始、提交审核，但不能编辑或删除。<br><br>
                    <strong>删除</strong><br>
                    教师可随时删除自己发布的任务，删除后学生端不再显示。
                </div>
            </aside>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
