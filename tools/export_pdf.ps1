# 导出 PDF（Word COM）。必须以 UTF-8 BOM 保存本文件，否则中文路径会被 PowerShell 5.1 读乱。
param(
    [string]$Doc = "docs\课程设计报告_初稿.docx",
    [string]$Pdf = "docs\_preview.pdf"
)

$root = "C:\Users\李家俊\Desktop\work\dsh工作区\javaweb-学习任务管理系统"
$docPath = Join-Path $root $Doc
$pdfPath = Join-Path $root $Pdf
if (Test-Path $pdfPath) { Remove-Item $pdfPath -Force }

$job = Start-Job -ScriptBlock {
    param($docPath, $pdfPath)
    $word = New-Object -ComObject Word.Application
    $word.Visible = $false
    $word.DisplayAlerts = 0
    $doc = $word.Documents.Open($docPath)
    $doc.Fields.Update() | Out-Null
    $pages = $doc.ComputeStatistics(2)
    $doc.ExportAsFixedFormat($pdfPath, 17, $false, 0, 0, 0, 0, $false, $true, 0, $false, $true, $false)
    $doc.Close(0)
    $word.Quit()
    "pages=$pages"
} -ArgumentList $docPath, $pdfPath

if (Wait-Job $job -Timeout 150) {
    Receive-Job $job
} else {
    "TIMEOUT"
    Stop-Job $job
    Get-Process WINWORD -ErrorAction SilentlyContinue | Stop-Process -Force
}
Remove-Job $job -Force
