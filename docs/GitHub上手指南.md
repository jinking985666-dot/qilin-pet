# GitHub 首次上传手把手指南（你的第一个项目）

你的电脑已经装了 Git（D:\Git），按顺序做，全程约 30 分钟。

## 第一步：告诉 Git 你是谁（只需一次）

打开 PowerShell，执行：

```powershell
git config --global user.name "你的GitHub用户名"
git config --global user.email "你的GitHub注册邮箱"
```

## 第二步：在 GitHub 网站建空仓库

1. 登录 github.com，右上角 + → New repository
2. 名字填 `qilin-pet`，选 Public，**不要**勾选 Add README，点 Create
3. 建好后复制仓库地址，形如：`https://github.com/用户名/qilin-pet.git`

## 第三步：把本地项目变成 Git 仓库

在 `D:\java\Homework` 下执行：

```powershell
git init
```

项目里已经准备好 `.gitignore`（忽略 `out/`、`save.dat` 等编译产物和本地存档），不需要再手动创建。

意思是编译产物和本地存档不上传。

## 第四步：提交并推送（以后每次更新都重复这三条）

```powershell
git add .
git commit -m "first commit: qilin desktop pet"
git branch -M main
git remote add origin https://github.com/用户名/qilin-pet.git
git push -u origin main
```

推送时会弹出登录窗口，用浏览器登录 GitHub 授权即可，之后不用再登。

## 以后改了代码怎么更新

```powershell
git add .
git commit -m "写清楚这次改了什么"
git push
```

## 常用名词大白话

- **add**：把改动放进「待提交清单」
- **commit**：给清单拍一张快照，永久保存
- **push**：把本地快照上传到 GitHub
- **仓库（repo）**：项目的完整档案
