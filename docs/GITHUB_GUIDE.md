# GitHub 提交指南

本项目已经按「可直接导入 Eclipse、可直接用脚本编译运行」的方式组织。本文档说明如何把 `studydesk/` 上传到**你自己的 GitHub 账号**，并完成提交前检查。

> 课程要求：最终只提交 GitHub 项目地址，但提交者必须是仓库所有者。请把仓库建在自己的账号下，不要推到同学或他人的仓库。

---

## 1. 提交前检查

在项目根目录执行：

```powershell
# 确认能编译
.\build.ps1

# 确认测试通过
.\test.ps1
```

期望最后看到：

```text
[ 26 tests successful ]
[  0 tests failed     ]
```

确认以下文件存在：

```text
README.md
LICENSE
docs/REPORT.md
docs/TESTING.md
docs/REFERENCES.md
docs/DEMO_SCRIPT.md
docs/GITHUB_GUIDE.md
sql/schema.sql
screenshots/01-tasks.png
screenshots/02-timer.png
screenshots/03-statistics.png
```

确认以下内容**不要**提交：

- `data/studydesk.db`（运行时数据库，已在 `.gitignore` 中排除）；
- `exports/*.csv`（导出结果）；
- `bin/`、`test-bin/`（编译产物）；
- `.screenshot/`（仅本地截图辅助代码，不属于应用）；
- 任何个人 token、密码、学号、真实任务数据。

---

## 2. 初始化本地 Git 仓库

### 2.1 进入项目目录

```powershell
cd "C:\path\to\studydesk"
```

把路径替换成你本机的实际目录。路径中有空格或中文时，保留双引号。

### 2.2 配置作者信息

只配置一次即可：

```powershell
git config --global user.name "何晨"
git config --global user.email "你的GitHub邮箱@example.com"
```

`user.name` 建议与 GitHub 显示名一致；`user.email` 建议使用 GitHub 账号的主邮箱，这样提交记录才会关联到你的头像。

检查：

```powershell
git config --global --list
```

### 2.3 初始化并查看状态

```powershell
git init
git branch -M main
git status
```

`git status` 中不应出现 `data/studydesk.db`、`bin/`、`exports/`。如果出现，先检查 `.gitignore` 是否被误删。

---

## 3. 建议的提交历史

一次把所有文件塞进一个 `init` 提交也能交，但**分逻辑提交**更能体现开发过程。可以按下面顺序提交：

### 提交 1：工程骨架与构建脚本

```powershell
git add .project .classpath .settings .gitignore build.ps1 run.ps1 test.ps1 lib sql
git commit -m "chore: add Eclipse project, dependencies and build scripts"
```

### 提交 2：领域模型与数据访问

```powershell
git add src/com/studydesk/model src/com/studydesk/db src/com/studydesk/util
git commit -m "feat: add task model, SQLite schema and DAO layer"
```

### 提交 3：业务服务

```powershell
git add src/com/studydesk/service
git commit -m "feat: add task, timer, statistics and CSV services"
```

### 提交 4：Swing 界面

```powershell
git add src/com/studydesk/App.java src/com/studydesk/DemoData.java src/com/studydesk/ui
git commit -m "feat: build Swing task, pomodoro and statistics UI"
```

### 提交 5：测试

```powershell
git add test
git commit -m "test: add 26 JUnit 5 tests for core logic"
```

### 提交 6：文档与截图

```powershell
git add README.md LICENSE docs screenshots data/.gitkeep exports/.gitkeep
git commit -m "docs: add README, report, testing and submission guides"
```

> 如果某一步的 `git add` 报「pathspec did not match」，说明该路径还没有文件或拼写不一致。先用 `Get-ChildItem` 确认，不要跳过。
>
> 如果 `.gitkeep` 没有被跟踪，检查 `.gitignore` 中是否把整个目录忽略了；本项目已用 `exports/*` + `!exports/.gitkeep` 放行空目录占位文件。

---

## 4. 在 GitHub 创建仓库

### 4.1 网页创建

1. 登录 GitHub，确认右上角是你自己的账号；
2. 点击右上角 `+` → `New repository`；
3. Repository name 填 `studydesk`；
4. Description 可填：`Java Swing personal study task and Pomodoro manager (course project)`；
5. 选择 **Public**（课程提交通常要求公开；如果教师要求 Private，按教师要求）；
6. **不要**勾选 `Add a README file`、`.gitignore`、`LICENSE`，因为本地已经有这些文件；
7. 点击 `Create repository`。

创建后页面会显示仓库地址，例如：

