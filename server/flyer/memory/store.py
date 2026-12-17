from __future__ import annotations

import sqlite3
import time
from pathlib import Path
from typing import Any


class ConversationMemory:
    def __init__(self, database_path: str | Path) -> None:
        self.database_path = Path(database_path)
        self.database_path.parent.mkdir(parents=True, exist_ok=True)
        self._initialize()

    def _connect(self) -> sqlite3.Connection:
        connection = sqlite3.connect(self.database_path)
        connection.row_factory = sqlite3.Row
        return connection

    def _initialize(self) -> None:
        with self._connect() as connection:
            connection.execute(
                """
                CREATE TABLE IF NOT EXISTS messages (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    conversation_id TEXT NOT NULL,
                    role TEXT NOT NULL CHECK(role IN ('user', 'assistant', 'system')),
                    content TEXT NOT NULL,
                    created_at REAL NOT NULL
                )
                """
            )
            connection.execute(
                "CREATE INDEX IF NOT EXISTS idx_messages_conversation ON messages(conversation_id, id)"
            )

    def add(self, conversation_id: str, role: str, content: str) -> int:
        if role not in {"user", "assistant", "system"}:
            raise ValueError("unsupported message role")
        if not conversation_id.strip():
            raise ValueError("conversation_id cannot be empty")
        if len(content) > 100_000:
            raise ValueError("message exceeds storage limit")
        with self._connect() as connection:
            cursor = connection.execute(
                "INSERT INTO messages(conversation_id, role, content, created_at) VALUES (?, ?, ?, ?)",
                (conversation_id, role, content, time.time()),
            )
            return int(cursor.lastrowid)

    def recent(self, conversation_id: str, limit: int = 40) -> list[dict[str, Any]]:
        bounded_limit = max(1, min(limit, 200))
        with self._connect() as connection:
            rows = connection.execute(
                """
                SELECT role, content, created_at FROM messages
                WHERE conversation_id = ? ORDER BY id DESC LIMIT ?
                """,
                (conversation_id, bounded_limit),
            ).fetchall()
        return [dict(row) for row in reversed(rows)]

    def delete_conversation(self, conversation_id: str) -> int:
        with self._connect() as connection:
            cursor = connection.execute(
                "DELETE FROM messages WHERE conversation_id = ?", (conversation_id,)
            )
            return int(cursor.rowcount)
