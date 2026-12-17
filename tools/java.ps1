# 共享的 JDK 定位脚本：build.ps1 / run.ps1 / run-console.ps1 都会点引用它。
# 查找顺序：JAVA_HOME -> PATH 中的 javac -> VS Code Java 扩展自带 JDK -> 常见 JDK 安装目录。

function Resolve-JdkBin {
    $candidates = New-Object System.Collections.Generic.List[string]

    if ($env:JAVA_HOME) {
        $candidates.Add($env:JAVA_HOME)
    }

    $javacCommand = Get-Command javac -ErrorAction SilentlyContinue
    if ($javacCommand) {
        $candidates.Add((Split-Path -Parent (Split-Path -Parent $javacCommand.Source)))
    }

    $vsCodeExtensions = Join-Path $env:USERPROFILE '.vscode\extensions'
    if (Test-Path -LiteralPath $vsCodeExtensions) {
        Get-ChildItem -LiteralPath $vsCodeExtensions -Directory -Filter 'redhat.java-*' -ErrorAction SilentlyContinue |
            ForEach-Object {
                $jreRoot = Join-Path $_.FullName 'jre'
                if (Test-Path -LiteralPath $jreRoot) {
                    Get-ChildItem -LiteralPath $jreRoot -Directory -ErrorAction SilentlyContinue |
                        ForEach-Object { $candidates.Add($_.FullName) }
                }
            }
    }

    $installRoots = @()
    if ($env:ProgramFiles) {
        $installRoots += (Join-Path $env:ProgramFiles 'Java')
        $installRoots += (Join-Path $env:ProgramFiles 'Eclipse Adoptium')
        $installRoots += (Join-Path $env:ProgramFiles 'Microsoft')
    }
    $programFilesX86 = [Environment]::GetEnvironmentVariable('ProgramFiles(x86)')
    if ($programFilesX86) {
        $installRoots += (Join-Path $programFilesX86 'Java')
    }
    foreach ($root in $installRoots) {
        if (Test-Path -LiteralPath $root) {
            Get-ChildItem -LiteralPath $root -Directory -ErrorAction SilentlyContinue |
                ForEach-Object { $candidates.Add($_.FullName) }
        }
    }

    foreach ($dir in $candidates) {
        $bin = Join-Path $dir 'bin'
        if ((Test-Path -LiteralPath (Join-Path $bin 'javac.exe')) -and
            (Test-Path -LiteralPath (Join-Path $bin 'java.exe'))) {
            return $bin
        }
    }
    return $null
}
