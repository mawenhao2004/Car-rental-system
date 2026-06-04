# 删除迁移后遗留的空 frontend 目录（请先完全退出 Cursor / 关闭占用该目录的终端）
$ErrorActionPreference = 'Stop'
$dir = Join-Path (Split-Path -Parent $PSScriptRoot) 'frontend'
if (-not (Test-Path -LiteralPath $dir)) {
    Write-Host 'frontend 目录不存在，无需删除。'
    exit 0
}
Remove-Item -LiteralPath $dir -Recurse -Force
if (Test-Path -LiteralPath $dir) {
    Write-Error '删除失败：请关闭 Cursor 与 npm/vite 后重试，或在资源管理器中手动删除 frontend 文件夹。'
}
Write-Host '已删除 frontend 目录。'
