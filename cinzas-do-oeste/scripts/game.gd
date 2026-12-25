extends Node3D

const PlayerController = preload("res://scripts/player_controller.gd")
const AmbientActor = preload("res://scripts/ambient_actor.gd")
const InventorySystem = preload("res://scripts/inventory_system.gd")
const QuestSystem = preload("res://scripts/quest_system.gd")
const SaveSystem = preload("res://scripts/save_system.gd")
const WeatherSystem = preload("res://scripts/weather_system.gd")
const MinimapController = preload("res://scripts/minimap.gd")

var player: Variant
var camera: Camera3D
var horse_visual: Node3D
var status_label: Label
var hint_label: Label
var mount_button: Button
var world_clock := 8.0
var terrain_noise := FastNoiseLite.new()
var random := RandomNumberGenerator.new()
var sun: DirectionalLight3D
var horse_legs: Array[MeshInstance3D] = []
var horse_following: bool = false
var horse_call_button: Button
var game_environment: Environment
var inventory: Variant
var quests: Variant
var save_system: Variant
var weather_system: Variant
var quest_title_label: Label
var quest_objective_label: Label
var weather_label: Label
var stamina_bar: ProgressBar
var interact_button: Button
var modal_panel: PanelContainer
var modal_title: Label
var modal_body: Label
var modal_buttons: VBoxContainer
var consumed_interactables: Array[String] = []
var rain_emitter: CPUParticles3D
var minimap: Control
var graphics_level: String = "Média"
var rain_effects_enabled: bool = true
var settings_return_to_title: bool = false
var world_day: int = 1

func _ready() -> void:
	_setup_input_map()
	random.seed = 8042026
	terrain_noise.seed = 8042026
	terrain_noise.frequency = 0.018
	terrain_noise.fractal_octaves = 3
	_create_environment()
	_create_game_systems()
	_create_terrain()
	_create_river()
	_create_bridge()
	_create_horizon()
	_create_town()
	_create_nature()
	_create_player()
	_create_horse()
	_create_ambient_actors()
	_create_world_interactables()
	_create_ui()
	_refresh_ui()
	_open_title_menu()

func _process(delta: float) -> void:
	var previous_clock: float = world_clock
	world_clock = fposmod(world_clock + delta * 0.035, 24.0)
	if world_clock < previous_clock:
		world_day += 1
	_update_sun()
	if Input.is_action_just_pressed("whistle") and not modal_panel_is_open():
		_toggle_horse_follow()
	_update_horse_follow(delta)
	if is_instance_valid(rain_emitter) and is_instance_valid(player):
		rain_emitter.global_position = player.global_position + Vector3(0.0, 8.0, 0.0)
	if Input.is_action_just_pressed("interact") and not modal_panel_is_open():
		_interact_nearest()
	var horse_is_moving: bool = is_instance_valid(player) and player.mounted and Vector2(player.velocity.x, player.velocity.z).length() > 0.25
	for i in range(horse_legs.size()):
		var leg_target := sin(world_clock * 5.0 + float(i) * PI) * 0.30 if horse_is_moving else 0.0
		horse_legs[i].rotation.x = move_toward(horse_legs[i].rotation.x, leg_target, delta * 2.5)
	if is_instance_valid(player) and is_instance_valid(camera):
		var distance := 6.8
		var pitch: float = player.camera_pitch
		var horizontal := cos(pitch) * distance
		var offset := Vector3(sin(player.camera_yaw) * horizontal, 2.5 + sin(pitch) * distance, cos(player.camera_yaw) * horizontal)
		var desired: Vector3 = player.global_position + offset
		camera.global_position = camera.global_position.lerp(desired, min(1.0, delta * 7.0))
		camera.look_at(player.global_position + Vector3(0.0, 1.1 if not player.mounted else 1.7, 0.0), Vector3.UP)
		_update_hud()

func _setup_input_map() -> void:
	_add_key_action("move_forward", KEY_W)
	_add_key_action("move_back", KEY_S)
	_add_key_action("move_left", KEY_A)
	_add_key_action("move_right", KEY_D)
	_add_key_action("sprint", KEY_SHIFT)
	_add_key_action("jump", KEY_SPACE)
	_add_key_action("interact", KEY_E)
	_add_key_action("whistle", KEY_F)

func _add_key_action(action_name: String, keycode: int) -> void:
	if not InputMap.has_action(action_name):
		InputMap.add_action(action_name)
	var event := InputEventKey.new()
	event.physical_keycode = keycode
	var already_bound := false
	for existing in InputMap.action_get_events(action_name):
		if existing is InputEventKey and existing.physical_keycode == keycode:
			already_bound = true
	if not already_bound:
		InputMap.action_add_event(action_name, event)

func _create_environment() -> void:
	var world := WorldEnvironment.new()
	var environment := Environment.new()
	environment.background_mode = Environment.BG_SKY
	var sky := Sky.new()
	var sky_material := ProceduralSkyMaterial.new()
	sky_material.sky_top_color = Color(0.20, 0.35, 0.53)
	sky_material.sky_horizon_color = Color(0.83, 0.66, 0.46)
	sky_material.ground_bottom_color = Color(0.24, 0.19, 0.14)
	sky_material.ground_horizon_color = Color(0.72, 0.53, 0.34)
	sky.sky_material = sky_material
	environment.sky = sky
	environment.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	environment.ambient_light_color = Color(0.52, 0.48, 0.40)
	environment.ambient_light_energy = 0.72
	environment.tonemap_mode = Environment.TONE_MAPPER_FILMIC
	game_environment = environment
	world.environment = environment
	add_child(world)
	sun = DirectionalLight3D.new()
	sun.rotation_degrees = Vector3(-35.0, -28.0, 0.0)
	sun.light_color = Color(1.0, 0.79, 0.57)
	sun.light_energy = 1.15
	sun.shadow_enabled = true
	sun.directional_shadow_max_distance = 42.0
	add_child(sun)

func _update_sun() -> void:
	var phase := (world_clock - 6.0) / 12.0 * PI
	sun.rotation_degrees.x = -sin(phase) * 58.0 - 8.0
	sun.light_energy = clamp(0.22 + max(0.0, sin(phase)) * 1.05, 0.18, 1.25)

