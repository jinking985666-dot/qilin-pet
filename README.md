# 麒麟养成记（Qilin Desktop Pet）

一个用 Java 编写的桌面宠物养成作品：神兽麒麟住在你的桌面上，会呼吸、会切换进食/玩耍/睡觉动作帧、会自己碎碎念，你可以喂食、玩耍、休息和哄它睡觉。退出自动存档，下次启动接着养；同时提供完整的控制台版本，无图形界面也能运行。

## 功能一览

- **桌宠形态**：透明无边框置顶窗口，左键拖动、左键单击互动、右键菜单、系统托盘
- **四帧动作**：待机、进食、玩耍、睡觉，动作与操作一一对应，结束后自动回到待机/睡觉状态
- **状态面板**：实时显示生命、饱食、心情三条进度条，跟随桌宠移动并自动避免拖出屏幕
- **养成系统**：喂食、玩耍、休息、推进一天、自然消耗、经验升级
- **异常处理**：喂食过饱抛 `OverfeedException`，没精神抛 `PetTiredException`，生命归零抛 `PetDeadException`
- **自动存档**：对象序列化到项目根目录的 `save.dat`，启动自动读档；写入时先写临时文件再替换，避免损坏旧存档
- **单实例运行**：通过文件锁避免重复启动多个桌宠；退出时统一停止定时器、存档并移除托盘图标
- **控制台版**：数字菜单完整可玩，与桌宠版共用业务规则和存档，适合演示和无图形环境

## 项目结构

```
src/com/group/pet/
├── Main.java                 桌宠版入口（单实例检查 + 启动窗口）
├── model/                    实体层：Pet 抽象类、Qilin、PetState
├── exception/                自定义异常体系
├── service/                  业务接口与实现（数值规则）
├── controller/               控制台入口与菜单循环
├── storage/                  序列化存档（原子写入）
├── desktop/                  桌宠窗口、帧绘制、气泡折行、状态面板、台词库、单实例锁
└── assets/                   四帧透明 PNG（总计约 200KB）

docs/                         分阶段讲解与 GitHub 上手指南
tools/java.ps1                共享的 JDK 定位脚本
build.ps1 / run.ps1 / run-console.ps1
```

## 运行方法

需要 JDK（开发使用 JDK 25，代码兼容 Java 8 语法）。

脚本会按以下顺序自动寻找 JDK：`JAVA_HOME` → PATH 中的 `javac` → VS Code Java 扩展自带 JDK → 常见 JDK 安装目录，不再依赖某一台电脑上的固定路径。

桌宠版：

```powershell
.\build.ps1
.\run.ps1
```

控制台版：

```powershell
.\build.ps1
.\run-console.ps1
```

如果 PowerShell 提示「无法加载文件……未进行数字签名」（执行策略限制），可以用下面任一方式运行：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File .\run.ps1
```

或只对当前用户放开本地脚本：

```powershell
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
```

手动命令行方式（PowerShell）：

```powershell
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $sources
java -cp out com.group.pet.Main
```

存档文件 `save.dat` 默认生成在项目根目录；删除它即可重新领养。桌宠版和控制台版共用该存档，建议不要同时运行两个版本写入同一个存档。

## 小提示

- 右键菜单「查看状态」会在控制台打印完整档案，并在气泡里显示中文状态。
- 睡觉时喂食/玩耍/休息会被拦下，单击桌宠或右键「醒来」即可继续互动。
- 「最小化到托盘」会同步隐藏状态面板；从托盘恢复时按之前的面板开关状态显示。

## 知识点对应

面向对象（类、对象、封装、继承、抽象类）、接口、枚举、异常处理、集合框架、Swing 图形编程、IO 序列化、事件驱动模型、多线程定时器、文件锁。
