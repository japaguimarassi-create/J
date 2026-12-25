extends Node3D

var actor_kind := "deer"
var wander_radius := 7.0
var height_function: Callable
var walk_speed := 1.15
var player_reference: Node3D
var flee_distance: float = 7.0
var origin := Vector3.ZERO
var target := Vector3.ZERO
var state := "IDLE"
var state_remaining := 2.0
var animation_time := 0.0
var random := RandomNumberGenerator.new()
var visual_root: Node3D
var moving_parts: Array[MeshInstance3D] = []

func _ready() -> void:
	random.randomize()
	origin = position
	match actor_kind:
		"npc":
			walk_speed = 1.05
			_build_npc()
		"rabbit":
			walk_speed = 1.7
			_build_rabbit()
		_:
			actor_kind = "deer"
			walk_speed = 1.35
			_build_deer()
	_choose_idle()

func _process(delta: float) -> void:
	animation_time += delta
	state_remaining -= delta
	if actor_kind in ["deer", "rabbit"] and is_instance_valid(player_reference):
		var player_distance: float = global_position.distance_to(player_reference.global_position)
		if player_distance < flee_distance and state != "FLEE":
			_start_flee()
	if state == "IDLE":
		if state_remaining <= 0.0:
			_choose_wander()
	elif state == "WANDER" or state == "FLEE":
		var offset := target - position
		offset.y = 0.0
		if offset.length() < 0.45 or state_remaining <= 0.0:
			if state == "FLEE":
				origin = position
			_choose_idle()
		else:
			var direction := offset.normalized()
			var movement_speed: float = walk_speed * (2.8 if state == "FLEE" else 1.0)
			position.x += direction.x * movement_speed * delta
			position.z += direction.z * movement_speed * delta
			if height_function.is_valid():
				position.y = float(height_function.call(position.x, position.z))
			rotation.y = lerp_angle(rotation.y, atan2(-direction.x, -direction.z), min(1.0, delta * (8.0 if state == "FLEE" else 4.0)))
	if visual_root != null:
		var active_motion: bool = state in ["WANDER", "FLEE"]
		var motion_rate: float = 10.0 if state == "FLEE" else 7.0
		visual_root.position.y = sin(animation_time * (motion_rate if active_motion else 2.0)) * (0.055 if state == "FLEE" else (0.035 if active_motion else 0.012))
		for i in range(moving_parts.size()):
			var stride: float = 0.45 if state == "FLEE" else (0.28 if active_motion else 0.025)
			moving_parts[i].rotation.x = sin(animation_time * motion_rate + float(i % 2) * PI) * stride

func _start_flee() -> void:
	state = "FLEE"
	state_remaining = random.randf_range(2.4, 3.8)
	var away: Vector3 = global_position - player_reference.global_position
	away.y = 0.0
	if away.length_squared() < 0.01:
		var angle: float = random.randf_range(0.0, TAU)
		away = Vector3(cos(angle), 0.0, sin(angle))
	away = away.normalized()
	var side: Vector3 = Vector3(-away.z, 0.0, away.x) * random.randf_range(-0.45, 0.45)
	target = global_position + (away + side).normalized() * random.randf_range(flee_distance * 1.2, flee_distance * 1.8)


func _choose_idle() -> void:
	state = "IDLE"
	state_remaining = random.randf_range(1.5, 4.5) if actor_kind == "npc" else random.randf_range(2.0, 6.0)
	target = position

func _choose_wander() -> void:
	state = "WANDER"
	state_remaining = random.randf_range(2.0, 5.0)
	var angle := random.randf_range(0.0, TAU)
	var radius := random.randf_range(2.0, wander_radius)
	target = origin + Vector3(cos(angle) * radius, 0.0, sin(angle) * radius)