func _create_terrain() -> void:
	var surface := SurfaceTool.new()
	surface.begin(Mesh.PRIMITIVE_TRIANGLES)
	var divisions := 72
	var extent := 90.0
	var step := extent * 2.0 / float(divisions)
	for z in range(divisions):
		for x in range(divisions):
			var x0 := -extent + float(x) * step
			var z0 := -extent + float(z) * step
			var p00 := Vector3(x0, _height_at(x0, z0), z0)
			var p10 := Vector3(x0 + step, _height_at(x0 + step, z0), z0)
			var p01 := Vector3(x0, _height_at(x0, z0 + step), z0 + step)
			var p11 := Vector3(x0 + step, _height_at(x0 + step, z0 + step), z0 + step)
			_add_terrain_vertex(surface, p00)
			_add_terrain_vertex(surface, p01)
			_add_terrain_vertex(surface, p10)
			_add_terrain_vertex(surface, p10)
			_add_terrain_vertex(surface, p01)
			_add_terrain_vertex(surface, p11)
	surface.generate_normals()
	var mesh := surface.commit()
	var material := StandardMaterial3D.new()
	material.vertex_color_use_as_albedo = true
	material.roughness = 1.0
	mesh.surface_set_material(0, material)
	var ground := MeshInstance3D.new()
	ground.name = "ProceduralLowPolyTerrain"
	ground.mesh = mesh
	add_child(ground)
	var ground_shape := StaticBody3D.new()
	var collision := CollisionShape3D.new()
	var shape := ConcavePolygonShape3D.new()
	shape.set_faces(mesh.get_faces())
	collision.shape = shape
	ground_shape.add_child(collision)
	add_child(ground_shape)

func _add_terrain_vertex(surface: SurfaceTool, point: Vector3) -> void:
	var shade: float = clampf(0.78 + point.y * 0.012 + terrain_noise.get_noise_2d(point.x * 2.1, point.z * 2.1) * 0.14, 0.55, 1.0)
	surface.set_color(Color(0.66 * shade, 0.48 * shade, 0.30 * shade, 1.0))
	surface.add_vertex(point)

func _height_at(x: float, z: float) -> float:
	return terrain_noise.get_noise_2d(x, z) * 2.4 + terrain_noise.get_noise_2d(x * 0.28 + 17.0, z * 0.28 - 9.0) * 2.8

func _create_river() -> void:
	var surface := SurfaceTool.new()
	surface.begin(Mesh.PRIMITIVE_TRIANGLES)
	var segments: int = 64
	for i in range(segments):
		var t0: float = float(i) / float(segments)
		var t1: float = float(i + 1) / float(segments)
		var z0: float = -80.0 + t0 * 160.0
		var z1: float = -80.0 + t1 * 160.0
		var x0: float = 38.0 + sin(t0 * TAU * 1.6) * 4.2
		var x1: float = 38.0 + sin(t1 * TAU * 1.6) * 4.2
		var width0: float = 2.0 + sin(t0 * TAU * 2.2) * 0.35
		var width1: float = 2.0 + sin(t1 * TAU * 2.2) * 0.35
		var a := Vector3(x0 - width0, _height_at(x0 - width0, z0) + 0.10, z0)
		var b := Vector3(x0 + width0, _height_at(x0 + width0, z0) + 0.10, z0)
		var c0 := Vector3(x1 - width1, _height_at(x1 - width1, z1) + 0.10, z1)
		var d := Vector3(x1 + width1, _height_at(x1 + width1, z1) + 0.10, z1)
		surface.add_vertex(a)
		surface.add_vertex(c0)
		surface.add_vertex(b)
		surface.add_vertex(b)
		surface.add_vertex(c0)
		surface.add_vertex(d)
	surface.generate_normals()
	var river_mesh := surface.commit()
	var river_material := StandardMaterial3D.new()
	river_material.albedo_color = Color(0.12, 0.31, 0.39, 0.86)
	river_material.transparency = BaseMaterial3D.TRANSPARENCY_ALPHA
	river_material.roughness = 0.22
	river_material.cull_mode = BaseMaterial3D.CULL_DISABLED
	river_mesh.surface_set_material(0, river_material)
	var river := MeshInstance3D.new()
	river.name = "RiverSurface"
	river.mesh = river_mesh
	add_child(river)

func _create_bridge() -> void:
	var bridge_x: float = 38.0 + sin((60.0 / 160.0) * TAU * 1.6) * 4.2
	var bridge_z: float = -20.0
	var deck_y: float = _height_at(bridge_x, bridge_z) + 0.48
	var deck := _add_box(Vector3(bridge_x, deck_y, bridge_z), Vector3(10.0, 0.35, 4.4), Color(0.36, 0.23, 0.13))
	deck.name = "BridgeDeck"
	for side in [-1.0, 1.0]:
		_add_box(Vector3(bridge_x, deck_y + 0.72, bridge_z + side * 1.92), Vector3(10.0, 0.16, 0.18), Color(0.22, 0.14, 0.08))
		for i in range(6):
			var post_x: float = bridge_x - 4.5 + float(i) * 1.8
			_add_box(Vector3(post_x, deck_y + 0.38, bridge_z + side * 1.92), Vector3(0.18, 0.82, 0.18), Color(0.24, 0.15, 0.08))
	for i in range(9):
		var plank_x: float = bridge_x - 4.4 + float(i) * 1.1
		_add_box(Vector3(plank_x, deck_y + 0.20, bridge_z), Vector3(0.07, 0.035, 4.1), Color(0.58, 0.39, 0.22))

func _create_horizon() -> void:
	var mountain_material := _material(Color(0.43, 0.34, 0.27))
	var far_material := _material(Color(0.53, 0.43, 0.34))
	for i in range(12):
		var angle := TAU * float(i) / 12.0
		var radius := 82.0 + random.randf_range(-4.0, 5.0)
		var height := random.randf_range(16.0, 27.0)
		var mountain := MeshInstance3D.new()
		var mesh := CylinderMesh.new()
		mesh.top_radius = random.randf_range(0.4, 2.0)
		mesh.bottom_radius = random.randf_range(12.0, 18.0)
		mesh.height = height
		mesh.radial_segments = random.randi_range(5, 8)
		mountain.mesh = mesh
		mountain.position = Vector3(cos(angle) * radius, height * 0.36 - 3.0, sin(angle) * radius)
		mountain.rotation.y = random.randf_range(0.0, TAU)
		mountain.material_override = mountain_material if i % 2 == 0 else far_material
		add_child(mountain)

