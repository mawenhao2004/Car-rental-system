# 使用 UTF-8 初始化/重建 51a_01 数据库（唯一脚本 db/51a_01.sql）
# 用法（在项目根目录 PowerShell）：
#   .\tools\init-database.ps1

param(
    [string]$Mysql = "C:\MySQL\MySQL Server 8.0\bin\mysql.exe",
    [string]$DbHost = "127.0.0.1",
    [int]$Port = 3306,
    [string]$User = "root",
    [string]$Password = "123456"
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$sqlInit = Join-Path $root "db\51a_01.sql"

if (-not (Test-Path $Mysql)) {
    Write-Error "未找到 mysql.exe，请修改 -Mysql 参数为你的 MySQL 路径"
}

function Invoke-SqlFile([string]$path) {
    if (-not (Test-Path -LiteralPath $path)) {
        Write-Error "SQL file not found: $path"
    }
    Write-Host "Run: $path"
    $mysqlArgs = @(
        "--host=$DbHost",
        "--port=$Port",
        "--user=$User",
        "--password=$Password",
        "--default-character-set=utf8mb4"
    )
    $utf8NoBom = New-Object System.Text.UTF8Encoding $false
    $sql = [System.IO.File]::ReadAllText($path, $utf8NoBom)
    $prevEap = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        $sql | & $Mysql @mysqlArgs 2>&1 | ForEach-Object {
            if ($_ -is [System.Management.Automation.ErrorRecord]) {
                Write-Host $_.ToString()
            } else {
                Write-Host $_
            }
        }
        if ($LASTEXITCODE -ne 0) {
            Write-Error "SQL failed ($path) exit $LASTEXITCODE"
        }
    } finally {
        $ErrorActionPreference = $prevEap
    }
}

Write-Host "MySQL: ${User}@${DbHost}:${Port}"

if (-not (Test-Path $sqlInit)) {
    Write-Error "缺少 db/51a_01.sql"
}

Write-Host "Rebuilding database 51a_01 from single init script..."
Invoke-SqlFile $sqlInit

Write-Host "Done. Restart Spring Boot and refresh the browser."
