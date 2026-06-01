# InfoHub 综合资讯平台 — Phase 2 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在 Phase 1 基础上扩展 InfoHub，新增完整日历+待办、富文本笔记、本地设置和多语言支持。

**Architecture:** 继续沿用 Phase 1 的单 Activity + Bottom Navigation + MVVM + Room 架构。扩展数据库版本到 v2，增加待办和笔记表。

**Tech Stack:** Phase 1 全部技术 + AlarmManager (提醒) + DataStore (设置持久化)

---

## Task 1: 扩展数据层 — Room Entity / Dao / Database v2

**Files:**
- Modify: `data/db/AppDatabase.kt` — 升级到 v2，增加 TodoEntity、NoteEntity
- Create: `data/db/entity/TodoEntity.kt`
- Create: `data/db/entity/NoteEntity.kt`
- Create: `data/db/dao/TodoDao.kt`
- Create: `data/db/dao/NoteDao.kt`
- Create: `data/db/migration/Migration_1_2.kt`
- Modify: `data/repository/` — 新增 TodoRepository、NoteRepository

---

## Task 2: 完整日历 + 待办

**Files:**
- Create: `viewmodel/TodoViewModel.kt`
- Create: `ui/screens/todo/TodoScreen.kt` — 替换占位页
- Create: `ui/screens/todo/CalendarScreen.kt` — 月/周/日视图
- Create: `ui/screens/todo/AddTodoScreen.kt` — 添加/编辑待办
- Create: `ui/components/CalendarView.kt` — 日历网格组件
- Create: `ui/components/TodoItem.kt` — 待办列表项组件
- Create: `util/AlarmScheduler.kt` — 提醒调度

---

## Task 3: 富文本笔记

**Files:**
- Create: `viewmodel/NotesViewModel.kt`
- Create: `ui/screens/notes/NotesScreen.kt` — 笔记列表（替换占位页）
- Create: `ui/screens/notes/NoteEditorScreen.kt` — 富文本编辑器
- Create: `ui/components/NoteCard.kt` — 笔记卡片组件
- Create: `ui/components/RichTextEditor.kt` — 富文本编辑组件

---

## Task 4: 本地设置 + 多语言 + 导航更新

**Files:**
- Modify: `viewmodel/ProfileViewModel.kt` — 增加头像、昵称设置
- Modify: `ui/screens/profile/ProfileScreen.kt` — 头像选择、昵称编辑
- Create: `app/src/main/res/values-zh/strings.xml` — 中文（已有）
- Create: `app/src/main/res/values-en/strings.xml` — 英文
- Modify: `ui/navigation/AppNavHost.kt` — 更新路由，移除占位
- Modify: `MainActivity.kt` — 多语言切换

---

## Task 5: 构建验证

- 运行 `./gradlew assembleDebug` 验证编译通过
- 修复所有编译错误
