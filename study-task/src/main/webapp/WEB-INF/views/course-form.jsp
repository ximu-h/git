<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="editing" value="${not empty course}"/>
<c:set var="pageTitle" value="${editing ? '编辑课程' : '添加课程'}"/>
<c:set var="nav" value="courses"/>
<c:set var="dayNames" value="${fn:split('周一,周二,周三,周四,周五,周六,周日', ',')}"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">COURSE EDITOR</div>
        <h1>${editing ? '编辑课程' : '添加课程'}</h1>
        <p class="sub">维护课程名称、上课时间与地点，系统会自动检查时间冲突。</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/courses"><svg class="ico"><use href="#i-arrow-left"/></svg>返回课程表</a>
    </div>
</div>

<div class="detail-grid">
    <div class="panel">
        <div class="panel-body">
            <form method="post" action="${ctx}/courses/save" data-once>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${editing}"><input type="hidden" name="id" value="${course.id}"></c:if>
                <div class="form-grid">
                    <div class="field full">
                        <label for="name">课程名称<span class="req">*</span></label>
                        <input class="input" id="name" type="text" name="name" required maxlength="40"
                               placeholder="例如：JavaWeb 应用开发" value="<c:out value='${course.name}'/>">
                    </div>
                    <div class="field">
                        <label for="teacher">任课教师</label>
                        <input class="input" id="teacher" type="text" name="teacher" maxlength="20"
                               placeholder="教师姓名" value="<c:out value='${course.teacher}'/>">
                    </div>
                    <div class="field">
                        <label for="location">上课地点</label>
                        <input class="input" id="location" type="text" name="location" maxlength="40"
                               placeholder="如：实验楼 A305" value="<c:out value='${course.location}'/>">
                    </div>
                    <div class="field">
                        <label for="dayOfWeek">星期<span class="req">*</span></label>
                        <select class="select" id="dayOfWeek" name="dayOfWeek" required>
                            <c:forEach begin="1" end="7" var="d">
                                <option value="${d}" ${course.dayOfWeek eq d ? 'selected' : ''}>${dayNames[d - 1]}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="weeks">周次</label>
                        <input class="input" id="weeks" type="text" name="weeks" maxlength="30"
                               placeholder="如：1-16周" value="<c:out value='${course.weeks}'/>">
                    </div>
                    <div class="field">
                        <label for="startSection">开始节次<span class="req">*</span></label>
                        <select class="select" id="startSection" name="startSection" required>
                            <c:forEach begin="1" end="12" var="s">
                                <option value="${s}" ${course.startSection eq s ? 'selected' : ''}>第 ${s} 节</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="endSection">结束节次<span class="req">*</span></label>
                        <select class="select" id="endSection" name="endSection" required>
                            <c:forEach begin="1" end="12" var="s">
                                <option value="${s}" ${course.endSection eq s ? 'selected' : ''}>第 ${s} 节</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="color">课程颜色</label>
                        <input class="input" id="color" type="color" name="color"
                               value="${empty course ? '#4f46e5' : course.colorOrDefault}" style="height:39px;padding:4px;">
                        <span class="hint">用于课程表左侧色条，便于区分课程。</span>
                    </div>
                </div>
                <div class="form-actions">
                    <button class="btn btn-primary" type="submit"><svg class="ico"><use href="#i-check"/></svg>${editing ? '保存修改' : '添加到课表'}</button>
                    <a class="btn" href="${ctx}/courses">取消</a>
                </div>
            </form>
        </div>
    </div>

    <aside>
        <div class="panel">
            <div class="panel-head"><h3 class="section-title" style="margin:0;">公共模板</h3></div>
            <div class="panel-body tight">
                <c:choose>
                    <c:when test="${empty templates}"><p class="small muted" style="padding:10px;">暂无可用模板</p></c:when>
                    <c:otherwise>
                        <c:forEach var="tpl" items="${templates}">
                            <div class="template-card" style="margin:8px;">
                                <div style="min-width:0;">
                                    <div class="name"><c:out value="${tpl.name}"/></div>
                                    <div class="meta">${tpl.dayText} ${tpl.sectionText}</div>
                                </div>
                                <form method="post" action="${ctx}/courses/apply-template">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="templateId" value="${tpl.id}">
                                    <button class="btn btn-sm" type="submit">套用</button>
                                </form>
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
        <div class="help-box" style="margin-top:16px;">
            <strong>时间冲突</strong><br>
            同一星期内，节次区间重叠的课程无法同时保存。若确需调整，请先修改或删除原课程。
        </div>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
