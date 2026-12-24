extends Node

const SAVE_VERSION: int = 1
const SAVE_PATH: String = "user://cinzas_save.json"
const TEMP_PATH: String = "user://cinzas_save.tmp"
const BACKUP_PATH: String = "user://cinzas_save.bak"

func has_save() -> bool:
	return FileAccess.file_exists(SAVE_PATH) or FileAccess.file_exists(BACKUP_PATH)

func save_game(data: Dictionary) -> bool:
	var payload: Dictionary = data.duplicate(true)
	payload["save_version"] = SAVE_VERSION
	payload["saved_at_unix"] = int(Time.get_unix_time_from_system())
	var file := FileAccess.open(TEMP_PATH, FileAccess.WRITE)
	if file == null:
		push_error("Unable to open temporary save file: %s" % error_string(FileAccess.get_open_error()))
		return false
	file.store_string(JSON.stringify(payload))
	file.flush()
	file.close()
	var temp_absolute: String = ProjectSettings.globalize_path(TEMP_PATH)
	var final_absolute: String = ProjectSettings.globalize_path(SAVE_PATH)
	var backup_absolute: String = ProjectSettings.globalize_path(BACKUP_PATH)
	if FileAccess.file_exists(SAVE_PATH):
		if FileAccess.file_exists(BACKUP_PATH):
			DirAccess.remove_absolute(backup_absolute)
		var backup_error: Error = DirAccess.copy_absolute(final_absolute, backup_absolute)
		if backup_error != OK:
			push_warning("Could not create save backup: %s" % error_string(backup_error))
	if FileAccess.file_exists(SAVE_PATH):
		DirAccess.remove_absolute(final_absolute)
	var rename_error: Error = DirAccess.rename_absolute(temp_absolute, final_absolute)
	if rename_error != OK:
		push_error("Unable to finalize save file: %s" % error_string(rename_error))
		return false
	return true

func load_game() -> Dictionary:
	var primary: Dictionary = _read_dictionary(SAVE_PATH)
	if not primary.is_empty():
		return primary
	var backup: Dictionary = _read_dictionary(BACKUP_PATH)
	if not backup.is_empty():
		push_warning("Primary save invalid; restored backup data.")
		return backup
	return {}

func _read_dictionary(path: String) -> Dictionary:
	if not FileAccess.file_exists(path):
		return {}
	var file := FileAccess.open(path, FileAccess.READ)
	if file == null:
		return {}
	var raw: String = file.get_as_text()
	file.close()
	var parsed: Variant = JSON.parse_string(raw)
	if not parsed is Dictionary:
		return {}
	var result: Dictionary = parsed
	var version: int = int(result.get("save_version", 0))
	if version < 1 or version > SAVE_VERSION:
		return {}
	return result
