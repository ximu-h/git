<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="task" required="true" type="com.study.entity.StudyTask" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<a class="task-card prio-${task.priority}" href="${pageContext.request.contextPath}/tasks/detail?id=${task.id}">
    <div class="task-card-title"><c:out value="${task.title}"/></div>
    <div class="task-card-meta">
        <span class="pill ${task.statusClass}">${task.statusLabel}</span>
        <span class="pill ${task.priorityClass}">${task.priorityLabel}优先</span>
        <c:if test="${task.teacherPublished}"><span class="pill pill-pending">教师发布</span></c:if>
        <c:if test="${not empty task.planDateText}">
            <span><svg class="ico"><use href="#i-calendar"/></svg>${task.planDateText}</span>
        </c:if>
    </div>
    <div class="task-card-foot">
        <span class="muted small"><c:out value="${empty task.courseName ? '未关联课程' : task.courseName}"/></span>
        <c:if test="${task.overdue}"><span class="overdue small">已超时</span></c:if>
    </div>
</a>
