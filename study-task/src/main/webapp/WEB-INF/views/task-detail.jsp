<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="任务详情"/>
<c:set var="nav" value="tasks"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">TASK DETAIL</div>
        <h1>任务详情</h1>
        <p class="sub">查看任务信息、执行进度与教师审核记录。</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/tasks/list"><svg class="ico"><use href="#i-arrow-left"/></svg>返回列表</a>
    </div>
</div>

<div class="detail-grid">
    <div>
        <div class="panel">
            <div class="task-hero">
                <div class="task-hero-meta" style="margin-top:0;">
                    <span class="pill ${task.statusClass}">${task.statusLabel}</span>
                    <span class="pill ${task.originClass}">${task.originLabel}</span>
                    <span class="pill ${task.priorityClass}">${task.priorityLabel}优先级</span>
                    <c:if test="${task.overdue}"><span class="pill pill-high">已超时</span></c:if>
                </div>
                <h1 style="margin-top:12px;"><c:out value="${task.title}"/></h1>
                <div class="task-hero-desc"><c:choose>
                    <c:when test="${empty task.description}"><span class="muted">暂无任务描述。</span></c:when>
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
            <div class="panel-foot">
                <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;flex-wrap:wrap;">
                    <span class="small muted">实际投入 ${task.actualText} / 预计 ${task.estimateText}</span>
                    <span class="small muted">
                        <c:choose>
                            <c:when test="${task.estimateMin > 0}">
                                <fmt:formatNumber value="${task.actualMin * 100 / task.estimateMin}" maxFractionDigits="0"/>%
                            </c:when>
                            <c:otherwise>—</c:otherwise>
                        </c:choose>
                    </span>
                </div>
                <div class="progress-track" style="margin-top:8px;">
                    <div class="progress-bar" style="width:${task.estimateMin > 0 ? task.actualMin * 100 / task.estimateMin : 0}%;"></div>
                </div>
            </div>
        </div>

        <div class="panel" style="margin-top:16px;">
            <div class="panel-head">
                <h3 class="section-title" style="margin:0;"><svg class="ico"><use href="#i-history"/></svg>审核记录</h3>
                <span class="hint">共 ${fn:length(reviews)} 次</span>
            </div>
            <div class="panel-body">
                <c:choose>
                    <c:when test="${empty reviews}">
                        <div class="empty" style="padding:24px 10px;">
                            <div class="empty-icon"><svg class="ico"><use href="#i-inbox"/></svg></div>
                            <h3>还没有审核记录</h3>
                            <p>任务提交审核后，教师的处理结果会显示在这里。</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="timeline">
                            <c:forEach var="r" items="${reviews}">
                                <div class="timeline-item ${r.action eq 'APPROVE' ? 'ok' : 'bad'}">
                                    <div class="timeline-head">
                                        <span class="timeline-title">
                                            <c:out value="${r.reviewerName}"/> · ${r.actionLabel}
                                        </span>
                                        <span class="timeline-time">${r.createTimeText}</span>
                                    </div>
                                    <div class="small muted" style="margin-top:3px;">
                                        ${r.fromStatusLabel} → ${r.toStatusLabel}
                                    </div>
                                    <c:if test="${not empty r.comment}">
                                        <div class="timeline-comment"><c:out value="${r.comment}"/></div>
                                    </c:if>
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
            <div class="panel-head"><h3 class="section-title" style="margin:0;">任务信息</h3></div>
            <div class="panel-body">
                <div class="meta-list">
                    <div class="meta-row">
                        <svg class="ico"><use href="#i-book"/></svg>
                        <span style="flex:1;color:var(--muted);">关联课程</span>
                        <span><c:out value="${empty task.courseName ? '未关联' : task.courseName}"/></span>
                    </div>
                    <div class="meta-row">
                        <svg class="ico"><use href="#i-calendar"/></svg>
                        <span style="flex:1;color:var(--muted);">计划日期</span>
                        <span>${empty task.planDateText ? '—' : task.planDateText}</span>
                    </div>
                    <div class="meta-row">
                        <svg class="ico"><use href="#i-clock"/></svg>
                        <span style="flex:1;color:var(--muted);">截止时间</span>
                        <span class="${task.overdue ? 'overdue' : ''}">${empty task.dueTimeText ? '—' : task.dueTimeText}</span>
                    </div>
                    <div class="meta-row">
                        <svg class="ico"><use href="#i-target"/></svg>
                        <span style="flex:1;color:var(--muted);">预计 / 实际</span>
                        <span>${task.estimateText} / ${task.actualText}</span>
                    </div>
                    <div class="meta-row">
                        <svg class="ico"><use href="#i-plus"/></svg>
                        <span style="flex:1;color:var(--muted);">创建时间</span>
                        <span>${task.createTimeText}</span>
                    </div>
                    <c:if test="${not empty task.submitTime}">
                        <div class="meta-row">
                            <svg class="ico"><use href="#i-clipboard"/></svg>
                            <span style="flex:1;color:var(--muted);">提交时间</span>
                            <span>${task.submitTimeText}</span>
                        </div>
                    </c:if>
                    <c:if test="${not empty task.finishTime}">
                        <div class="meta-row">
                            <svg class="ico"><use href="#i-check-circle"/></svg>
                            <span style="flex:1;color:var(--muted);">通过时间</span>
                            <span>${task.finishTimeText}</span>
                        </div>
                    </c:if>
                    <c:if test="${not empty task.publisherName}">
                        <div class="meta-row">
                            <svg class="ico"><use href="#i-user"/></svg>
                            <span style="flex:1;color:var(--muted);">发布人</span>
                            <span><c:out value="${task.publisherName}"/>（${task.originLabel}）</span>
                        </div>
                    </c:if>
                    <c:if test="${not empty task.reviewerName}">
                        <div class="meta-row">
                            <svg class="ico"><use href="#i-teacher"/></svg>
                            <span style="flex:1;color:var(--muted);">审核教师</span>
                            <span><c:out value="${task.reviewerName}"/></span>
                        </div>
                    </c:if>
                </div>
            </div>
        </div>

        <div class="panel" style="margin-top:16px;">
            <div class="panel-head"><h3 class="section-title" style="margin:0;">可执行操作</h3></div>
            <div class="panel-body">
                <c:choose>
                    <c:when test="${task.status eq 'TODO'}">
                        <form method="post" action="${ctx}/tasks/start">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${task.id}">
                            <button class="btn btn-primary btn-block" type="submit"><svg class="ico"><use href="#i-play"/></svg>开始任务</button>
                        </form>
                    </c:when>
                    <c:when test="${task.status eq 'DOING'}">
                        <form method="post" action="${ctx}/tasks/submit" data-once>
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${task.id}">
                            <button class="btn btn-primary btn-block" type="submit"><svg class="ico"><use href="#i-check"/></svg>提交教师审核</button>
                        </form>
                        <p class="small muted" style="margin-top:8px;">提交后任务进入待审核状态，教师处理前可撤回。</p>
                    </c:when>
                    <c:when test="${task.status eq 'PENDING'}">
                        <form method="post" action="${ctx}/tasks/withdraw">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${task.id}">
                            <button class="btn btn-block" type="submit"><svg class="ico"><use href="#i-arrow-left"/></svg>撤回审核</button>
                        </form>
                        <p class="small muted" style="margin-top:8px;">已提交，等待教师审核中。</p>
                    </c:when>
                    <c:when test="${task.status eq 'REJECTED'}">
                        <div class="alert alert-danger" style="margin-bottom:12px;">
                            <svg class="ico"><use href="#i-alert"/></svg>
                            <span>任务被驳回：<c:out value="${task.lastReviewComment}"/></span>
                        </div>
                        <form method="post" action="${ctx}/tasks/reopen">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${task.id}">
                            <button class="btn btn-primary btn-block" type="submit"><svg class="ico"><use href="#i-refresh"/></svg>重新开始</button>
                        </form>
                        <form method="post" action="${ctx}/tasks/submit" style="margin-top:8px;" data-once>
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${task.id}">
                            <button class="btn btn-block" type="submit">修改后重新提交</button>
                        </form>
                    </c:when>
                    <c:when test="${task.status eq 'APPROVED'}">
                        <div class="alert alert-info"><svg class="ico"><use href="#i-check-circle"/></svg><span>任务已通过教师审核，流程结束。</span></div>
                    </c:when>
                    <c:when test="${task.status eq 'CANCELED'}">
                        <div class="alert alert-warn"><svg class="ico"><use href="#i-x"/></svg><span>任务已取消，不再参与进度统计。</span></div>
                    </c:when>
                </c:choose>

                <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:12px;">
                    <c:if test="${task.editable and not task.teacherPublished}">
                        <a class="btn btn-sm" href="${ctx}/tasks/edit?id=${task.id}"><svg class="ico"><use href="#i-edit"/></svg>编辑</a>
                    </c:if>
                    <c:if test="${task.teacherPublished}">
                        <span class="small muted" style="align-self:center;">教师发布的任务仅可执行与提交，不能编辑或删除。</span>
                    </c:if>
                    <c:if test="${task.status eq 'TODO' or task.status eq 'DOING' or task.status eq 'REJECTED'}">
                        <form method="post" action="${ctx}/tasks/cancel" data-confirm="确定取消该任务吗？">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${task.id}">
                            <button class="btn btn-sm btn-ghost" type="submit">取消任务</button>
                        </form>
                    </c:if>
                    <c:if test="${(task.status eq 'TODO' or task.status eq 'REJECTED' or task.status eq 'CANCELED') and not task.teacherPublished}">
                        <form method="post" action="${ctx}/tasks/delete" data-confirm="删除后不可恢复，确定删除该任务吗？">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${task.id}">
                            <button class="btn btn-sm btn-danger" type="submit"><svg class="ico"><use href="#i-trash"/></svg>删除</button>
                        </form>
                    </c:if>
                </div>
            </div>
        </div>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