func _create_town() -> void:
	_add_box(Vector3(-8.0, _height_at(-8.0, -15.0) + 1.4, -15.0), Vector3(5.5, 2.8, 4.2), Color(0.43, 0.26, 0.14))
	_add_roof(Vector3(-8.0, _height_at(-8.0, -15.0) + 3.0, -15.0), Vector3(6.0, 0.35, 4.8), Color(0.15, 0.11, 0.08))
	_add_box(Vector3(0.0, _height_at(0.0, -17.0) + 1.45, -17.0), Vector3(6.0, 2.9, 4.5), Color(0.49, 0.34, 0.21))
	_add_roof(Vector3(0.0, _height_at(0.0, -17.0) + 3.1, -17.0), Vector3(6.5, 0.35, 5.1), Color(0.18, 0.13, 0.09))
	_add_box(Vector3(9.0, _height_at(9.0, -13.0) + 1.35, -13.0), Vector3(5.0, 2.7, 4.0), Color(0.38, 0.24, 0.15))
	_add_roof(Vector3(9.0, _height_at(9.0, -13.0) + 2.95, -13.0), Vector3(5.5, 0.32, 4.6), Color(0.12, 0.10, 0.08))
	_add_box(Vector3(-8.0, _height_at(-8.0, -12.8) + 1.25, -12.8), Vector3(1.2, 0.55, 0.08), Color(0.75, 0.61, 0.37))
	_add_box(Vector3(-6.1, _height_at(-6.1, -12.8) + 1.55, -12.8), Vector3(0.85, 0.8, 0.08), Color(0.13, 0.12, 0.10))
	_add_box(Vector3(1.8, _height_at(1.8, -14.7) + 1.55, -14.7), Vector3(0.85, 0.8, 0.08), Color(0.13, 0.12, 0.10))
	_add_box(Vector3(0.0, _height_at(0.0, -14.7) + 1.2, -14.7), Vector3(1.0, 0.5, 0.08), Color(0.76, 0.62, 0.38))
	_add_road(Vector3(0.0, _height_at(0.0, -23.0) + 0.05, -23.0), Vector3(35.0, 0.08, 3.2), Color(0.35, 0.26, 0.18))
	_add_box(Vector3(-12.0, _height_at(-12.0, -18.0) + 0.55, -18.0), Vector3(0.25, 1.1, 0.25), Color(0.20, 0.14, 0.09))
	_add_box(Vector3(15.0, _height_at(15.0, -25.0) + 1.5, -25.0), Vector3(7.0, 3.0, 5.0), Color(0.42, 0.31, 0.20))
	_add_roof(Vector3(15.0, _height_at(15.0, -25.0) + 3.15, -25.0), Vector3(7.5, 0.35, 5.5), Color(0.16, 0.12, 0.09))
	_add_box(Vector3(19.0, _height_at(19.0, -22.0) + 1.2, -22.0), Vector3(5.0, 2.4, 3.8), Color(0.35, 0.24, 0.16))
	_add_roof(Vector3(19.0, _height_at(19.0, -22.0) + 2.55, -22.0), Vector3(5.5, 0.3, 4.2), Color(0.12, 0.09, 0.07))
	_add_road(Vector3(12.0, _height_at(12.0, -20.0) + 0.07, -20.0), Vector3(34.0, 0.08, 3.0), Color(0.32, 0.24, 0.17))

func _add_box(at: Vector3, size: Vector3, color: Color) -> MeshInstance3D:
	var mesh := BoxMesh.new()
	mesh.size = size
	var instance := MeshInstance3D.new()
	instance.mesh = mesh
	instance.position = at
	instance.material_override = _material(color)
	add_child(instance)
	var static_body := StaticBody3D.new()
	static_body.position = at
	var collision := CollisionShape3D.new()
	var collision_shape := BoxShape3D.new()
	collision_shape.size = size
	collision.shape = collision_shape
	static_body.add_child(collision)
	add_child(static_body)
	return instance

func _add_roof(at: Vector3, size: Vector3, color: Color) -> void:
	var roof := _add_box(at, size, color)
	roof.rotation.z = 0.02

func _add_road(at: Vector3, size: Vector3, color: Color) -> void:
	var mesh := BoxMesh.new()
	mesh.size = size
	var road := MeshInstance3D.new()
	road.mesh = mesh
	road.position = at
	road.material_override = _material(color)
	add_child(road)

func _create_nature() -> void:
	for i in range(34):
		var x := random.randf_range(-65.0, 65.0)
		var z := random.randf_range(-62.0, 62.0)
		if Vector2(x, z + 15.0).length() < 17.0:
			continue
		if random.randf() < 0.58:
			_create_tree(Vector3(x, _height_at(x, z), z), random.randf_range(0.75, 1.35))
		else:
			_create_rock(Vector3(x, _height_at(x, z), z), random.randf_range(0.65, 1.5))
	for i in range(9):
		var x := random.randf_range(-18.0, 18.0)
		var z := random.randf_range(-8.0, 25.0)
		_create_rock(Vector3(x, _height_at(x, z), z), random.randf_range(0.45, 0.9))

func _create_tree(at: Vector3, scale_value: float) -> void:
	var tree := Node3D.new()
	tree.position = at
	tree.scale = Vector3.ONE * scale_value
	add_child(tree)
	var trunk := CylinderMesh.new()
	trunk.top_radius = 0.11
	trunk.bottom_radius = 0.20
	trunk.height = 2.4
	trunk.radial_segments = 5
	_add_mesh(tree, trunk, Vector3(0.0, 1.2, 0.0), _material(Color(0.28, 0.18, 0.11)))
	var crown := CylinderMesh.new()
	crown.top_radius = 0.08
	crown.bottom_radius = 1.05
	crown.height = 2.5
	crown.radial_segments = 6
	_add_mesh(tree, crown, Vector3(0.0, 3.0, 0.0), _material(Color(0.25, 0.31, 0.18)))

func _create_rock(at: Vector3, scale_value: float) -> void:
	var mesh := SphereMesh.new()
	mesh.radius = 0.8
	mesh.height = 1.1
	mesh.radial_segments = 6
	mesh.rings = 3
	var rock := MeshInstance3D.new()
	rock.mesh = mesh
	rock.position = at + Vector3(0.0, 0.35 * scale_value, 0.0)
	rock.scale = Vector3(scale_value * 1.3, scale_value * 0.75, scale_value)
	rock.material_override = _material(Color(0.40, 0.35, 0.29))
	add_child(rock)

func _create_player() -> void:
	player = PlayerController.new()
	player.name = "Player"
	player.position = Vector3(0.0, _height_at(0.0, 3.0) + 0.2, 3.0)
	add_child(player)
	camera = Camera3D.new()
	camera.name = "FollowCamera"
	camera.current = true
	camera.fov = 72.0
	camera.position = player.position + Vector3(0.0, 3.0, 7.0)
	add_child(camera)
	camera.look_at(player.global_position + Vector3(0.0, 1.0, 0.0), Vector3.UP)

func _create_horse() -> void:
	horse_visual = Node3D.new()
	horse_visual.name = "ChestnutHorse"
	horse_visual.position = Vector3(3.5, _height_at(3.5, 1.2), 1.2)
	add_child(horse_visual)
	var brown := _material(Color(0.34, 0.16, 0.08))
	var dark := _material(Color(0.12, 0.085, 0.06))
	var saddle := _material(Color(0.17, 0.10, 0.06))
	var body := BoxMesh.new()
	body.size = Vector3(0.78, 0.75, 1.45)
	_add_mesh(horse_visual, body, Vector3(0.0, 1.05, 0.0), brown)
	var neck := CapsuleMesh.new()
	neck.radius = 0.25
	neck.height = 1.0
	neck.radial_segments = 7
	var neck_instance := _add_mesh(horse_visual, neck, Vector3(0.0, 1.52, -0.66), brown)
	neck_instance.rotation.x = -0.48
	var head := BoxMesh.new()
	head.size = Vector3(0.34, 0.42, 0.48)
	_add_mesh(horse_visual, head, Vector3(0.0, 1.88, -1.02), brown)
	var saddle_mesh := BoxMesh.new()
	saddle_mesh.size = Vector3(0.88, 0.16, 0.72)
	_add_mesh(horse_visual, saddle_mesh, Vector3(0.0, 1.48, 0.08), saddle)
	for x in [-0.25, 0.25]:
		for z in [-0.48, 0.48]:
			var leg := CylinderMesh.new()
			leg.top_radius = 0.09
			leg.bottom_radius = 0.12
			leg.height = 0.92
			leg.radial_segments = 6
			var leg_instance := _add_mesh(horse_visual, leg, Vector3(x, 0.46, z), dark)
			horse_legs.append(leg_instance)
	var tail := CapsuleMesh.new()
	tail.radius = 0.10
	tail.height = 0.72
	tail.radial_segments = 6
	var tail_instance := _add_mesh(horse_visual, tail, Vector3(0.0, 0.86, 0.79), dark)
	tail_instance.rotation.x = -0.55

