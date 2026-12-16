$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$workspace = Split-Path -Parent $root
$localRepo = Join-Path $workspace '.m2repo'
$mvnw = Join-Path $root 'mvnw.cmd'

if (-not (Test-Path -LiteralPath $localRepo)) {
    throw '未找到工作区 Maven 仓库：..\.m2repo'
}

$repoArg = '-Dmaven.repo.local=' + $localRepo
& $mvnw -B $repoArg clean verify
if ($LASTEXITCODE -ne 0) {
    throw 'MoBoxGame-MOTD 构建失败。'
}

$output = Join-Path $root 'target\MoBoxGame-MOTD-0.1.0-SNAPSHOT.jar'
if (-not (Test-Path -LiteralPath $output)) {
    throw "构建完成但未找到输出文件：$output"
}

$entries = & jar tf $output
if ($LASTEXITCODE -ne 0) {
    throw "无法检查插件 JAR 内容：$output"
}
foreach ($required in @(
    'bungee.yml',
    'org/moboxmc/MoBoxGame/MOTD/MoBoxGameMOTD.class',
    'org/moboxmc/MoBoxGame/MOTD/Listener/MaintenanceListener.class',
    'org/moboxmc/MoBoxGame/MOTD/Service/MaintenanceService.class',
    'moboxgame/motd/config.yml',
    'moboxgame/motd/messages.yml'
)) {
    if ($entries -notcontains $required) {
        throw "MOTD JAR 缺少条目：$required"
    }
}
if ($entries -match '(^|/)(maintenance-whitelist\.txt.*|maintenance\.enabled)$') {
    throw 'MOTD JAR 中发现私有维护文件，停止发布。'
}
$sharedLibEntries = @($entries | Where-Object { $_ -like 'org/moboxmc/MoBoxGame/Lib/*' })
if ($sharedLibEntries.Count -gt 0) {
    throw "MOTD JAR 不应包含共享 Lib 类：$($sharedLibEntries[0])"
}
$bungeeEntries = @($entries | Where-Object { $_ -like 'net/md_5/bungee/api/*' })
if ($bungeeEntries.Count -gt 0) {
    throw "MOTD JAR 不应包含 Bungee API：$($bungeeEntries[0])"
}
$yamlEntries = @($entries | Where-Object { $_ -like 'org/yaml/snakeyaml/*' })
if ($yamlEntries.Count -gt 0) {
    throw "MOTD JAR 不应包含 SnakeYAML：$($yamlEntries[0])"
}

$javap = Get-Command javap -ErrorAction SilentlyContinue
if ($null -ne $javap) {
    $verbose = & $javap.Source -classpath $output -verbose org.moboxmc.MoBoxGame.MOTD.MoBoxGameMOTD
    if (($verbose -join "`n") -notmatch 'major version: 52') {
        throw 'MOTD 主类不是 Java 8 字节码（major version 52）'
    }
}
Write-Host "构建完成：$output"