func _build_npc() -> void:
	visual_root = Node3D.new()
	add_child(visual_root)
	var coat := _material(Color(0.28, 0.16, 0.10))
	var pants := _material(Color(0.16, 0.18, 0.20))
	var skin := _material(Color(0.65, 0.42, 0.28))
	var hat := _material(Color(0.10, 0.075, 0.055))
	_add_capsule(visual_root, Vector3(0.0, 1.02, 0.0), 0.25, 1.0, coat)
	_add_sphere(visual_root, Vector3(0.0, 1.73, 0.0), 0.19, skin)
	_add_cylinder(visual_root, Vector3(0.0, 1.91, 0.0), 0.42, 0.42, 0.055, hat)
	_add_cylinder(visual_root, Vector3(0.0, 2.04, 0.0), 0.25, 0.25, 0.22, hat)
	for x in [-0.14, 0.14]:
		var leg := _add_capsule(visual_root, Vector3(x, 0.39, 0.0), 0.105, 0.72, pants)
		moving_parts.append(leg)
	for x in [-0.32, 0.32]:
		_add_capsule(visual_root, Vector3(x, 1.02, 0.0), 0.10, 0.65, coat)

func _build_deer() -> void:
	visual_root = Node3D.new()
	add_child(visual_root)
	var fur := _material(Color(0.49, 0.29, 0.15))
	var light_fur := _material(Color(0.72, 0.57, 0.38))
	var dark := _material(Color(0.16, 0.11, 0.08))
	var body := _add_capsule(visual_root, Vector3(0.0, 1.0, 0.0), 0.25, 1.35, fur)
	body.rotation.x = PI * 0.5
	var neck := _add_capsule(visual_root, Vector3(0.0, 1.35, -0.43), 0.15, 0.72, fur)
	neck.rotation.x = -0.48
	_add_sphere(visual_root, Vector3(0.0, 1.61, -0.72), 0.19, fur)
	_add_sphere(visual_root, Vector3(0.0, 1.54, -0.88), 0.08, dark)
	_add_sphere(visual_root, Vector3(0.0, 0.82, 0.55), 0.12, light_fur)
	for x in [-0.17, 0.17]:
		for z in [-0.40, 0.40]:
			var leg := _add_cylinder(visual_root, Vector3(x, 0.39, z), 0.045, 0.07, 0.75, dark)
			moving_parts.append(leg)
	for x in [-0.11, 0.11]:
		var ear := _add_capsule(visual_root, Vector3(x, 1.72, -0.66), 0.045, 0.34, fur)
		ear.rotation.z = -0.45 if x < 0.0 else 0.45

func _build_rabbit() -> void:
	visual_root = Node3D.new()
	add_child(visual_root)
	var fur := _material(Color(0.56, 0.43, 0.31))
	var inner_ear := _material(Color(0.72, 0.48, 0.42))
	var dark := _material(Color(0.13, 0.10, 0.08))
	_add_sphere(visual_root, Vector3(0.0, 0.30, 0.0), 0.27, fur)
	_add_sphere(visual_root, Vector3(0.0, 0.42, -0.21), 0.17, fur)
	_add_sphere(visual_root, Vector3(0.0, 0.39, -0.36), 0.055, dark)
	for x in [-0.09, 0.09]:
		var ear := _add_capsule(visual_root, Vector3(x, 0.72, -0.22), 0.045, 0.43, fur)
		ear.rotation.z = -0.13 if x < 0.0 else 0.13
		_add_sphere(visual_root, Vector3(x, 0.72, -0.245), 0.023, inner_ear)

func _add_capsule(parent: Node3D, at: Vector3, radius: float, height: float, material: Material) -> MeshInstance3D:
	var mesh := CapsuleMesh.new()
	mesh.radius = radius
	mesh.height = height
	mesh.radial_segments = 7
	mesh.rings = 3
	return _add_mesh(parent, mesh, at, material)

func _add_sphere(parent: Node3D, at: Vector3, radius: float, material: Material) -> MeshInstance3D:
	var mesh := SphereMesh.new()
	mesh.radius = radius
	mesh.height = radius * 2.0
	mesh.radial_segments = 7
	mesh.rings = 4
	return _add_mesh(parent, mesh, at, material)

func _add_cylinder(parent: Node3D, at: Vector3, top: float, bottom: float, height: float, material: Material) -> MeshInstance3D:
	var mesh := CylinderMesh.new()
	mesh.top_radius = top
	mesh.bottom_radius = bottom
	mesh.height = height
	mesh.radial_segments = 7
	return _add_mesh(parent, mesh, at, material)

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