func _add_mesh(parent: Node3D, mesh: Mesh, at: Vector3, material: Material) -> MeshInstance3D:
	var instance := MeshInstance3D.new()
	instance.mesh = mesh
	instance.position = at
	instance.material_override = material
	parent.add_child(instance)
	return instance

func _material(color: Color) -> StandardMaterial3D:
	var material := StandardMaterial3D.new()
	material.albedo_color = color
	material.roughness = 1.0
	return material

func _create_ambient_actors() -> void:
	_spawn_ambient_actor("SheriffElias", "npc", Vector3(-4.5, _height_at(-4.5, -8.0), -8.0), 2.0, "sheriff", "Xerife Elias")
	_spawn_ambient_actor("Merchant", "npc", Vector3(4.0, _height_at(4.0, -12.0), -12.0), 1.8, "merchant", "Comerciante Rosa")
	_spawn_ambient_actor("ProspectorTomas", "npc", Vector3(25.0, _height_at(25.0, 11.0), 11.0), 3.0, "prospector", "Garimpeiro Tomás")
	_spawn_ambient_actor("StationAgent", "npc", Vector3(15.0, _height_at(15.0, -22.0), -22.0), 1.4, "station_agent", "Agente da estação")
	_spawn_ambient_actor("Deer", "deer", Vector3(14.0, _height_at(14.0, -7.0), -7.0), 8.0)
	_spawn_ambient_actor("Rabbit", "rabbit", Vector3(8.0, _height_at(8.0, -4.0), -4.0), 5.5)

func _spawn_ambient_actor(actor_name: String, kind: String, at: Vector3, radius: float, interaction_id: String = "", display_label: String = "") -> void:
	var actor: Node3D = AmbientActor.new()
	actor.name = actor_name
	actor.set("actor_kind", kind)
	actor.set("wander_radius", radius)
	actor.set("height_function", Callable(self, "_height_at"))
	if kind in ["deer", "rabbit"]:
		actor.set("player_reference", player)
	actor.position = at
	if not interaction_id.is_empty():
		actor.add_to_group("world_interactable")
		actor.add_to_group("interactable")
		actor.set_meta("interaction_id", interaction_id)
		actor.set_meta("interaction_label", display_label)
	add_child(actor)
	if not interaction_id.is_empty():
		_add_quest_marker(actor, 2.65)

func _create_world_interactables() -> void:
	_create_interactable_prop("SupplyCrate1", "crate_1", "Caixote de mantimentos", Vector3(17.0, _height_at(17.0, -4.0), -4.0), "crate")
	_create_interactable_prop("SupplyCrate2", "crate_2", "Caixote de mantimentos", Vector3(22.0, _height_at(22.0, 1.0), 1.0), "crate")
	_create_interactable_prop("SupplyCrate3", "crate_3", "Caixote de mantimentos", Vector3(19.0, _height_at(19.0, 8.0), 8.0), "crate")
	_create_interactable_prop("HerbPatch1", "herb_patch_1", "Ervas medicinais", Vector3(-20.0, _height_at(-20.0, 12.0), 12.0), "herb")
	_create_interactable_prop("HerbPatch2", "herb_patch_2", "Ervas medicinais", Vector3(32.0, _height_at(32.0, -18.0), -18.0), "herb")
	_create_interactable_prop("HerbPatch3", "herb_patch_3", "Ervas medicinais", Vector3(40.0, _height_at(40.0, 21.0), 21.0), "herb")
	_create_interactable_prop("Campfire", "campfire", "Fogueira", Vector3(-8.0, _height_at(-8.0, 18.0), 18.0), "campfire")

func _create_interactable_prop(node_name: String, interaction_id: String, display_label: String, at: Vector3, kind: String) -> void:
	var root := Node3D.new()
	root.name = node_name
	root.position = at
	root.add_to_group("world_interactable")
	root.add_to_group("interactable")
	root.set_meta("interaction_id", interaction_id)
	root.set_meta("interaction_label", display_label)
	add_child(root)
	_add_quest_marker(root, 1.65 if kind == "crate" else 1.05)
	if kind == "crate":
		var crate_mesh := BoxMesh.new()
		crate_mesh.size = Vector3(1.0, 0.8, 0.8)
		_add_mesh(root, crate_mesh, Vector3(0.0, 0.4, 0.0), _material(Color(0.43, 0.27, 0.13)))
		var slat_mesh := BoxMesh.new()
		slat_mesh.size = Vector3(1.04, 0.10, 0.06)
		for y in [0.18, 0.42, 0.66]:
			_add_mesh(root, slat_mesh, Vector3(0.0, y, -0.42), _material(Color(0.23, 0.14, 0.08)))
	elif kind == "herb":
		for i in range(5):
			var stem := CylinderMesh.new()
			stem.top_radius = 0.025
			stem.bottom_radius = 0.035
			stem.height = 0.55 + float(i % 3) * 0.12
			stem.radial_segments = 5
			_add_mesh(root, stem, Vector3(float(i - 2) * 0.12, stem.height * 0.5, 0.0), _material(Color(0.24, 0.39, 0.17)))
			var leaf := SphereMesh.new()
			leaf.radius = 0.13
			leaf.height = 0.09
			leaf.radial_segments = 6
			leaf.rings = 3
			_add_mesh(root, leaf, Vector3(float(i - 2) * 0.12 + 0.08, stem.height * 0.72, 0.0), _material(Color(0.38, 0.52, 0.20)))
	elif kind == "campfire":
		var log_mesh := CylinderMesh.new()
		log_mesh.top_radius = 0.11
		log_mesh.bottom_radius = 0.11
		log_mesh.height = 1.2
		var log_a := _add_mesh(root, log_mesh, Vector3(0.0, 0.12, 0.0), _material(Color(0.23, 0.13, 0.07)))
		log_a.rotation.z = PI * 0.5
		var log_b := _add_mesh(root, log_mesh, Vector3(0.0, 0.15, 0.0), _material(Color(0.29, 0.17, 0.08)))
		log_b.rotation.x = PI * 0.5
		var flame_mesh := SphereMesh.new()
		flame_mesh.radius = 0.26
		flame_mesh.height = 0.58
		flame_mesh.radial_segments = 6
		flame_mesh.rings = 3
		_add_mesh(root, flame_mesh, Vector3(0.0, 0.48, 0.0), _material(Color(0.92, 0.37, 0.08)))
		var light := OmniLight3D.new()
		light.position = Vector3(0.0, 1.0, 0.0)
		light.light_color = Color(1.0, 0.49, 0.18)
		light.light_energy = 0.75
		light.omni_range = 7.0
		root.add_child(light)

