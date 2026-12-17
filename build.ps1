# 编译全部 Java 源码，并把图片资源复制到 out。
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
. (Join-Path $root 'tools\java.ps1')

$bin = Resolve-JdkBin
if (-not $bin) {
    Write-Host '没有找到 JDK。请安装 JDK 8+，或设置 JAVA_HOME 后重试。' -ForegroundColor Red
    exit 1
}

$out = Join-Path $root 'out'
if (Test-Path -LiteralPath $out) {
    Remove-Item -LiteralPath $out -Recurse -Force
}
New-Item -ItemType Directory -Path $out | Out-Null

$sources = @(Get-ChildItem -LiteralPath (Join-Path $root 'src') -Recurse -Filter '*.java' |
    ForEach-Object { $_.FullName })
if ($sources.Count -eq 0) {
    Write-Host 'src 目录下没有找到 Java 源码。' -ForegroundColor Red
    exit 1
}

& (Join-Path $bin 'javac.exe') -encoding UTF-8 -d $out $sources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

# 复制资源文件本身到 classpath 对应目录，避免重复构建出现 assets\assets 嵌套。
$assetOut = Join-Path $out 'com\group\pet\assets'
New-Item -ItemType Directory -Path $assetOut -Force | Out-Null
Copy-Item -Path (Join-Path $root 'src\com\group\pet\assets\*') -Destination $assetOut -Force
Write-Host "Build done: $out"
