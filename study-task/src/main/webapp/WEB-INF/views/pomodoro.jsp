<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="番茄专注"/>
<c:set var="nav" value="pomodoro"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">FOCUS TIMER</div>
        <h1>番茄专注</h1>
        <p class="sub">用一段不被打扰的时间推进任务，专注时长会自动记入任务实际投入。</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/tasks"><svg class="ico"><use href="#i-list"/></svg>查看任务</a>
    </div>
</div>

<div class="stats-grid cols-3" style="margin-bottom:18px;">
    <div class="stat-card">
        <span class="stat-icon sky"><svg class="ico"><use href="#i-clock"/></svg></span>
        <div><div class="stat-value">${todayMinutes}<small>分钟</small></div><div class="stat-label">今日专注</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon violet"><svg class="ico"><use href="#i-flame"/></svg></span>
        <div><div class="stat-value">${totalMinutes}<small>分钟</small></div><div class="stat-label">累计专注</div></div>
    </div>
    <div class="stat-card">
        <span class="stat-icon green"><svg class="ico"><use href="#i-check-circle"/></svg></span>
        <div><div class="stat-value">${completedCount}<small>次</small></div><div class="stat-label">完成番茄数</div></div>
    </div>
</div>

<div class="focus-layout">
    <div class="focus-stage">
        <h2>${empty current ? '准备开始专注' : '专注进行中'}</h2>
        <div class="timer-ring" id="focusTimer"
             data-end="${empty current ? '' : current.endTimeIso}"
             data-minutes="${empty current ? 25 : current.durationMin}"
             style="--progress:0%;">
            <div class="timer-inner">
                <div class="timer-digits" id="timerDigits">${empty current ? '25:00' : '--:--'}</div>
                <div class="timer-label" id="timerLabel">${empty current ? '选择一个时长开始' : '保持专注，不要切换页面'}</div>
            </div>
        </div>
        <div class="focus-task-name">
            <c:choose>
                <c:when test="${empty current}">尚未开始</c:when>
                <c:when test="${empty current.taskTitle}">自由专注（未关联任务）</c:when>
                <c:otherwise><c:out value="${current.taskTitle}"/></c:otherwise>
            </c:choose>
        </div>
        <c:if test="${not empty current}">
            <div class="focus-actions">
                <form method="post" action="${ctx}/pomodoro/finish" data-once>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="id" value="${current.id}">
                    <button class="btn btn-primary" type="submit"><svg class="ico"><use href="#i-check"/></svg>完成专注</button>
                </form>
                <form method="post" action="${ctx}/pomodoro/cancel" data-confirm="确定取消本次专注吗？已进行的时间不会计入统计。">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="id" value="${current.id}">
                    <button class="btn" type="submit"><svg class="ico"><use href="#i-x"/></svg>取消</button>
                </form>
            </div>
            <p class="focus-note">开始于 ${current.startTimeText} · 计划 ${current.durationText}</p>
        </c:if>
        <c:if test="${empty current}">
            <p class="focus-note">计时结束后可点击完成，提前结束按实际分钟计入。</p>
        </c:if>
    </div>

    <div>
        <div class="panel">
            <div class="panel-head"><h3 class="section-title" style="margin:0;">开始一次专注</h3></div>
            <div class="panel-body">
                <c:choose>
                    <c:when test="${not empty current}">
                        <div class="alert alert-info">
                            <svg class="ico"><use href="#i-clock"/></svg>
                            <span>已有进行中的专注，请先完成或取消后再开始新的番茄。</span>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${ctx}/pomodoro/start" data-once>
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <div class="field">
                                <label for="taskId">关联任务</label>
                                <select class="select" id="taskId" name="taskId">
                                    <option value="">自由专注（不关联任务）</option>
                                    <c:forEach var="t" items="${tasks}">
                                        <option value="${t.id}"><c:out value="${t.title}"/> · ${t.statusLabel}</option>
                                    </c:forEach>
                                </select>
                                <c:if test="${empty tasks}">
                                    <span class="hint">暂无可关联的待办/进行中任务，可先到任务看板创建。</span>
                                </c:if>
                            </div>
                            <div class="field" style="margin-top:14px;">
                                <label>专注时长</label>
                                <div class="duration-opts">
                                    <label class="duration-opt"><input type="radio" name="durationMin" value="15"><span>15 分钟</span></label>
                                    <label class="duration-opt"><input type="radio" name="durationMin" value="25" checked><span>25 分钟</span></label>
                                    <label class="duration-opt"><input type="radio" name="durationMin" value="45"><span>45 分钟</span></label>
                                    <label class="duration-opt"><input type="radio" name="durationMin" value="60"><span>60 分钟</span></label>
                                </div>
                            </div>
                            <button class="btn btn-primary btn-block" type="submit" style="margin-top:16px;">
                                <svg class="ico"><use href="#i-play"/></svg>开始专注
                            </button>
                        </form>
                    </c:otherwise>
                </c:choose>
                <div class="help-box" style="margin-top:14px;">
                    <strong>专注规则</strong><br>
                    同一时间只能进行一个番茄；完成或提前结束后，实际分钟数会累加到任务的实际投入。
                </div>
            </div>
        </div>
    </div>
</div>

<div class="panel" style="margin-top:18px;">
    <div class="panel-head">
        <div>
            <h3 class="section-title" style="margin:0;"><svg class="ico"><use href="#i-history"/></svg>最近专注记录</h3>
            <p class="panel-sub">最近 12 条番茄记录。</p>
        </div>
    </div>
    <c:choose>
        <c:when test="${empty recent}">
            <div class="empty"><div class="empty-icon"><svg class="ico"><use href="#i-inbox"/></svg></div><h3>还没有专注记录</h3><p>开始第一个番茄钟，培养专注习惯。</p></div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead><tr><th>关联任务</th><th>状态</th><th>开始时间</th><th>结束时间</th><th>专注时长</th></tr></thead>
                    <tbody>
                    <c:forEach var="s" items="${recent}">
                        <tr>
                            <td class="cell-title"><c:out value="${empty s.taskTitle ? '自由专注' : s.taskTitle}"/></td>
                            <td><span class="pill ${s.statusClass}">${s.statusLabel}</span></td>
                            <td class="num small">${s.startTimeText}</td>
                            <td class="num small">${empty s.endTimeText ? '—' : s.endTimeText}</td>
                            <td class="num">${s.durationText}</td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