func _create_ui() -> void:
	var layer := CanvasLayer.new()
	layer.name = "MobileHUD"
	layer.process_mode = Node.PROCESS_MODE_ALWAYS
	add_child(layer)
	var overlay := Control.new()
	overlay.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	overlay.mouse_filter = Control.MOUSE_FILTER_PASS
	overlay.gui_input.connect(_on_overlay_input)
	layer.add_child(overlay)
	var title := Label.new()
	title.text = "CINZAS DO OESTE"
	title.position = Vector2(26.0, 18.0)
	title.add_theme_font_size_override("font_size", 25)
	title.add_theme_color_override("font_color", Color(0.97, 0.86, 0.68))
	overlay.add_child(title)
	status_label = Label.new()
	status_label.position = Vector2(28.0, 53.0)
	status_label.add_theme_font_size_override("font_size", 15)
	status_label.add_theme_color_override("font_color", Color(0.97, 0.91, 0.81))
	overlay.add_child(status_label)
	quest_title_label = Label.new()
	quest_title_label.position = Vector2(28.0, 82.0)
	quest_title_label.size = Vector2(490.0, 28.0)
	quest_title_label.add_theme_font_size_override("font_size", 17)
	quest_title_label.add_theme_color_override("font_color", Color(1.0, 0.84, 0.53))
	overlay.add_child(quest_title_label)
	quest_objective_label = Label.new()
	quest_objective_label.position = Vector2(28.0, 108.0)
	quest_objective_label.size = Vector2(490.0, 42.0)
	quest_objective_label.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	quest_objective_label.add_theme_font_size_override("font_size", 14)
	quest_objective_label.add_theme_color_override("font_color", Color(0.96, 0.91, 0.84))
	overlay.add_child(quest_objective_label)
	weather_label = Label.new()
	weather_label.position = Vector2(850.0, 22.0)
	weather_label.size = Vector2(300.0, 26.0)
	weather_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_RIGHT
	weather_label.add_theme_font_size_override("font_size", 15)
	weather_label.add_theme_color_override("font_color", Color(0.97, 0.91, 0.81))
	overlay.add_child(weather_label)
	minimap = MinimapController.new()
	minimap.name = "Minimap"
	minimap.position = Vector2(1072.0, 72.0)
	minimap.size = Vector2(160.0, 160.0)
	minimap.configure(player, quests)
	overlay.add_child(minimap)
	stamina_bar = ProgressBar.new()
	stamina_bar.position = Vector2(28.0, 152.0)
	stamina_bar.size = Vector2(190.0, 13.0)
	stamina_bar.max_value = 100.0
	stamina_bar.show_percentage = false
	overlay.add_child(stamina_bar)
	hint_label = Label.new()
	hint_label.position = Vector2(480.0, 650.0)
	hint_label.size = Vector2(400.0, 36.0)
	hint_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	hint_label.add_theme_font_size_override("font_size", 16)
	hint_label.add_theme_color_override("font_color", Color(1.0, 0.91, 0.72))
	overlay.add_child(hint_label)
	_add_touch_button(overlay, "▲", Vector2(92.0, 500.0), "move_forward", Vector2(58.0, 58.0))
	_add_touch_button(overlay, "◀", Vector2(28.0, 564.0), "move_left", Vector2(58.0, 58.0))
	_add_touch_button(overlay, "▶", Vector2(156.0, 564.0), "move_right", Vector2(58.0, 58.0))
	_add_touch_button(overlay, "▼", Vector2(92.0, 628.0), "move_back", Vector2(58.0, 58.0))
	_add_touch_button(overlay, "CORRER", Vector2(1080.0, 565.0), "sprint", Vector2(150.0, 58.0))
	var jump := Button.new()
	jump.text = "PULAR"
	jump.position = Vector2(1080.0, 630.0)
	jump.size = Vector2(150.0, 48.0)
	_style_button(jump)
	jump.button_down.connect(func(): Input.action_press("jump"))
	jump.button_up.connect(func(): Input.action_release("jump"))
	overlay.add_child(jump)
	mount_button = Button.new()
	mount_button.text = "MONTAR"
	mount_button.position = Vector2(1080.0, 500.0)
	mount_button.size = Vector2(150.0, 54.0)
	_style_button(mount_button)
	mount_button.pressed.connect(_toggle_mount)
	overlay.add_child(mount_button)
	interact_button = Button.new()
	interact_button.text = "INTERAGIR"
	interact_button.position = Vector2(890.0, 500.0)
	interact_button.size = Vector2(165.0, 54.0)
	interact_button.visible = false
	_style_button(interact_button)
	interact_button.pressed.connect(_interact_nearest)
	overlay.add_child(interact_button)
	horse_call_button = Button.new()
	horse_call_button.text = "CHAMAR CAVALO"
	horse_call_button.position = Vector2(890.0, 630.0)
	horse_call_button.size = Vector2(165.0, 48.0)
	_style_button(horse_call_button)
	horse_call_button.pressed.connect(_toggle_horse_follow)
	overlay.add_child(horse_call_button)
	var inventory_button := Button.new()
	inventory_button.text = "MOCHILA"
	inventory_button.position = Vector2(890.0, 565.0)
	inventory_button.size = Vector2(165.0, 54.0)
	_style_button(inventory_button)
	inventory_button.pressed.connect(_open_inventory)
	overlay.add_child(inventory_button)
	var pause_button := Button.new()
	pause_button.text = "MENU"
	pause_button.position = Vector2(1140.0, 20.0)
	pause_button.size = Vector2(90.0, 42.0)
	_style_button(pause_button)
	pause_button.pressed.connect(_open_pause_menu)
	overlay.add_child(pause_button)
	_build_modal(overlay)

