<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="editing" value="${not empty task}"/>
<c:set var="pageTitle" value="${editing ? '编辑任务' : '新建任务'}"/>
<c:set var="nav" value="tasks"/>
<c:set var="formAction" value="${editing ? '/tasks/edit' : '/tasks'}"/>
<c:choose>
    <c:when test="${editing}"><c:set var="returnTo" value="/tasks/edit?id=${task.id}"/></c:when>
    <c:otherwise><c:set var="returnTo" value="/tasks/new"/></c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">TASK EDITOR</div>
        <h1>${editing ? '编辑任务' : '新建任务'}</h1>
        <p class="sub">把学习目标拆成可执行、可审核的任务，建议填写预计时长便于统计。</p>
    </div>
    <div class="page-actions">
        <c:choose>
            <c:when test="${editing}"><a class="btn" href="${ctx}/tasks/detail?id=${task.id}"><svg class="ico"><use href="#i-arrow-left"/></svg>返回详情</a></c:when>
            <c:otherwise><a class="btn" href="${ctx}/tasks"><svg class="ico"><use href="#i-arrow-left"/></svg>返回看板</a></c:otherwise>
        </c:choose>
    </div>
</div>

<div class="detail-grid">
    <div class="panel">
        <div class="panel-body">
            <form method="post" action="${ctx}${formAction}" data-once>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${editing}"><input type="hidden" name="id" value="${task.id}"></c:if>
                <div class="form-grid">
                    <div class="field full">
                        <label for="title">任务标题<span class="req">*</span></label>
                        <input class="input" id="title" type="text" name="title" required maxlength="80"
                               placeholder="例如：完成 JavaWeb 课程设计登录模块" value="<c:out value='${task.title}'/>">
                    </div>
                    <div class="field full">
                        <label for="description">任务描述</label>
                        <textarea class="textarea" id="description" name="description" rows="5" maxlength="1000"
                                  placeholder="写清楚任务目标、验收标准或参考资料。提交审核时描述不能为空。"><c:out value="${task.description}"/></textarea>
                        <span class="hint">提交教师审核前，描述至少填写一段文字，或设置预计时长。</span>
                    </div>
                    <div class="field">
                        <label for="courseId">关联课程</label>
                        <select class="select" id="courseId" name="courseId">
                            <option value="">不关联课程</option>
                            <c:forEach var="c" items="${courses}">
                                <option value="${c.id}" ${task.courseId eq c.id ? 'selected' : ''}><c:out value="${c.name}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="priority">优先级</label>
                        <select class="select" id="priority" name="priority">
                            <option value="HIGH" ${task.priority eq 'HIGH' ? 'selected' : ''}>高</option>
                            <option value="MEDIUM" ${empty task or task.priority eq 'MEDIUM' ? 'selected' : ''}>中</option>
                            <option value="LOW" ${task.priority eq 'LOW' ? 'selected' : ''}>低</option>
                        </select>
                    </div>
                    <div class="field">
                        <label for="planDate">计划日期</label>
                        <input class="input" id="planDate" type="date" name="planDate" value="${task.planDateInput}">
                    </div>
                    <div class="field">
                        <label for="dueTime">截止时间</label>
                        <input class="input" id="dueTime" type="datetime-local" name="dueTime" value="${task.dueTimeInput}">
                    </div>
                    <div class="field">
                        <label for="estimateMin">预计时长（分钟）</label>
                        <input class="input" id="estimateMin" type="number" name="estimateMin" min="0" max="6000" step="5"
                               placeholder="例如 90" value="${empty task ? 0 : task.estimateMin}">
                    </div>
                    <div class="field">
                        <label>当前状态</label>
                        <input class="input" type="text" disabled value="${editing ? task.statusLabel : '待办'}">
                        <span class="hint">状态由任务流转操作改变，不在此处直接编辑。</span>
                    </div>
                </div>

                <div class="form-section" style="padding:18px 0 0;border-top:1px dashed var(--line);margin-top:20px;">
                    <h3 style="font-size:14px;margin-bottom:10px;">任务标签</h3>
                    <c:choose>
                        <c:when test="${empty tags}">
                            <p class="small muted">还没有标签，可在右侧创建。</p>
                        </c:when>
                        <c:otherwise>
                            <div style="display:flex;gap:12px;flex-wrap:wrap;">
                                <c:forEach var="tag" items="${tags}">
                                    <c:set var="checked" value="false"/>
                                    <c:forEach var="sid" items="${selectedTagIds}">
                                        <c:if test="${sid eq tag.id}"><c:set var="checked" value="true"/></c:if>
                                    </c:forEach>
                                    <label class="check">
                                        <input type="checkbox" name="tagIds" value="${tag.id}" ${checked ? 'checked' : ''}>
                                        <span class="tag"><span class="tag-dot" style="background:${tag.colorOrDefault};"></span><c:out value="${tag.name}"/></span>
                                    </label>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <div class="form-actions">
                    <button class="btn btn-primary" type="submit">
                        <svg class="ico"><use href="#i-check"/></svg>${editing ? '保存修改' : '创建任务'}
                    </button>
                    <c:choose>
                        <c:when test="${editing}"><a class="btn" href="${ctx}/tasks/detail?id=${task.id}">取消</a></c:when>
                        <c:otherwise><a class="btn" href="${ctx}/tasks">取消</a></c:otherwise>
                    </c:choose>
                </div>
            </form>
        </div>
    </div>

    <aside>
        <div class="panel">
            <div class="panel-head"><h3 class="section-title" style="margin:0;">新建标签</h3></div>
            <div class="panel-body">
                <form method="post" action="${ctx}/tasks/tags/create">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="returnTo" value="${returnTo}">
                    <div class="field">
                        <label for="tagName">标签名称</label>
                        <input class="input" id="tagName" type="text" name="name" required maxlength="20" placeholder="如：课程设计">
                    </div>
                    <div class="field" style="margin-top:10px;">
                        <label for="tagColor">颜色</label>
                        <input class="input" id="tagColor" type="color" name="color" value="#4f46e5" style="height:39px;padding:4px;">
                    </div>
                    <button class="btn btn-block" type="submit" style="margin-top:12px;"><svg class="ico"><use href="#i-plus"/></svg>创建标签</button>
                </form>
                <c:if test="${not empty tags}">
                    <div style="margin-top:14px;border-top:1px dashed var(--line);padding-top:12px;">
                        <c:forEach var="tag" items="${tags}">
                            <div style="display:flex;align-items:center;gap:8px;padding:4px 0;">
                                <span class="tag" style="flex:1;"><span class="tag-dot" style="background:${tag.colorOrDefault};"></span><c:out value="${tag.name}"/></span>
                                <form method="post" action="${ctx}/tasks/tags/delete" data-confirm="确定删除该标签吗？">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="tagId" value="${tag.id}">
                                    <input type="hidden" name="returnTo" value="${returnTo}">
                                    <button class="icon-btn" type="submit" title="删除标签" aria-label="删除标签"><svg class="ico"><use href="#i-x"/></svg></button>
                                </form>
                            </div>
                        </c:forEach>
                    </div>
                </c:if>
            </div>
        </div>

        <div class="help-box" style="margin-top:16px;">
            <strong>状态流转提示</strong><br>
            待办 →（开始）→ 进行中 →（提交审核）→ 待审核 →（教师通过）→ 已通过。<br>
            教师驳回后可重新开始或修改后再次提交；待审核阶段可撤回。
        </div>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
