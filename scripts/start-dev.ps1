﻿# 机关服务平台开发环境一键启动
# 使用：powershell -ExecutionPolicy Bypass -File scripts/start-dev.ps1

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$runtime = Join-Path $root '.runtime'
$logs = Join-Path $runtime 'logs'
$pids = Join-Path $runtime 'pids'
New-Item -ItemType Directory -Force -Path $logs, $pids | Out-Null

$jdk = 'C:\Program Files\Eclipse Adoptium\jdk-22.0.2.9-hotspot'
if (-not (Test-Path $jdk)) { $jdk = $env:JAVA_HOME }

function Wait-Port([int]$port, [int]$seconds = 60) {
    for ($i = 0; $i -lt $seconds; $i++) {
        if (Test-NetConnection -ComputerName 127.0.0.1 -Port $port -InformationLevel Quiet -WarningAction SilentlyContinue) { return $true }
        Start-Sleep -Seconds 1
    }
    return $false
}

Write-Host '[1/5] 检查 MySQL 3307 ...' -ForegroundColor Cyan
if (-not (Wait-Port 3307 2)) {
    $mysqld = 'D:\BtSoft\mysql\MySQL8.0\bin\mysqld.exe'
    $args = @('--no-defaults', '--basedir=D:\BtSoft\mysql\MySQL8.0', "--datadir=$runtime\mysql-data",
        '--port=3307', '--bind-address=127.0.0.1', "--log-error=$logs\mysql.log",
        "--pid-file=$runtime\mysql.pid", '--max-connections=200', '--character-set-server=utf8mb4')
    $p = Start-Process -FilePath $mysqld -ArgumentList $args -WindowStyle Hidden -PassThru
    $p.Id | Set-Content (Join-Path $pids 'mysql.pid')
    if (-not (Wait-Port 3307 60)) { throw 'MySQL 3307 启动失败，请查看 .runtime/logs/mysql.log' }
}
Write-Host '  MySQL 已就绪' -ForegroundColor Green

Write-Host '[2/5] 检查 Redis 6379 ...' -ForegroundColor Cyan
if (-not (Wait-Port 6379 5)) { throw 'Redis 未启动，请先启动本机 Redis 服务' }
Write-Host '  Redis 已就绪' -ForegroundColor Green

Write-Host '[3/5] 启动后端 8080 ...' -ForegroundColor Cyan
if (-not (Wait-Port 8080 2)) {
    $env:JAVA_HOME = $jdk
    $env:Path = "$jdk\bin;$env:Path"
    $mvn = 'D:\soft\apache-maven-3.8.8\bin\mvn.cmd'
    $log = Join-Path $logs 'backend-dev.log'
    $p = Start-Process -FilePath 'powershell.exe' -ArgumentList @('-NoProfile', '-Command',
        "`$env:JAVA_HOME='$jdk'; `$env:Path='$jdk\bin;'+`$env:Path; Set-Location '$root\backend'; & '$mvn' -q -DskipTests spring-boot:run *> '$log'") `
        -WindowStyle Hidden -PassThru
    $p.Id | Set-Content (Join-Path $pids 'backend.pid')
    if (-not (Wait-Port 8080 120)) { throw '后端启动失败，请查看 .runtime/logs/backend-dev.log' }
}
Write-Host '  后端已就绪 http://127.0.0.1:8080' -ForegroundColor Green

Write-Host '[4/5] 启动 PC 管理端 5173 ...' -ForegroundColor Cyan
if (-not (Wait-Port 5173 2)) {
    $p = Start-Process -FilePath 'powershell.exe' -ArgumentList @('-NoProfile', '-Command',
        "Set-Location '$root\web-admin'; npm run dev *> '$logs\web-admin-dev.log'") -WindowStyle Hidden -PassThru
    $p.Id | Set-Content (Join-Path $pids 'web-admin.pid')
}
Write-Host '[5/5] 启动申请端 H5 5175 ...' -ForegroundColor Cyan
if (-not (Wait-Port 5175 2)) {
    $p = Start-Process -FilePath 'powershell.exe' -ArgumentList @('-NoProfile', '-Command',
        "Set-Location '$root\h5'; npm run dev *> '$logs\h5-dev.log'") -WindowStyle Hidden -PassThru
    $p.Id | Set-Content (Join-Path $pids 'h5.pid')
}

$ok = $true
if (-not (Wait-Port 5173 60)) { Write-Host '  PC 管理端未就绪，查看 .runtime/logs/web-admin-dev.log' -ForegroundColor Yellow; $ok = $false }
if (-not (Wait-Port 5175 60)) { Write-Host '  H5 未就绪，查看 .runtime/logs/h5-dev.log' -ForegroundColor Yellow; $ok = $false }

function Check-Health([string]$url) {
    try {
        $res = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 5
        return $res.StatusCode -eq 200
    } catch { return $false }
}

Write-Host ''
Write-Host '================ 启动结果 ================' -ForegroundColor Cyan
Write-Host ("后端健康检查: " + $(if (Check-Health 'http://127.0.0.1:8080/actuator/health') { '正常' } else { '异常' }))
Write-Host ("PC 管理端:    " + $(if (Check-Health 'http://127.0.0.1:5173') { '正常' } else { '异常' }) + '  http://127.0.0.1:5173')
Write-Host ("申请端 H5:    " + $(if (Check-Health 'http://127.0.0.1:5175') { '正常' } else { '异常' }) + '  http://127.0.0.1:5175')
Write-Host ''
Write-Host '演示账号：' -ForegroundColor Yellow
Write-Host '  租户管理端  admin / Admin@123       单位编码 yuanbenji'
Write-Host '  平台运营端  admin / Admin@123       http://127.0.0.1:5173/platform/login'
Write-Host '  申请端 H5   zhangsan / Staff@123    http://127.0.0.1:5175'
Write-Host '  移动管理端  repair / Repair@123；approver / Approve@123'
Write-Host ''
Write-Host '停止服务：powershell -ExecutionPolicy Bypass -File scripts/stop-dev.ps1' -ForegroundColor Gray
if (-not $ok) { exit 1 }