func _build_modal(parent: Control) -> void:
	modal_panel = PanelContainer.new()
	modal_panel.position = Vector2(350.0, 115.0)
	modal_panel.size = Vector2(580.0, 490.0)
	modal_panel.visible = false
	modal_panel.z_index = 20
	var panel_style := StyleBoxFlat.new()
	panel_style.bg_color = Color(0.075, 0.055, 0.04, 0.97)
	panel_style.border_color = Color(0.62, 0.43, 0.24, 0.95)
	panel_style.set_border_width_all(2)
	panel_style.set_corner_radius_all(12)
	panel_style.set_content_margin_all(20)
	modal_panel.add_theme_stylebox_override("panel", panel_style)
	parent.add_child(modal_panel)
	var layout := VBoxContainer.new()
	layout.add_theme_constant_override("separation", 12)
	modal_panel.add_child(layout)
	modal_title = Label.new()
	modal_title.add_theme_font_size_override("font_size", 25)
	modal_title.add_theme_color_override("font_color", Color(0.96, 0.82, 0.59))
	layout.add_child(modal_title)
	modal_body = Label.new()
	modal_body.custom_minimum_size = Vector2(0.0, 115.0)
	modal_body.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	modal_body.add_theme_font_size_override("font_size", 17)
	modal_body.add_theme_color_override("font_color", Color(0.94, 0.89, 0.81))
	layout.add_child(modal_body)
	modal_buttons = VBoxContainer.new()
	modal_buttons.add_theme_constant_override("separation", 8)
	layout.add_child(modal_buttons)

func _add_touch_button(parent: Control, caption: String, at: Vector2, action_name: String, dimensions: Vector2) -> void:
	var button := Button.new()
	button.text = caption
	button.position = at
	button.size = dimensions
	_style_button(button)
	button.button_down.connect(_press_action.bind(action_name))
	button.button_up.connect(_release_action.bind(action_name))
	parent.add_child(button)

func _style_button(button: Button) -> void:
	button.focus_mode = Control.FOCUS_NONE
	button.add_theme_font_size_override("font_size", 17)
	button.add_theme_color_override("font_color", Color(0.98, 0.91, 0.79))
	button.add_theme_color_override("font_hover_color", Color.WHITE)
	var normal := StyleBoxFlat.new()
	normal.bg_color = Color(0.12, 0.09, 0.07, 0.78)
	normal.border_color = Color(0.66, 0.49, 0.29, 0.9)
	normal.set_border_width_all(2)
	normal.set_corner_radius_all(10)
	button.add_theme_stylebox_override("normal", normal)
	var pressed := normal.duplicate()
	pressed.bg_color = Color(0.34, 0.22, 0.12, 0.95)
	button.add_theme_stylebox_override("pressed", pressed)

func _press_action(action_name: String) -> void:
	Input.action_press(action_name)

func _release_action(action_name: String) -> void:
	Input.action_release(action_name)

func _on_overlay_input(event: InputEvent) -> void:
	if event is InputEventScreenDrag and event.position.x > 430.0:
		player.rotate_camera(event.relative)
	elif event is InputEventMouseMotion and Input.is_mouse_button_pressed(MOUSE_BUTTON_RIGHT):
		player.rotate_camera(event.relative)

func _toggle_horse_follow() -> void:
	if not is_instance_valid(player) or not is_instance_valid(horse_visual):
		return
	if player.mounted:
		hint_label.text = "Você já está montado."
		return
	horse_following = not horse_following
	horse_call_button.text = "PARAR CHAMADO" if horse_following else "CHAMAR CAVALO"
	hint_label.text = "Você chamou seu cavalo." if horse_following else "O cavalo parou de seguir o chamado."

func _update_horse_follow(delta: float) -> void:
	if not horse_following or player.mounted or not is_instance_valid(horse_visual):
		return
	var offset: Vector3 = player.global_position - horse_visual.global_position
	offset.y = 0.0
	var distance_to_player: float = offset.length()
	if distance_to_player <= 2.2:
		horse_following = false
		horse_call_button.text = "CHAMAR CAVALO"
		hint_label.text = "Seu cavalo chegou."
		return
	var direction: Vector3 = offset.normalized()
	var step: float = minf(distance_to_player - 1.8, 5.2 * delta)
	horse_visual.global_position.x += direction.x * step
	horse_visual.global_position.z += direction.z * step
	horse_visual.global_position.y = _height_at(horse_visual.global_position.x, horse_visual.global_position.z)
	horse_visual.rotation.y = lerp_angle(horse_visual.rotation.y, atan2(-direction.x, -direction.z), minf(1.0, delta * 4.0))

func _toggle_mount() -> void:
	if player.mounted:
		horse_following = false
		horse_call_button.text = "CHAMAR CAVALO"
		player.dismount_horse()
		mount_button.text = "MONTAR"
		hint_label.text = "Você está a pé."
		return
	if player.mount_horse(horse_visual):
		horse_following = false
		horse_call_button.text = "CHAMAR CAVALO"
		mount_button.text = "DESCER"
		hint_label.text = "Montaria: cavalo castanho."
	else:
		hint_label.text = "Aproxime-se do cavalo para montar."

func _create_game_systems() -> void:
	inventory = InventorySystem.new()
	quests = QuestSystem.new()
	save_system = SaveSystem.new()
	weather_system = WeatherSystem.new()
	inventory.name = "InventorySystem"
	quests.name = "QuestSystem"
	save_system.name = "SaveSystem"
	weather_system.name = "WeatherSystem"
	add_child(inventory)
	add_child(quests)
	add_child(save_system)
	add_child(weather_system)
	weather_system.configure(game_environment, sun)
	weather_system.weather_changed.connect(_on_weather_changed)
	_create_weather_effects()
	inventory.changed.connect(_refresh_ui)
	quests.updated.connect(_refresh_ui)

func _add_quest_marker(parent: Node3D, height: float) -> void:
	var marker := Label3D.new()
	marker.position = Vector3(0.0, height, 0.0)
	marker.text = "!"
	marker.font_size = 64
	marker.pixel_size = 0.006
	marker.billboard = BaseMaterial3D.BILLBOARD_ENABLED
	marker.no_depth_test = true
	marker.modulate = Color(1.0, 0.75, 0.30)
	parent.add_child(marker)
	parent.set_meta("quest_marker", marker)

func _update_quest_markers() -> void:
	if not is_instance_valid(quests):
		return
	for node in get_tree().get_nodes_in_group("interactable"):
		var node_id: String = str(node.get_meta("interaction_id", ""))
		var marker: Variant = node.get_meta("quest_marker", null)
		if not marker is Label3D:
			continue
		var marker_text: String = ""
		match node_id:
			"sheriff":
				if quests.active_id == "meet_sheriff":
					marker_text = "!"
			"prospector":
				if quests.active_id == "deliver_supplies":
					marker_text = "!"
			"station_agent":
				if quests.active_id == "the_last_letter":
					marker_text = "!"
			"merchant":
				marker_text = "$"
			"herb_patch_1", "herb_patch_2", "herb_patch_3":
				marker_text = "+"
			_:
				if node_id.begins_with("crate_") and quests.active_id == "collect_supplies" and not quests.collected_crates.has(node_id):
					marker_text = "◆"
		marker.text = marker_text
		marker.visible = not marker_text.is_empty()

