extends SceneTree

func _initialize() -> void:
	call_deferred("_run")

func _fail(message: String) -> void:
	push_error("CINZAS_TEST_FAILURE: " + message)
	quit(1)

func _run() -> void:
	var packed := load("res://scenes/main.tscn") as PackedScene
	if packed == null:
		_fail("Main scene could not be loaded.")
		return
	var game := packed.instantiate()
	root.add_child(game)
	await process_frame
	var player: Variant = game.get_node_or_null("Player")
	var horse: Node3D = game.get_node_or_null("ChestnutHorse")
	var terrain: Node3D = game.get_node_or_null("ProceduralLowPolyTerrain")
	var hud: Node = game.get_node_or_null("MobileHUD")
	var sheriff: Node3D = game.get_node_or_null("SheriffElias")
	var merchant: Node3D = game.get_node_or_null("Merchant")
	var prospector: Node3D = game.get_node_or_null("ProspectorTomas")
	var station_agent: Node3D = game.get_node_or_null("StationAgent")
	var deer: Node = game.get_node_or_null("Deer")
	var rabbit: Node = game.get_node_or_null("Rabbit")
	var inventory: Variant = game.get_node_or_null("InventorySystem")
	var quests: Variant = game.get_node_or_null("QuestSystem")
	var save_system: Variant = game.get_node_or_null("SaveSystem")
	var weather: Variant = game.get_node_or_null("WeatherSystem")
	if player == null or horse == null or terrain == null or hud == null:
		_fail("Core player, horse, terrain or HUD node is missing.")
		return
	if sheriff == null or merchant == null or prospector == null or station_agent == null or deer == null or rabbit == null:
		_fail("One or more story NPCs are missing.")
		return
	if inventory == null or quests == null or save_system == null or weather == null:
		_fail("A gameplay manager is missing.")
		return
	if not player.has_method("mount_horse") or not player.has_method("dismount_horse"):
		_fail("Mount controller methods are missing.")
		return
	horse.global_position = player.global_position + Vector3(2.0, 0.0, 0.0)
	if not player.mount_horse(horse) or not player.mounted:
		_fail("Mounting the horse failed.")
		return
	if not player.dismount_horse() or player.mounted:
		_fail("Dismounting the horse failed.")
		return
	var far_horse_position: Vector3 = player.global_position + Vector3(20.0, 0.0, 0.0)
	horse.global_position = far_horse_position
	var distance_before_call: float = Vector2(horse.global_position.x - player.global_position.x, horse.global_position.z - player.global_position.z).length()
	game.call("_toggle_horse_follow")
	game.call("_update_horse_follow", 1.0)
	var distance_after_call: float = Vector2(horse.global_position.x - player.global_position.x, horse.global_position.z - player.global_position.z).length()
	if distance_after_call >= distance_before_call:
		_fail("Horse whistle did not move the horse toward the player.")
		return
	player.global_position = deer.global_position + Vector3(0.5, 0.0, 0.0)
	deer.call("_process", 0.016)
	if str(deer.get("state")) != "FLEE":
		_fail("Wildlife did not flee when the player approached.")
		return
	if not inventory.add_item("herb", 2) or inventory.count("herb") != 2:
		_fail("Inventory item addition failed.")
		return
	if not inventory.sell_item("herb", 3, 1) or inventory.count("herb") != 1:
		_fail("Merchant sale transaction failed.")
		return
	quests.handle_interaction("sheriff", inventory)
	if quests.active_id != "collect_supplies":
		_fail("The first story objective did not advance.")
		return
	quests.handle_interaction("crate_1", inventory)
	quests.handle_interaction("crate_2", inventory)
	quests.handle_interaction("crate_3", inventory)
	if quests.active_id != "deliver_supplies" or inventory.count("supply") != 3:
		_fail("Supply collection objective did not advance.")
		return
	quests.handle_interaction("prospector", inventory)
	if quests.active_id != "the_last_letter" or inventory.count("supply") != 0:
		_fail("Supply delivery objective did not advance.")
		return
	quests.handle_interaction("station_agent", inventory)
	if not quests.story_complete or not quests.active_id.is_empty():
		_fail("The story finale did not complete.")
		return
	weather.set_weather("Neblina")
	if weather.weather_name != "Neblina":
		_fail("Weather transition failed.")
		return
	var save_payload: Dictionary = {"smoke_test_marker": "cinzas-ok", "money": inventory.money}
	if not save_system.save_game(save_payload):
		_fail("Save system could not write a save file.")
		return
	var restored: Dictionary = save_system.load_game()
	if str(restored.get("smoke_test_marker", "")) != "cinzas-ok":
		_fail("Save system did not restore the saved payload.")
		return
	var interactables: Array[Node] = game.get_tree().get_nodes_in_group("interactable")
	if interactables.size() < 11:
		_fail("Expected NPCs, crates, herbs and campfire interaction targets.")
		return
	print("CINZAS_FULL_SMOKE_TEST_OK: world, NPCs, wildlife flee behavior, mount, horse whistle/follow, inventory, shop, full story, weather and persistence.")
	quit(0)
