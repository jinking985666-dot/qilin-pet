# 启动控制台版。
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
. (Join-Path $root 'tools\java.ps1')

$bin = Resolve-JdkBin
if (-not $bin) {
    Write-Host '没有找到 JDK。请安装 JDK 8+，或设置 JAVA_HOME 后重试。' -ForegroundColor Red
    exit 1
}

$out = Join-Path $root 'out'
if (-not (Test-Path -LiteralPath (Join-Path $out 'com\group\pet\controller\ConsoleMain.class'))) {
    Write-Host '还没有编译，请先运行 .\build.ps1' -ForegroundColor Red
    exit 1
}

# 固定工作目录，保证存档 save.dat 总在项目根目录。
Push-Location -LiteralPath $root
try {
    & (Join-Path $bin 'java.exe') -cp $out com.group.pet.controller.ConsoleMain
    $exitCode = $LASTEXITCODE
} finally {
    Pop-Location
}
exit $exitCode
