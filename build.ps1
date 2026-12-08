param([string]$JavaHome = $env:JAVA_HOME)
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
if ($JavaHome) { $env:JAVA_HOME = $JavaHome }
# 每次迭代自动递增补丁版本，Jar 与 plugin.yml 使用同一版本。
$versionFile = Join-Path $PSScriptRoot 'gradle.properties'
$content = [IO.File]::ReadAllText($versionFile)
$match = [regex]::Match($content, '(?m)^pluginVersion=(\d+)\.(\d+)\.(\d+)')
if (!$match.Success) { throw 'pluginVersion 必须为三段数字版本。' }
$version = '{0}.{1}.{2}' -f $match.Groups[1].Value, $match.Groups[2].Value, ([int]$match.Groups[3].Value + 1)
$content = [regex]::Replace($content, '(?m)^pluginVersion=.*$', "pluginVersion=$version")
[IO.File]::WriteAllText($versionFile, $content, [Text.UTF8Encoding]::new($false))
& .\gradlew.bat check jar --offline --console=plain
if ($LASTEXITCODE -ne 0) { throw '构建或验证失败，请查看上方输出。' }
Get-Item -LiteralPath "build/libs/CloudHidePlayers-$version.jar"
