﻿$root = Split-Path -Parent $PSScriptRoot
$pids = Join-Path $root '.runtime\pids'
if (-not (Test-Path $pids)) { Write-Host '没有运行中的服务'; exit 0 }

Get-ChildItem $pids -Filter *.pid | ForEach-Object {
    $name = $_.BaseName
    $id = Get-Content $_.FullName -ErrorAction SilentlyContinue
    if ($id) {
        $proc = Get-Process -Id $id -ErrorAction SilentlyContinue
        if ($proc) {
            Stop-Process -Id $id -Force -ErrorAction SilentlyContinue
            Write-Host "已停止 $name (PID $id)"
        }
    }
    Remove-Item $_.FullName -Force -ErrorAction SilentlyContinue
}

foreach ($port in 8080, 5173, 5175) {
    $conn = Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue
    foreach ($c in $conn) {
        Stop-Process -Id $c.OwningProcess -Force -ErrorAction SilentlyContinue
    }
}
Write-Host '服务已停止（MySQL 3307 数据保留）'
