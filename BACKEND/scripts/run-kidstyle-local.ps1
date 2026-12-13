# Start only the KidStyle local development stack. Ctrl+C stops owned processes.
[CmdletBinding()]
param([switch]$RequireRegistrationOtp)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$frontend = Join-Path $root 'kaito-kid-react'
$services = @(
    @{ Name='API.Auth'; Port=5053 },
    @{ Name='API.Admin'; Port=5089 },
    @{ Name='API.Customer'; Port=5265 },
    @{ Name='API.Gateway'; Port=5155 }
)
$ports = @(5053,5089,5265,5155,5173)
$owned = @()
function Test-LocalPort([int]$Port) {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $result = $client.BeginConnect('127.0.0.1',$Port,$null,$null)
        if (!$result.AsyncWaitHandle.WaitOne(500)) { return $false }
        $client.EndConnect($result)
        return $true
    } catch { return $false }
    finally { $client.Dispose() }
}
if (!(Test-LocalPort 3306)) { throw 'Start MySQL in XAMPP first (127.0.0.1:3306).' }
foreach ($port in $ports) {
    $listeners = @(Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue)
    if ($listeners.Count -gt 0) { throw "Port $port is occupied. Stop the other application manually. Nothing was started." }
}
$logDir = Join-Path ([System.IO.Path]::GetTempPath()) ('KidStyle-' + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $logDir | Out-Null
Write-Host "Logs: $logDir"
Push-Location $root
try {
    $env:Auth__RequireOtpForRegister = $RequireRegistrationOtp.IsPresent.ToString().ToLowerInvariant()
    $env:VITE_REQUIRE_OTP_REGISTER = $env:Auth__RequireOtpForRegister
    Write-Host "Registration OTP: $env:VITE_REQUIRE_OTP_REGISTER"
    & dotnet build BACKEND/BACKEND.slnx
    if ($LASTEXITCODE -ne 0) { throw 'Backend build failed.' }
    Push-Location $frontend
    try {
        if (!(Test-Path 'node_modules/vite/bin/vite.js')) {
            if (Test-Path 'package-lock.json') { & npm.cmd ci }
            else { & npm.cmd install --no-package-lock }
            if ($LASTEXITCODE -ne 0) { throw 'Frontend dependency installation failed.' }
        }
        & npm.cmd run build
        if ($LASTEXITCODE -ne 0) { throw 'Frontend build failed.' }
    } finally { Pop-Location }
    $env:ASPNETCORE_ENVIRONMENT = 'Development'
    $env:ConnectionStrings__DefaultConnection = 'Server=127.0.0.1;Port=3306;Database=kidstyle;User ID=root;Password=;SslMode=None;'
    $env:Database__Engine = 'mariadb'
    $env:Database__ServerVersion = '10.4.32'
    $env:VITE_API_BASE_URL = 'http://localhost:5155'
    $dotnetExe = (Get-Command dotnet -ErrorAction Stop).Source
    $nodeExe = (Get-Command node -ErrorAction Stop).Source
    foreach ($svc in $services) {
        $dir = Join-Path $root ('BACKEND\' + $svc.Name)
        $dll = 'bin\Debug\net10.0\' + $svc.Name + '.dll'
        $p = Start-Process -FilePath $dotnetExe -ArgumentList @($dll,'--urls',("http://localhost:" + $svc.Port)) -WorkingDirectory $dir -RedirectStandardOutput (Join-Path $logDir ($svc.Name + '.out.log')) -RedirectStandardError (Join-Path $logDir ($svc.Name + '.err.log')) -NoNewWindow -PassThru
        $owned += $p
        $deadline = (Get-Date).AddSeconds(45)
        do {
            if ($p.HasExited) { throw "$($svc.Name) exited. Inspect logs in $logDir." }
            if (Test-LocalPort $svc.Port) { break }
            Start-Sleep -Milliseconds 500
        } while ((Get-Date) -lt $deadline)
        if (!(Test-LocalPort $svc.Port)) { throw "$($svc.Name) did not listen on port $($svc.Port). Inspect $logDir." }
        Write-Host "LISTENING $($svc.Name) localhost:$($svc.Port)"
    }
    $p = Start-Process -FilePath $nodeExe -ArgumentList @('node_modules/vite/bin/vite.js','--host','127.0.0.1','--port','5173','--strictPort') -WorkingDirectory $frontend -RedirectStandardOutput (Join-Path $logDir 'frontend.out.log') -RedirectStandardError (Join-Path $logDir 'frontend.err.log') -NoNewWindow -PassThru
    $owned += $p
    $deadline = (Get-Date).AddSeconds(45)
    do {
        if ($p.HasExited) { throw "Frontend exited. Inspect $logDir." }
        if (Test-LocalPort 5173) { break }
        Start-Sleep -Milliseconds 500
    } while ((Get-Date) -lt $deadline)
    if (!(Test-LocalPort 5173)) { throw "Frontend did not start. Inspect $logDir." }
    foreach ($url in @('http://localhost:5155/health','http://localhost:5155/api/products','http://localhost:5173/')) {
        Write-Host "Checking $url"
        $resp = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 30
        Write-Host "HTTP $($resp.StatusCode) $url"
    }
    Write-Host "KidStyle ready: http://localhost:5173/"
    Write-Host "Logs: $logDir"
    Write-Host 'Press Ctrl+C to stop the processes started by this script.'
    while ($true) {
        foreach ($proc in $owned) {
            if ($proc.HasExited) { throw "A KidStyle process exited. Inspect $logDir." }
        }
        Start-Sleep -Seconds 2
    }
} finally {
    foreach ($proc in $owned) {
        if (!$proc.HasExited) { Stop-Process -InputObject $proc -ErrorAction SilentlyContinue }
    }
    Pop-Location
}
