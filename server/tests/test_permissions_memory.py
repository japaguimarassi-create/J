import pytest

from flyer.memory.store import ConversationMemory
from flyer.security.permissions import PermissionDenied, PermissionManager


def test_memory_round_trip_and_delete(tmp_path):
    memory = ConversationMemory(tmp_path / "memory.db")
    memory.add("chat-1", "user", "hello")
    memory.add("chat-1", "assistant", "hi")
    assert [item["role"] for item in memory.recent("chat-1")] == ["user", "assistant"]
    assert memory.delete_conversation("chat-1") == 2
    assert memory.recent("chat-1") == []


def test_permissions_require_explicit_confirmation(tmp_path):
    manager = PermissionManager(tmp_path / "permissions.db")
    with pytest.raises(PermissionDenied):
        manager.grant("device.control", user_confirmed=False)
    token = manager.grant("device.control", user_confirmed=True, ttl_seconds=60)
    manager.require("device.control", token)
    manager.revoke("device.control")
    with pytest.raises(PermissionDenied):
        manager.require("device.control", token)
