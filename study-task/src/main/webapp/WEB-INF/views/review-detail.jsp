<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="审核任务"/>
<c:set var="nav" value="review"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">REVIEW DETAIL</div>
        <h1>审核任务</h1>
        <p class="sub">核对任务描述与执行情况，给出审核结论。</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/review"><svg class="ico"><use href="#i-arrow-left"/></svg>返回工作台</a>
    </div>
</div>

<div class="detail-grid">
    <div>
        <div class="panel">
            <div class="task-hero">
                <div class="task-hero-meta" style="margin-top:0;">
                    <span class="pill ${task.statusClass}">${task.statusLabel}</span>
                    <span class="pill ${task.priorityClass}">${task.priorityLabel}优先级</span>
                    <c:if test="${task.overdue}"><span class="pill pill-high">已超时</span></c:if>
                </div>
                <h1 style="margin-top:12px;"><c:out value="${task.title}"/></h1>
                <div style="display:flex;align-items:center;gap:10px;margin-top:14px;">
                    <span class="avatar">${fn:substring(task.studentName, 0, 1)}</span>
                    <span>
                        <span style="font-weight:700;display:block;"><c:out value="${task.studentName}"/></span>
                        <span class="cell-sub"><c:out value="${task.studentNo}"/></span>
                    </span>
                </div>
                <div class="task-hero-desc"><c:choose>
                    <c:when test="${empty task.description}"><span class="muted">学生未填写任务描述。</span></c:when>
                    <c:otherwise><c:out value="${task.description}"/></c:otherwise>
                </c:choose></div>
                <c:if test="${not empty tags}">
                    <div style="display:flex;gap:6px;flex-wrap:wrap;margin-top:16px;">
                        <c:forEach var="tag" items="${tags}">
                            <span class="tag"><span class="tag-dot" style="background:${tag.colorOrDefault};"></span><c:out value="${tag.name}"/></span>
                        </c:forEach>
                    </div>
                </c:if>
            </div>
            <div class="panel-body" style="border-top:1px solid var(--line);">
                <div class="meta-list">
                    <div class="meta-row">
                        <svg class="ico"><use href="#i-book"/></svg>
                        <span style="flex:1;color:var(--muted);">关联课程</span>
                        <span><c:out value="${empty task.courseName ? '未关联' : task.courseName}"/></span>
                    </div>
                    <div class="meta-row">
                        <svg class="ico"><use href="#i-calendar"/></svg>
                        <span style="flex:1;color:var(--muted);">计划 / 截止</span>
                        <span>${empty task.planDateText ? '—' : task.planDateText} / ${empty task.dueTimeText ? '—' : task.dueTimeText}</span>
                    </div>
                    <div class="meta-row">
                        <svg class="ico"><use href="#i-target"/></svg>
                        <span style="flex:1;color:var(--muted);">预计 / 实际投入</span>
                        <span>${task.estimateText} / ${task.actualText}</span>
                    </div>
                    <div class="meta-row">
                        <svg class="ico"><use href="#i-clipboard"/></svg>
                        <span style="flex:1;color:var(--muted);">提交审核时间</span>
                        <span>${empty task.submitTimeText ? '—' : task.submitTimeText}</span>
                    </div>
                    <c:if test="${not empty task.reviewerName}">
                        <div class="meta-row">
                            <svg class="ico"><use href="#i-teacher"/></svg>
                            <span style="flex:1;color:var(--muted);">上次审核</span>
                            <span><c:out value="${task.reviewerName}"/> · ${task.lastReviewTimeText}</span>
                        </div>
                    </c:if>
                </div>
            </div>
        </div>

        <div class="panel" style="margin-top:16px;">
            <div class="panel-head">
                <h3 class="section-title" style="margin:0;"><svg class="ico"><use href="#i-history"/></svg>审核历史</h3>
                <span class="hint">共 ${fn:length(reviews)} 次</span>
            </div>
            <div class="panel-body">
                <c:choose>
                    <c:when test="${empty reviews}"><p class="small muted">这是该任务第一次进入审核。</p></c:when>
                    <c:otherwise>
                        <div class="timeline">
                            <c:forEach var="r" items="${reviews}">
                                <div class="timeline-item ${r.action eq 'APPROVE' ? 'ok' : 'bad'}">
                                    <div class="timeline-head">
                                        <span class="timeline-title"><c:out value="${r.reviewerName}"/> · ${r.actionLabel}</span>
                                        <span class="timeline-time">${r.createTimeText}</span>
                                    </div>
                                    <div class="small muted" style="margin-top:3px;">${r.fromStatusLabel} → ${r.toStatusLabel}</div>
                                    <c:if test="${not empty r.comment}"><div class="timeline-comment"><c:out value="${r.comment}"/></div></c:if>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <aside>
        <div class="panel">
            <div class="panel-head"><h3 class="section-title" style="margin:0;">审核结论</h3></div>
            <div class="panel-body">
                <c:choose>
                    <c:when test="${canReview}">
                        <form method="post" action="${ctx}/review/approve" data-once>
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${task.id}">
                            <div class="field">
                                <label for="comment">审核意见</label>
                                <textarea class="textarea" id="comment" name="comment" rows="4" maxlength="300"
                                          placeholder="通过时可填写评语；驳回时必须说明原因（至少 2 个字）。"></textarea>
                            </div>
                            <div class="review-actions">
                                <button class="btn btn-primary" type="submit"><svg class="ico"><use href="#i-check"/></svg>审核通过</button>
                                <button class="btn btn-danger" type="submit" formaction="${ctx}/review/reject"
                                        onclick="return confirm('确定驳回该任务吗？学生需要修改后重新提交。');">
                                    <svg class="ico"><use href="#i-x"/></svg>驳回
                                </button>
                            </div>
                        </form>
                        <div class="help-box" style="margin-top:14px;">
                            <strong>审核要点</strong><br>
                            任务描述是否清晰、实际投入是否合理、是否达到学生自述的完成标准。通过后任务进入终态，不可再修改。
                        </div>
                    </c:when>
                    <c:when test="${task.status eq 'PENDING'}">
                        <div class="alert alert-warn"><svg class="ico"><use href="#i-alert"/></svg><span>任务正在审核中。</span></div>
                    </c:when>
                    <c:otherwise>
                        <div class="alert ${task.status eq 'APPROVED' ? 'alert-info' : 'alert-danger'}">
                            <svg class="ico"><use href="#i-check-circle"/></svg>
                            <span>该任务已${task.statusLabel}，无需再次审核。</span>
                        </div>
                        <c:if test="${not empty task.lastReviewComment}">
                            <div class="timeline-comment" style="margin-top:12px;"><c:out value="${task.lastReviewComment}"/></div>
                        </c:if>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="panel" style="margin-top:16px;">
            <div class="panel-head"><h3 class="section-title" style="margin:0;">学生信息</h3></div>
            <div class="panel-body">
                <div class="meta-list">
                    <div class="meta-row"><span style="flex:1;color:var(--muted);">姓名</span><span><c:out value="${task.studentName}"/></span></div>
                    <div class="meta-row"><span style="flex:1;color:var(--muted);">学号</span><span><c:out value="${task.studentNo}"/></span></div>
                </div>
            </div>
        </div>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