```text
https://github.com/<你的用户名>/studydesk.git
```

### 4.2 关联远程仓库并推送

```powershell
git remote add origin https://github.com/<你的用户名>/studydesk.git
git remote -v
git push -u origin main
```

把 `<你的用户名>` 替换成实际用户名。`git remote -v` 应显示 `fetch` 和 `push` 两行，且地址正确。

### 4.3 认证方式

推送时 Git 会要求认证。推荐：

- **Git Credential Manager**：Windows 版 Git 通常自带，第一次推送会弹出浏览器登录；
- **Personal Access Token（PAT）**：GitHub → Settings → Developer settings → Personal access tokens，创建 fine-grained token，至少给目标仓库 `Contents: Read and write` 权限；推送时用 token 作为密码。

不要把 token 写进远程 URL、脚本、README 或提交记录。如果误提交，立即在 GitHub 撤销该 token。

### 4.4 可选：使用 GitHub CLI

如果安装了 `gh`：

```powershell
gh auth login
gh repo create studydesk --public --source=. --remote=origin --push
```

这条命令会自动创建仓库并推送。执行前确认 `gh auth status` 登录的是你的账号。

---

## 5. 推送后检查

打开 `https://github.com/<你的用户名>/studydesk`，逐项确认：

- [ ] 仓库所有者是你本人；
- [ ] 首页 README 正常渲染，三张截图能显示；
- [ ] `src/`、`test/`、`lib/`、`docs/`、`sql/` 都存在；
- [ ] `docs/REPORT.md` 中的相对链接能打开；
- [ ] `LICENSE` 显示 MIT，版权人是何晨；
- [ ] 提交历史有多个有意义的提交，而不是只有一个 `upload`；
- [ ] 没有 `data/studydesk.db`、`bin/`、`exports/*.csv`、`.screenshot/`；
- [ ] 仓库是 Public（或符合教师要求）；
- [ ] README 中的运行命令与仓库实际结构一致；
- [ ] 如果录制了视频，视频简介中的 GitHub 地址正确。

可以在本地再验证一次「干净克隆」：

```powershell
cd $env:TEMP
git clone https://github.com/<你的用户名>/studydesk.git studydesk-check
cd studydesk-check
.\test.ps1
```

如果干净克隆也能通过 26 个测试，说明仓库没有漏提交关键文件。

---

## 6. 常见问题

### 6.1 `remote origin already exists`

说明之前已经添加过远程仓库。先查看：

```powershell
git remote -v
```

如果地址错误：

```powershell
git remote set-url origin https://github.com/<你的用户名>/studydesk.git
```

### 6.2 `src refspec main does not match any`

通常是因为还没有提交，或当前分支不叫 `main`。检查：

```powershell
git status
git branch
git log --oneline
```

先完成提交，再执行 `git branch -M main` 和 `git push -u origin main`。

### 6.3 `failed to push some refs` / `rejected`

远程仓库有本地没有的提交（例如创建时勾选了 README）。先拉取并变基：

```powershell
git pull --rebase origin main
git push -u origin main
```

如果冲突，按 Git 提示解决后 `git add`、`git rebase --continue`。

### 6.4 文件太大

`lib/` 中两个 jar 合计约 17 MB，单个文件远低于 GitHub 的 100 MB 限制，正常推送即可。不要为了「减小仓库」删掉依赖，否则别人克隆后无法直接运行。

如果以后加入更大的二进制文件，再考虑 Git LFS；当前项目不需要。

### 6.5 中文文件名或路径乱码

Git 默认可以处理 UTF-8 路径。若 `git status` 显示转义形式，可设置：

```powershell
git config --global core.quotepath false
```

这只会改善显示，不改变文件内容。

### 6.6 提交记录作者不对

检查：

```powershell
git log --format="%h %an <%ae> %s"
```

如果作者信息错了，修改配置后可以用：

```powershell
git commit --amend --reset-author --no-edit
```

仅对最近一次提交有效；更早的提交需要交互式 rebase，操作前先备份。

---

## 7. 提交地址

最终提交内容通常只需要：

```text
https://github.com/<你的用户名>/studydesk
```

提交前再次确认：

1. 退出 GitHub 登录或使用无痕窗口，仓库仍能打开（说明是 Public）；
2. 页面右上角所有者是你的用户名；
3. README 第一屏能看懂项目是什么、怎么运行；
4. 报告、测试、参考文献、演示脚本都能从 README 进入。

做到这四点，教师打开链接时就能在几分钟内判断：**这是谁的项目、做了什么、怎么运行、结果如何、文档是否完整。**
