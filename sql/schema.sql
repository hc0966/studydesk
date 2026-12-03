-- StudyDesk 数据库结构
-- 程序第一次运行时会自动创建，也可以手动执行本文件。

CREATE TABLE IF NOT EXISTS tasks (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    title    TEXT NOT NULL,
    category TEXT,
    priority TEXT,
    due_date TEXT,
    done     INTEGER NOT NULL DEFAULT 0
);
