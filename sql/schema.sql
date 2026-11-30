-- StudyDesk database schema (SQLite 3)
-- The application executes the same statements from Database.initialize().
-- This file is provided for documentation and manual inspection.

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS tasks (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    title         TEXT    NOT NULL,
    description   TEXT    NOT NULL DEFAULT '',
    category      TEXT    NOT NULL DEFAULT '未分类',
    priority      TEXT    NOT NULL DEFAULT 'MEDIUM'
                          CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    due_date      TEXT,
    status        TEXT    NOT NULL DEFAULT 'TODO'
                          CHECK (status IN ('TODO', 'DONE')),
    created_at    TEXT    NOT NULL,
    completed_at  TEXT
);

CREATE TABLE IF NOT EXISTS focus_sessions (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    task_id     INTEGER,
    started_at  TEXT    NOT NULL,
    ended_at    TEXT    NOT NULL,
    minutes     INTEGER NOT NULL CHECK (minutes > 0),
    mode        TEXT    NOT NULL DEFAULT 'FOCUS'
                        CHECK (mode IN ('FOCUS', 'BREAK')),
    FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS idx_tasks_status ON tasks(status);
CREATE INDEX IF NOT EXISTS idx_tasks_due_date ON tasks(due_date);
CREATE INDEX IF NOT EXISTS idx_sessions_started_at ON focus_sessions(started_at);