func _create_weather_effects() -> void:
	rain_emitter = CPUParticles3D.new()
	rain_emitter.name = "RainEmitter"
	rain_emitter.amount = 135
	rain_emitter.lifetime = 1.15
	rain_emitter.emission_shape = CPUParticles3D.EMISSION_SHAPE_BOX
	rain_emitter.emission_box_extents = Vector3(22.0, 0.0, 22.0)
	rain_emitter.direction = Vector3(0.0, -1.0, 0.0)
	rain_emitter.spread = 5.0
	rain_emitter.gravity = Vector3(0.0, -3.0, 0.0)
	rain_emitter.initial_velocity_min = 15.0
	rain_emitter.initial_velocity_max = 19.0
	rain_emitter.scale_amount_min = 0.018
	rain_emitter.scale_amount_max = 0.028
	rain_emitter.color = Color(0.64, 0.76, 0.84, 0.75)
	var rain_mesh := BoxMesh.new()
	rain_mesh.size = Vector3(0.025, 0.42, 0.025)
	rain_emitter.mesh = rain_mesh
	rain_emitter.emitting = false
	add_child(rain_emitter)

func _on_weather_changed(weather_name: String) -> void:
	if is_instance_valid(rain_emitter):
		rain_emitter.emitting = rain_effects_enabled and weather_name == "Chuva leve"
	if is_instance_valid(weather_label):
		weather_label.text = weather_name

func modal_panel_is_open() -> bool:
	return is_instance_valid(modal_panel) and modal_panel.visible

func _nearest_interactable() -> Node3D:
	var nearest: Node3D
	var nearest_distance: float = 5.5
	if not is_instance_valid(player):
		return nearest
	for candidate in get_tree().get_nodes_in_group("interactable"):
		if not candidate is Node3D:
			continue
		var target: Node3D = candidate
		var distance_to_target: float = player.global_position.distance_to(target.global_position)
		if distance_to_target < nearest_distance:
			nearest_distance = distance_to_target
			nearest = target
	return nearest

func _interact_nearest() -> void:
	if modal_panel_is_open():
		_close_modal()
		return
	var target: Node3D = _nearest_interactable()
	if target == null:
		hint_label.text = "Não há nada para interagir por perto."
		return
	var interaction_id: String = str(target.get_meta("interaction_id", ""))
	if interaction_id.is_empty():
		return
	if interaction_id == "merchant":
		_open_shop()
		return
	if interaction_id.begins_with("herb_patch_"):
		if inventory.add_item("herb", 1):
			consumed_interactables.append(interaction_id)
			target.remove_from_group("interactable")
			target.visible = false
			_show_message("Coleta", "Você recolheu ervas medicinais. Elas podem ser vendidas no comércio.")
		return
	if interaction_id == "campfire":
		world_clock += 8.0
		if world_clock >= 24.0:
			world_clock = fposmod(world_clock, 24.0)
			world_day += 1
		player.restore_stamina(55.0)
		_show_message("Descanso", "Você descansou junto à fogueira. O tempo avançou e sua energia foi recuperada.")
		return
	var supplies_before: int = inventory.count("supply")
	var response: String = quests.handle_interaction(interaction_id, inventory)
	if interaction_id.begins_with("crate_") and inventory.count("supply") > supplies_before:
		consumed_interactables.append(interaction_id)
		target.remove_from_group("interactable")
		target.visible = false
	_show_message(str(target.get_meta("interaction_label", "Encontro")), response)
	_refresh_ui()

func _show_message(title: String, body: String) -> void:
	_show_modal(title, body)
	_add_modal_button("Fechar", _close_modal)

func _show_modal(title: String, body: String) -> void:
	if not is_instance_valid(modal_panel):
		return
	for child in modal_buttons.get_children():
		child.queue_free()
	modal_title.text = title
	modal_body.text = body
	modal_panel.visible = true
	player.movement_enabled = false

func _close_modal() -> void:
	if is_instance_valid(modal_panel):
		modal_panel.visible = false
	if is_instance_valid(player):
		player.movement_enabled = true

func _add_modal_button(caption: String, callback: Callable) -> void:
	var button := Button.new()
	button.text = caption
	button.custom_minimum_size = Vector2(0.0, 44.0)
	_style_button(button)
	button.pressed.connect(callback)
	modal_buttons.add_child(button)

func _open_title_menu() -> void:
	_show_modal("CINZAS DO OESTE", "O Vale de Cinza está mudando. Escolha como começar sua jornada.")
	_add_modal_button("Nova jornada", _start_new_game)
	_add_modal_button("Continuar", _load_game)
	_add_modal_button("Configurações", _open_title_settings)
	_add_modal_button("Sair", _quit_game)

func _start_new_game() -> void:
	if player.mounted:
		player.dismount_horse()
	inventory.from_dictionary({"items": {}, "money": 35})
	quests.from_dictionary({"active_id": "meet_sheriff", "completed_ids": [], "collected_crates": [], "story_complete": false})
	consumed_interactables.clear()
	for node in get_tree().get_nodes_in_group("world_interactable"):
		node.visible = true
		node.add_to_group("interactable")
	world_clock = 8.0
	world_day = 1
	player.global_position = Vector3(0.0, _height_at(0.0, 3.0) + 0.2, 3.0)
	player.velocity = Vector3.ZERO
	player.stamina = 100.0
	player.movement_enabled = true
	weather_system.set_weather("Céu limpo")
	_close_modal()
	_refresh_ui()

func _open_title_settings() -> void:
	settings_return_to_title = true
	_open_settings(true)

func _open_settings(from_title: bool = false) -> void:
	settings_return_to_title = from_title
	_show_modal("Configurações", "Qualidade gráfica e efeitos visuais ajustáveis para equilibrar aparência, desempenho e temperatura do celular.")
	_add_modal_button("Qualidade: " + graphics_level + " — alterar", _cycle_graphics_quality)
	_add_modal_button("Efeitos de chuva: " + ("ligados" if rain_effects_enabled else "desligados"), _toggle_rain_effects)
	_add_modal_button("Voltar", _return_from_settings)

func _cycle_graphics_quality() -> void:
	var levels: Array[String] = ["Baixa", "Média", "Alta"]
	var current_index: int = levels.find(graphics_level)
	graphics_level = levels[(current_index + 1) % levels.size()]
	_apply_graphics_settings()
	_open_settings(settings_return_to_title)

func _toggle_rain_effects() -> void:
	rain_effects_enabled = not rain_effects_enabled
	_apply_graphics_settings()
	_open_settings(settings_return_to_title)

func _return_from_settings() -> void:
	if settings_return_to_title:
		_open_title_menu()
	else:
		_open_pause_menu()

func _apply_graphics_settings() -> void:
	if is_instance_valid(sun):
		sun.shadow_enabled = graphics_level != "Baixa"
		sun.directional_shadow_max_distance = 24.0 if graphics_level == "Baixa" else (38.0 if graphics_level == "Média" else 52.0)
	if is_instance_valid(rain_emitter):
		rain_emitter.amount = 60 if graphics_level == "Baixa" else (135 if graphics_level == "Média" else 210)
		rain_emitter.emitting = rain_effects_enabled and weather_system.weather_name == "Chuva leve"

func _quit_game() -> void:
	get_tree().quit()

