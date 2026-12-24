extends SceneTree

func _initialize() -> void:
	call_deferred("_run")

func _run() -> void:
	var packed := load("res://scenes/main.tscn") as PackedScene
	if packed == null:
		push_error("Main scene could not be loaded.")
		quit(1)
		return
	var game := packed.instantiate()
	root.add_child(game)
	await process_frame
	var player = game.get_node_or_null("Player")
	var horse = game.get_node_or_null("ChestnutHorse")
	var terrain = game.get_node_or_null("ProceduralLowPolyTerrain")
	var hud = game.get_node_or_null("MobileHUD")
	var townsperson = game.get_node_or_null("Townsperson")
	var deer = game.get_node_or_null("Deer")
	var rabbit = game.get_node_or_null("Rabbit")
	if player == null or horse == null or terrain == null or hud == null or townsperson == null or deer == null or rabbit == null:
		push_error("Smoke test failed: one or more required prototype nodes are missing.")
		quit(1)
		return
	if not player.has_method("mount_horse") or not player.has_method("dismount_horse"):
		push_error("Smoke test failed: mount controller methods are missing.")
		quit(1)
		return
	horse.global_position = player.global_position + Vector3(2.0, 0.0, 0.0)
	if not player.mount_horse(horse):
		push_error("Smoke test failed: player could not mount a nearby horse.")
		quit(1)
		return
	if not player.mounted:
		push_error("Smoke test failed: mounted state did not activate.")
		quit(1)
		return
	if not player.dismount_horse():
		push_error("Smoke test failed: player could not dismount.")
		quit(1)
		return
	print("CINZAS_SMOKE_TEST_OK: scene, terrain, player, horse, HUD and mount cycle.")
	quit(0)
