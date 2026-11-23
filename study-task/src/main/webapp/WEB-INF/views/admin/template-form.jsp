<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="editing" value="${not empty template}"/>
<c:set var="pageTitle" value="${editing ? '编辑课程模板' : '新建课程模板'}"/>
<c:set var="nav" value="templates"/>
<c:set var="dayNames" value="${fn:split('周一,周二,周三,周四,周五,周六,周日', ',')}"/>
<%@ include file="/WEB-INF/views/common/admin-header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">TEMPLATE EDITOR</div>
        <h1>${editing ? '编辑课程模板' : '新建课程模板'}</h1>
        <p class="sub">模板用于学生快速生成课程表，不会直接写入任何学生的课表。</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/admin/templates"><svg class="ico"><use href="#i-arrow-left"/></svg>返回列表</a>
    </div>
</div>

<div class="detail-grid">
    <div class="panel">
        <div class="panel-body">
            <form method="post" action="${ctx}/admin/templates/save" data-once>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${editing}"><input type="hidden" name="id" value="${template.id}"></c:if>
                <div class="form-grid">
                    <div class="field full">
                        <label for="name">课程名称<span class="req">*</span></label>
                        <input class="input" id="name" type="text" name="name" required maxlength="40"
                               value="<c:out value='${template.name}'/>" placeholder="例如：JavaWeb 应用开发">
                    </div>
                    <div class="field">
                        <label for="teacher">任课教师</label>
                        <input class="input" id="teacher" type="text" name="teacher" maxlength="20" value="<c:out value='${template.teacher}'/>">
                    </div>
                    <div class="field">
                        <label for="location">上课地点</label>
                        <input class="input" id="location" type="text" name="location" maxlength="40" value="<c:out value='${template.location}'/>">
                    </div>
                    <div class="field">
                        <label for="dayOfWeek">星期<span class="req">*</span></label>
                        <select class="select" id="dayOfWeek" name="dayOfWeek" required>
                            <c:forEach begin="1" end="7" var="d">
                                <option value="${d}" ${template.dayOfWeek eq d ? 'selected' : ''}>${dayNames[d - 1]}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="weeks">周次</label>
                        <input class="input" id="weeks" type="text" name="weeks" maxlength="30" value="<c:out value='${template.weeks}'/>" placeholder="如：1-16周">
                    </div>
                    <div class="field">
                        <label for="startSection">开始节次<span class="req">*</span></label>
                        <select class="select" id="startSection" name="startSection" required>
                            <c:forEach begin="1" end="12" var="s">
                                <option value="${s}" ${template.startSection eq s ? 'selected' : ''}>第 ${s} 节</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="endSection">结束节次<span class="req">*</span></label>
                        <select class="select" id="endSection" name="endSection" required>
                            <c:forEach begin="1" end="12" var="s">
                                <option value="${s}" ${template.endSection eq s ? 'selected' : ''}>第 ${s} 节</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="color">颜色</label>
                        <input class="input" id="color" type="color" name="color" value="${empty template ? '#5b7cfa' : template.colorOrDefault}" style="height:39px;padding:4px;">
                    </div>
                </div>
                <div class="form-actions">
                    <button class="btn btn-primary" type="submit"><svg class="ico"><use href="#i-check"/></svg>${editing ? '保存模板' : '创建模板'}</button>
                    <a class="btn" href="${ctx}/admin/templates">取消</a>
                </div>
            </form>
        </div>
    </div>
    <aside>
        <div class="help-box">
            <strong>模板说明</strong><br>
            学生在“课程表”页面点击“套用”后，模板内容会复制到其个人课表，可继续编辑。模板后续修改不会影响已套用的课表。
        </div>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