func _open_inventory() -> void:
	_show_modal("Mochila", inventory.get_summary())
	if inventory.count("jerky") > 0:
		_add_modal_button("Comer carne seca", _use_jerky)
	if inventory.count("water") > 0:
		_add_modal_button("Beber água", _use_water)
	_add_modal_button("Fechar", _close_modal)

func _use_jerky() -> void:
	if inventory.use_item("jerky"):
		player.restore_stamina(38.0)
	_open_inventory()

func _use_water() -> void:
	if inventory.use_item("water"):
		player.restore_stamina(22.0)
	_open_inventory()

func _open_shop() -> void:
	_show_modal("Armazém de Rosa", "Dinheiro disponível: $%d\nCompre itens para a viagem ou venda as ervas que encontrar." % inventory.money)
	_add_modal_button("Comprar água — $5", _buy_water)
	_add_modal_button("Comprar carne seca — $6", _buy_jerky)
	_add_modal_button("Comprar mantimentos — $8", _buy_supplies)
	if inventory.count("herb") > 0:
		_add_modal_button("Vender uma erva — +$3", _sell_herb)
	_add_modal_button("Fechar", _close_modal)

func _buy_water() -> void:
	_shop_transaction("water", 5, "Água adicionada à mochila.")

func _buy_jerky() -> void:
	_shop_transaction("jerky", 6, "Carne seca adicionada à mochila.")

func _buy_supplies() -> void:
	_shop_transaction("supply", 8, "Mantimentos adicionados à mochila.")

func _shop_transaction(item_id: String, price: int, success_message: String) -> void:
	var purchased: bool = inventory.buy_item(item_id, price, 1)
	_open_shop()
	modal_body.text += "\n\n" + (success_message if purchased else "Dinheiro insuficiente.")

func _sell_herb() -> void:
	var sold: bool = inventory.sell_item("herb", 3, 1)
	_open_shop()
	modal_body.text += "\n\n" + ("Erva vendida por $3." if sold else "Você não tem ervas para vender.")

func _open_pause_menu() -> void:
	_show_modal("Menu", "Cinzas do Oeste\nDia %d — Vale do Sal" % world_day)
	_add_modal_button("Salvar progresso", _save_game)
	_add_modal_button("Configurações", _open_settings)
	_add_modal_button("Carregar progresso", _load_game)
	_add_modal_button("Abrir mochila", _open_inventory)
	_add_modal_button("Retomar", _close_modal)

func _save_game() -> void:
	var data: Dictionary = {
		"player_position": [player.global_position.x, player.global_position.y, player.global_position.z],
		"player_stamina": player.stamina,
		"world_clock": world_clock,
		"world_day": world_day,
		"inventory": inventory.to_dictionary(),
		"quests": quests.to_dictionary(),
		"consumed_interactables": consumed_interactables.duplicate(),
		"weather": weather_system.weather_name,
		"graphics_level": graphics_level,
		"rain_effects_enabled": rain_effects_enabled
	}
	var saved: bool = save_system.save_game(data)
	_show_modal("Salvar progresso", "Progresso salvo com sucesso." if saved else "Não foi possível salvar o progresso.")
	_add_modal_button("Fechar", _close_modal)

func _load_game() -> void:
	var data: Dictionary = save_system.load_game()
	if data.is_empty():
		_show_modal("Carregar progresso", "Nenhum salvamento válido foi encontrado.")
		_add_modal_button("Fechar", _close_modal)
		return
	var position_data: Variant = data.get("player_position", [])
	if position_data is Array and position_data.size() == 3:
		player.global_position = Vector3(float(position_data[0]), float(position_data[1]), float(position_data[2]))
	player.stamina = clampf(float(data.get("player_stamina", 100.0)), 0.0, 100.0)
	world_clock = fposmod(float(data.get("world_clock", 8.0)), 24.0)
	world_day = maxi(1, int(data.get("world_day", 1)))
	var inventory_data: Variant = data.get("inventory", {})
	if inventory_data is Dictionary:
		inventory.from_dictionary(inventory_data)
	var quest_data: Variant = data.get("quests", {})
	if quest_data is Dictionary:
		quests.from_dictionary(quest_data)
	consumed_interactables.clear()
	var consumed_data: Variant = data.get("consumed_interactables", [])
	if consumed_data is Array:
		for entry in consumed_data:
			consumed_interactables.append(str(entry))
	weather_system.set_weather(str(data.get("weather", "Céu limpo")))
	graphics_level = str(data.get("graphics_level", "Média"))
	if graphics_level not in ["Baixa", "Média", "Alta"]:
		graphics_level = "Média"
	rain_effects_enabled = bool(data.get("rain_effects_enabled", true))
	_apply_graphics_settings()
	for node in get_tree().get_nodes_in_group("world_interactable"):
		node.visible = true
		node.add_to_group("interactable")
		var saved_node_id: String = str(node.get_meta("interaction_id", ""))
		if consumed_interactables.has(saved_node_id) or quests.collected_crates.has(saved_node_id):
			node.remove_from_group("interactable")
			node.visible = false
	_show_modal("Carregar progresso", "Seu progresso foi restaurado.")
	_add_modal_button("Fechar", _close_modal)
	_refresh_ui()

func _refresh_ui() -> void:
	if not is_instance_valid(quest_title_label):
		return
	quest_title_label.text = quests.get_active_title()
	quest_objective_label.text = quests.get_objective_text()
	if is_instance_valid(status_label):
		status_label.text = "VALE DO SAL  •  DIA %02d  •  $%d" % [world_day, inventory.money]
	if is_instance_valid(weather_label):
		weather_label.text = weather_system.weather_name if is_instance_valid(weather_system) else "Céu limpo"
	if is_instance_valid(stamina_bar) and is_instance_valid(player):
		stamina_bar.value = player.stamina
	if is_instance_valid(horse_call_button):
		horse_call_button.text = "PARAR CHAMADO" if horse_following else "CHAMAR CAVALO"

func _update_hud() -> void:
	var hour: int = int(world_clock)
	var minute: int = int((world_clock - float(hour)) * 60.0)
	var time_text: String = "%02d:%02d" % [hour, minute]
	status_label.text = "VALE DO SAL  •  DIA %02d  •  %s  •  %s" % [world_day, time_text, ("MONTADO" if player.mounted else "A PÉ")]
	stamina_bar.value = player.stamina
	weather_label.text = weather_system.weather_name
	_update_quest_markers()
	var target: Node3D = _nearest_interactable()
	interact_button.visible = target != null and not modal_panel_is_open()
	if target != null and not modal_panel_is_open():
		hint_label.text = "Interagir: " + str(target.get_meta("interaction_label", "Objeto"))
	elif not player.mounted and is_instance_valid(horse_visual) and player.global_position.distance_to(horse_visual.global_position) <= 5.0:
		hint_label.text = "Cavalo próximo — toque em MONTAR."
	elif not modal_panel_is_open():
		hint_label.text = ""
