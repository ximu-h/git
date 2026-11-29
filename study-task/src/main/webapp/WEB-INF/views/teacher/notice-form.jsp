<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="editing" value="${not empty notice}"/>
<c:set var="pageTitle" value="${editing ? '编辑公告' : '发布公告'}"/>
<c:set var="nav" value="teacher-notices"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <div class="eyebrow">ANNOUNCEMENT EDITOR</div>
        <h1>${editing ? '编辑公告' : '发布公告'}</h1>
        <p class="sub">公告发布后学生与教师可在“公告”页面查看，置顶公告优先展示。</p>
    </div>
    <div class="page-actions">
        <a class="btn" href="${ctx}/teacher/notices">
            <svg class="ico"><use href="#i-arrow-left"/></svg>返回列表
        </a>
    </div>
</div>

<div class="detail-grid">
    <div class="panel">
        <div class="panel-body">
            <form method="post" action="${ctx}/teacher/notices/save" data-once>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${editing}"><input type="hidden" name="id" value="${notice.id}"></c:if>
                <div class="form-grid">
                    <div class="field full">
                        <label for="title">公告标题<span class="req">*</span></label>
                        <input class="input" id="title" type="text" name="title" required maxlength="120"
                               placeholder="一句话说明公告主题" value="<c:out value='${notice.title}'/>">
                    </div>
                    <div class="field">
                        <label for="type">公告类型</label>
                        <select class="select" id="type" name="type">
                            <option value="SYSTEM" ${notice.type eq 'SYSTEM' ? 'selected' : ''}>系统通知</option>
                            <option value="COURSE" ${notice.type eq 'COURSE' ? 'selected' : ''}>课程通知</option>
                            <option value="REVIEW" ${notice.type eq 'REVIEW' ? 'selected' : ''}>审核提醒</option>
                        </select>
                    </div>
                    <div class="field">
                        <label>发布选项</label>
                        <div style="display:flex;gap:18px;padding-top:9px;">
                            <label class="check" style="margin:0;">
                                <input type="checkbox" name="pinned" value="1" ${notice.pinned ? 'checked' : ''}> 置顶显示
                            </label>
                            <label class="check" style="margin:0;">
                                <input type="checkbox" name="published" value="1"
                                       ${empty notice or notice.published ? 'checked' : ''}> 立即发布
                            </label>
                        </div>
                    </div>
                    <div class="field full">
                        <label for="content">公告内容<span class="req">*</span></label>
                        <textarea class="textarea" id="content" name="content" rows="10" required maxlength="5000"
                                  placeholder="填写公告正文，支持换行。"><c:out value="${notice.content}"/></textarea>
                    </div>
                </div>
                <div class="form-actions">
                    <button class="btn btn-primary" type="submit">
                        <svg class="ico"><use href="#i-check"/></svg>${editing ? '保存公告' : '发布公告'}
                    </button>
                    <a class="btn" href="${ctx}/teacher/notices">取消</a>
                </div>
            </form>
        </div>
    </div>
    <aside>
        <div class="help-box">
            <strong>教师公告说明</strong><br>
            <ul style="margin:8px 0 0;padding-left:18px;">
                <li>只能编辑、删除自己发布的公告。</li>
                <li>取消“立即发布”可保存为草稿，学生不可见。</li>
                <li>课程调整等重要通知建议置顶。</li>
            </ul>
        </div>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
