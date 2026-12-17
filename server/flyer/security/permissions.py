from __future__ import annotations

import hashlib
import secrets
import sqlite3
import time
from pathlib import Path


class PermissionDenied(PermissionError):
    pass


class PermissionManager:
    """Persistent, scoped, expiring grants created only after explicit approval."""

    def __init__(self, database_path: str | Path) -> None:
        self.database_path = Path(database_path)
        self.database_path.parent.mkdir(parents=True, exist_ok=True)
        with self._connect() as connection:
            connection.execute(
                """
                CREATE TABLE IF NOT EXISTS grants (
                    scope TEXT PRIMARY KEY,
                    token_hash TEXT NOT NULL,
                    expires_at REAL NOT NULL,
                    created_at REAL NOT NULL
                )
                """
            )

    def _connect(self) -> sqlite3.Connection:
        return sqlite3.connect(self.database_path)

    def grant(self, scope: str, *, user_confirmed: bool, ttl_seconds: int = 900) -> str:
        if not user_confirmed:
            raise PermissionDenied("explicit user confirmation is required")
        normalized_scope = scope.strip()
        if not normalized_scope or len(normalized_scope) > 160:
            raise ValueError("scope must contain 1 to 160 characters")
        if ttl_seconds < 1 or ttl_seconds > 86_400:
            raise ValueError("ttl_seconds must be between 1 and 86400")
        token = secrets.token_urlsafe(32)
        token_hash = hashlib.sha256(token.encode("utf-8")).hexdigest()
        now = time.time()
        with self._connect() as connection:
            connection.execute(
                """
                INSERT INTO grants(scope, token_hash, expires_at, created_at)
                VALUES (?, ?, ?, ?)
                ON CONFLICT(scope) DO UPDATE SET
                    token_hash=excluded.token_hash,
                    expires_at=excluded.expires_at,
                    created_at=excluded.created_at
                """,
                (normalized_scope, token_hash, now + ttl_seconds, now),
            )
        return token

    def require(self, scope: str, token: str) -> None:
        token_hash = hashlib.sha256(token.encode("utf-8")).hexdigest()
        with self._connect() as connection:
            row = connection.execute(
                "SELECT token_hash, expires_at FROM grants WHERE scope = ?", (scope,)
            ).fetchone()
        if row is None or row[1] <= time.time() or not secrets.compare_digest(row[0], token_hash):
            raise PermissionDenied(f"permission missing, expired, or invalid for scope: {scope}")

    def revoke(self, scope: str) -> None:
        with self._connect() as connection:
            connection.execute("DELETE FROM grants WHERE scope = ?", (scope,))
