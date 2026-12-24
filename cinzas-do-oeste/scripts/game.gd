extends Node3D

const PlayerController = preload("res://scripts/player_controller.gd")
const AmbientActor = preload("res://scripts/ambient_actor.gd")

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

func _ready() -> void:
	_setup_input_map()
	random.seed = 8042026
	terrain_noise.seed = 8042026
	terrain_noise.frequency = 0.018
	terrain_noise.fractal_octaves = 3
	_create_environment()
	_create_terrain()
	_create_horizon()
	_create_town()
	_create_nature()
	_create_player()
	_create_horse()
	_create_ambient_actors()
	_create_ui()

func _process(delta: float) -> void:
	world_clock = fposmod(world_clock + delta * 0.035, 24.0)
	_update_sun()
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
	_spawn_ambient_actor("Townsperson", "npc", Vector3(-4.5, _height_at(-4.5, -8.0), -8.0), 5.0)
	_spawn_ambient_actor("Deer", "deer", Vector3(14.0, _height_at(14.0, -7.0), -7.0), 8.0)
	_spawn_ambient_actor("Rabbit", "rabbit", Vector3(8.0, _height_at(8.0, -4.0), -4.0), 5.5)

func _spawn_ambient_actor(actor_name: String, kind: String, at: Vector3, radius: float) -> void:
	var actor: Node3D = AmbientActor.new()
	actor.name = actor_name
	actor.set("actor_kind", kind)
	actor.set("wander_radius", radius)
	actor.set("height_function", Callable(self, "_height_at"))
	actor.position = at
	add_child(actor)

func _create_ui() -> void:
	var layer := CanvasLayer.new()
	layer.name = "MobileHUD"
	add_child(layer)
	var overlay := Control.new()
	overlay.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	overlay.mouse_filter = Control.MOUSE_FILTER_PASS
	overlay.gui_input.connect(_on_overlay_input)
	layer.add_child(overlay)
	var title := Label.new()
	title.text = "CINZAS DO OESTE"
	title.position = Vector2(26.0, 20.0)
	title.add_theme_font_size_override("font_size", 25)
	title.add_theme_color_override("font_color", Color(0.97, 0.86, 0.68))
	overlay.add_child(title)
	status_label = Label.new()
	status_label.position = Vector2(28.0, 55.0)
	status_label.add_theme_font_size_override("font_size", 15)
	status_label.add_theme_color_override("font_color", Color(0.97, 0.91, 0.81))
	overlay.add_child(status_label)
	hint_label = Label.new()
	hint_label.position = Vector2(490.0, 650.0)
	hint_label.size = Vector2(380.0, 36.0)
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

func _toggle_mount() -> void:
	if player.mounted:
		player.dismount_horse()
		mount_button.text = "MONTAR"
		hint_label.text = "Você está a pé."
		return
	if player.mount_horse(horse_visual):
		mount_button.text = "DESCER"
		hint_label.text = "Montaria: cavalo castanho."
	else:
		hint_label.text = "Aproxime-se do cavalo para montar."

func _update_hud() -> void:
	var hour := int(world_clock)
	var minute := int((world_clock - float(hour)) * 60.0)
	var time_text := "%02d:%02d" % [hour, minute]
	status_label.text = "VALE DO SAL  •  DIA 01  •  " + time_text + "  •  " + ("MONTADO" if player.mounted else "A PÉ")
	if not player.mounted and is_instance_valid(horse_visual):
		var distance: float = player.global_position.distance_to(horse_visual.global_position)
		if distance <= 5.0:
			hint_label.text = "Cavalo próximo — toque em MONTAR."
		elif hint_label.text.begins_with("Cavalo próximo"):
			hint_label.text = ""
