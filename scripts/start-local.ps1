$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot
$javaPath = "D:\java\jdk8\bin\java.exe"
$jarPath = Join-Path $repoRoot "local-bundle-trade-app\target\local-bundle-trade-app.jar"
$logDir = Join-Path $repoRoot "logs"
$stdoutLog = Join-Path $logDir "local-app.out.log"
$stderrLog = Join-Path $logDir "local-app.err.log"
$baseUrl = "http://127.0.0.1:18091"

if (-not (Test-Path $javaPath)) {
    Write-Error "未找到 Java 8：$javaPath"
}

if (-not (Test-Path $logDir)) {
    New-Item -ItemType Directory -Path $logDir | Out-Null
}

if (-not (Test-Path $jarPath)) {
    $maven = Get-Command mvn -ErrorAction SilentlyContinue
    if (-not $maven) {
        Write-Error "未找到可执行 Jar，且 PATH 中也没有 mvn。请先构建应用。"
    }

    Write-Host "未找到 Jar，开始使用 Maven 构建应用..."
    Push-Location $repoRoot
    try {
        & $maven.Source -pl local-bundle-trade-app -am package -DskipTests
    }
    finally {
        Pop-Location
    }

    if (-not (Test-Path $jarPath)) {
        Write-Error "构建完成后仍未找到 Jar：$jarPath"
    }
}

$existingHealth = $null
try {
    $existingHealth = Invoke-RestMethod -Uri "$baseUrl/actuator/health" -Method Get -TimeoutSec 2
} catch {
}

if ($existingHealth -and $existingHealth.status -eq "UP") {
    Write-Host "local-bundle-trade-service 已在运行"
    Write-Host "运行环境：local"
    Write-Host "监听端口：18091"
    Write-Host "健康检查：$baseUrl/actuator/health"
    Write-Host "链路验证：.\scripts\verify-local-flow.ps1"
    Write-Host "标准输出日志：$stdoutLog"
    Write-Host "标准错误日志：$stderrLog"
    exit 0
}

Set-Content -Path $stdoutLog -Value $null
Set-Content -Path $stderrLog -Value $null

$doubleQuote = '"'
$escapedJava = $javaPath.Replace($doubleQuote, "$doubleQuote$doubleQuote")
$escapedJar = $jarPath.Replace($doubleQuote, "$doubleQuote$doubleQuote")
$escapedStdout = $stdoutLog.Replace($doubleQuote, "$doubleQuote$doubleQuote")
$escapedStderr = $stderrLog.Replace($doubleQuote, "$doubleQuote$doubleQuote")
$escapedRepoRoot = $repoRoot.Replace($doubleQuote, "$doubleQuote$doubleQuote")
$localDbName = "local_bundle_trade"
$cmdLine = 'cmd.exe /c cd /d "{0}" && set LOCAL_BUNDLE_TRADE_DB_NAME={1} && set SPRING_PROFILES_ACTIVE=local && "{2}" -jar "{3}" 1>>"{4}" 2>>"{5}"' -f `
    $escapedRepoRoot, $localDbName, $escapedJava, $escapedJar, $escapedStdout, $escapedStderr

$createResult = Invoke-CimMethod -ClassName Win32_Process -MethodName Create -Arguments @{ CommandLine = $cmdLine }
if ($createResult.ReturnValue -ne 0) {
    Write-Error "启动 local-bundle-trade-service 失败，Win32_Process.Create 返回值：$($createResult.ReturnValue)"
}

$started = $false
for ($i = 0; $i -lt 30; $i++) {
    Start-Sleep -Seconds 1
    try {
        $health = Invoke-RestMethod -Uri "$baseUrl/actuator/health" -Method Get -TimeoutSec 2
        if ($health.status -eq "UP") {
            $started = $true
            break
        }
    } catch {
    }
}

if (-not $started) {
    Write-Host "启动命令已发送，但 30 秒内健康检查仍未就绪"
    Write-Host "标准输出日志：$stdoutLog"
    Write-Host "标准错误日志：$stderrLog"
    Write-Error "启动校验失败，请检查上述日志文件。"
}

Write-Host "local-bundle-trade-service 启动成功"
Write-Host "进程 ID：$($createResult.ProcessId)"
Write-Host "运行环境：local"
Write-Host "监听端口：18091"
Write-Host "健康检查：$baseUrl/actuator/health"
Write-Host "链路验证：.\scripts\verify-local-flow.ps1"
Write-Host "标准输出日志：$stdoutLog"
Write-Host "标准错误日志：$stderrLog"


