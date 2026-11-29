/* 学习任务管理系统 1.2 · 交互脚本（原生 JavaScript） */
(function () {
    "use strict";

    window.CTX = window.CTX || "";

    /* 顶部提示自动消失 */
    document.querySelectorAll("#flashStack .flash").forEach(function (el) {
        window.setTimeout(function () {
            el.classList.add("hide");
            window.setTimeout(function () { el.remove(); }, 320);
        }, 4200);
    });

    /* 危险操作二次确认：<form data-confirm="..."> 或 <a data-confirm="..."> */
    document.querySelectorAll("form[data-confirm]").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            var message = form.getAttribute("data-confirm") || "确定执行该操作吗？";
            if (!window.confirm(message)) {
                event.preventDefault();
            }
        });
    });
    document.querySelectorAll("a[data-confirm]").forEach(function (link) {
        link.addEventListener("click", function (event) {
            var message = link.getAttribute("data-confirm") || "确定执行该操作吗？";
            if (!window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    /* 表单重复提交保护 */
    document.querySelectorAll("form[data-once]").forEach(function (form) {
        form.addEventListener("submit", function () {
            var button = form.querySelector("button[type=submit]");
            if (button) {
                button.disabled = true;
                button.dataset.original = button.textContent;
                button.textContent = "处理中…";
            }
        });
    });

    /* 番茄钟倒计时 */
    var ring = document.getElementById("focusTimer");
    if (ring) {
        var end = ring.getAttribute("data-end");
        var totalMin = parseInt(ring.getAttribute("data-minutes") || "25", 10);
        var digits = document.getElementById("timerDigits");
        var label = document.getElementById("timerLabel");
        var bar = document.getElementById("focusProgress");
        var endTime = end ? new Date(end) : null;
        var finished = false;

        function pad(n) { return n < 10 ? "0" + n : "" + n; }
        function tick() {
            if (!endTime || isNaN(endTime.getTime())) { return; }
            var remain = Math.max(0, Math.floor((endTime.getTime() - Date.now()) / 1000));
            var mins = Math.floor(remain / 60);
            var secs = remain % 60;
            if (digits) { digits.textContent = pad(mins) + ":" + pad(secs); }
            var elapsed = Math.max(0, totalMin * 60 - remain);
            var percent = Math.min(100, (elapsed / (totalMin * 60)) * 100);
            if (ring) { ring.style.setProperty("--progress", percent.toFixed(1) + "%"); }
            if (bar) { bar.style.width = percent.toFixed(1) + "%"; }
            if (remain <= 0 && !finished) {
                finished = true;
                if (label) { label.textContent = "时间到，可以点击完成"; }
            }
        }
        tick();
        window.setInterval(tick, 500);
    }

    /* 自定义专注时长：输入时同步圆环预览 */
    var durationInput = document.getElementById("durationMin");
    if (durationInput) {
        var previewDigits = document.getElementById("timerDigits");
        var previewLabel = document.getElementById("timerLabel");
        var previewDuration = function () {
            var value = parseInt(durationInput.value, 10);
            if (isNaN(value) || value < 1 || value > 99) { return; }
            if (previewDigits) {
                previewDigits.textContent = (value < 10 ? "0" + value : "" + value) + ":00";
            }
            if (previewLabel) { previewLabel.textContent = "准备好后开始专注"; }
        };
        durationInput.addEventListener("input", previewDuration);
        previewDuration();
    }

    /* 图表统一初始化 */
    window.studyCharts = window.studyCharts || [];
    window.studyPalette = ["#4f46e5", "#0ea5e9", "#10b981", "#f59e0b", "#ef4444", "#8b5cf6", "#14b8a6", "#64748b"];
    window.renderChart = function (id, option) {
        var el = document.getElementById(id);
        if (!el || !window.echarts) { return null; }
        var chart = window.echarts.init(el);
        option.color = option.color || window.studyPalette;
        option.textStyle = option.textStyle || { fontFamily: '"Segoe UI","PingFang SC","Microsoft YaHei",sans-serif' };
        chart.setOption(option);
        window.studyCharts.push(chart);
        return chart;
    };
    window.addEventListener("resize", function () {
        (window.studyCharts || []).forEach(function (chart) { chart.resize(); });
    });
})();
