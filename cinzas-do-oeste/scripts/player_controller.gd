extends CharacterBody3D

const WALK_SPEED := 4.2
const RUN_SPEED := 6.4
const HORSE_SPEED := 8.2
const ACCELERATION := 18.0
const DECELERATION := 22.0
const JUMP_SPEED := 4.6

var camera_yaw := 0.0
var camera_pitch := 0.18
var mounted := false
var stamina: float = 100.0
const MAX_STAMINA: float = 100.0
var mount_visual: Node3D
var movement_enabled := true
var visual_root: Node3D
var body_shape: CapsuleShape3D
var body_collision: CollisionShape3D
var movement_axis := Vector2.ZERO
var gait_clock := 0.0
var left_leg: MeshInstance3D
var right_leg: MeshInstance3D
var left_arm: MeshInstance3D
var right_arm: MeshInstance3D

func _ready() -> void:
	floor_snap_length = 0.35
	safe_margin = 0.04
	body_shape = CapsuleShape3D.new()
	body_shape.radius = 0.34
	body_shape.height = 1.8
	body_collision = CollisionShape3D.new()
	body_collision.shape = body_shape
	body_collision.position.y = 0.9
	add_child(body_collision)
	_build_human_visual()

func _build_human_visual() -> void:
	visual_root = Node3D.new()
	visual_root.name = "HumanVisual"
	add_child(visual_root)
	var coat := _material(Color(0.27, 0.16, 0.10))
	var trousers := _material(Color(0.18, 0.19, 0.20))
	var skin := _material(Color(0.66, 0.43, 0.29))
	var hat := _material(Color(0.10, 0.075, 0.055))
	_add_capsule(visual_root, Vector3(0.0, 1.05, 0.0), 0.28, 1.12, coat)
	_add_sphere(visual_root, Vector3(0.0, 1.78, 0.0), 0.22, skin)
	_add_cylinder(visual_root, Vector3(0.0, 1.94, 0.0), 0.48, 0.48, 0.07, hat, 8)
	_add_cylinder(visual_root, Vector3(0.0, 2.08, 0.0), 0.29, 0.29, 0.25, hat, 8)
	left_leg = _add_capsule(visual_root, Vector3(-0.16, 0.43, 0.0), 0.13, 0.82, trousers)
	right_leg = _add_capsule(visual_root, Vector3(0.16, 0.43, 0.0), 0.13, 0.82, trousers)
	left_arm = _add_capsule(visual_root, Vector3(-0.36, 1.04, 0.0), 0.12, 0.72, coat)
	left_arm.rotation.z = -0.16
	right_arm = _add_capsule(visual_root, Vector3(0.36, 1.04, 0.0), 0.12, 0.72, coat)
	right_arm.rotation.z = 0.16

func _physics_process(delta: float) -> void:
	if not movement_enabled:
		return
	var keyboard_axis := Input.get_vector("move_left", "move_right", "move_forward", "move_back")
	var axis := movement_axis if movement_axis.length() > keyboard_axis.length() else keyboard_axis
	var forward := Vector3(sin(camera_yaw), 0.0, -cos(camera_yaw))
	var right := Vector3(cos(camera_yaw), 0.0, sin(camera_yaw))
	var direction := right * axis.x + forward * -axis.y
	direction = direction.normalized()
	var sprinting: bool = not mounted and Input.is_action_pressed("sprint") and direction.length_squared() > 0.01 and stamina > 0.0
	if sprinting:
		stamina = maxf(0.0, stamina - 22.0 * delta)
	else:
		stamina = minf(MAX_STAMINA, stamina + 13.0 * delta)
	var speed := HORSE_SPEED if mounted else (RUN_SPEED if sprinting else WALK_SPEED)
	var target_velocity := direction * speed
	var rate := ACCELERATION if direction.length_squared() > 0.001 else DECELERATION
	velocity.x = move_toward(velocity.x, target_velocity.x, rate * delta)
	velocity.z = move_toward(velocity.z, target_velocity.z, rate * delta)
	if not is_on_floor():
		velocity.y -= 9.8 * delta
	elif Input.is_action_just_pressed("jump") and not mounted:
		velocity.y = JUMP_SPEED
	else:
		velocity.y = -0.1
	if direction.length_squared() > 0.01 and not mounted:
		visual_root.rotation.y = lerp_angle(visual_root.rotation.y, atan2(-direction.x, -direction.z), min(1.0, delta * 12.0))
	_update_gait(delta)
	if mounted and mount_visual != null:
		mount_visual.rotation.y = visual_root.rotation.y
	move_and_slide()


func _update_gait(delta: float) -> void:
	var horizontal_speed := Vector2(velocity.x, velocity.z).length()
	var moving := horizontal_speed > 0.2 and is_on_floor() and not mounted
	if moving:
		gait_clock += delta * (9.0 if horizontal_speed > WALK_SPEED + 0.4 else 6.2)
	var stride := sin(gait_clock) * (0.38 if moving else 0.0)
	left_leg.rotation.x = lerp(left_leg.rotation.x, stride, min(1.0, delta * 10.0))
	right_leg.rotation.x = lerp(right_leg.rotation.x, -stride, min(1.0, delta * 10.0))
	left_arm.rotation.x = lerp(left_arm.rotation.x, -stride * 0.7, min(1.0, delta * 10.0))
	right_arm.rotation.x = lerp(right_arm.rotation.x, stride * 0.7, min(1.0, delta * 10.0))
	if not mounted:
		var target_bob := sin(gait_clock * 2.0) * 0.035 if moving else 0.0
		visual_root.position.y = move_toward(visual_root.position.y, target_bob, delta * 0.22)

func restore_stamina(amount: float) -> void:
	stamina = clampf(stamina + maxf(0.0, amount), 0.0, MAX_STAMINA)

func get_stamina_ratio() -> float:
	return stamina / MAX_STAMINA

func set_mobile_axis(axis: Vector2) -> void:
	movement_axis = axis.limit_length(1.0)

func rotate_camera(relative_motion: Vector2) -> void:
	camera_yaw -= relative_motion.x * 0.0045
	camera_pitch = clamp(camera_pitch - relative_motion.y * 0.003, -0.15, 0.75)

func can_mount(horse: Node3D) -> bool:
	return mounted or (is_instance_valid(horse) and global_position.distance_to(horse.global_position) <= 5.0)

func mount_horse(horse: Node3D) -> bool:
	if mounted or not is_instance_valid(horse) or not can_mount(horse):
		return false
	mount_visual = horse
	horse.reparent(self)
	horse.position = Vector3.ZERO
	horse.rotation = Vector3.ZERO
	visual_root.position.y = 0.78
	body_shape.radius = 0.56
	body_shape.height = 2.2
	body_collision.position.y = 1.08
	mounted = true
	return true

func dismount_horse() -> bool:
	if not mounted or not is_instance_valid(mount_visual):
		return false
	var horse := mount_visual
	horse.reparent(get_parent())
	horse.global_position = global_position + Vector3(1.35, 0.0, 0.35)
	horse.global_rotation = Vector3.ZERO
	visual_root.position.y = 0.0
	body_shape.radius = 0.34
	body_shape.height = 1.8
	body_collision.position.y = 0.9
	mounted = false
	mount_visual = null
	return true

func _material(color: Color) -> StandardMaterial3D:
	var material := StandardMaterial3D.new()
	material.albedo_color = color
	material.roughness = 1.0
	return material

func _add_capsule(parent: Node3D, at: Vector3, radius: float, height: float, material: Material) -> MeshInstance3D:
	var mesh := CapsuleMesh.new()
	mesh.radius = radius
	mesh.height = height
	mesh.radial_segments = 8
	mesh.rings = 3
	return _add_mesh(parent, mesh, at, material)

func _add_sphere(parent: Node3D, at: Vector3, radius: float, material: Material) -> MeshInstance3D:
	var mesh := SphereMesh.new()
	mesh.radius = radius
	mesh.height = radius * 2.0
	mesh.radial_segments = 8
	mesh.rings = 4
	return _add_mesh(parent, mesh, at, material)

func _add_cylinder(parent: Node3D, at: Vector3, top: float, bottom: float, height: float, material: Material, sides: int) -> MeshInstance3D:
	var mesh := CylinderMesh.new()
	mesh.top_radius = top
	mesh.bottom_radius = bottom
	mesh.height = height
	mesh.radial_segments = sides
	return _add_mesh(parent, mesh, at, material)

func _add_mesh(parent: Node3D, mesh: Mesh, at: Vector3, material: Material) -> MeshInstance3D:
	var instance := MeshInstance3D.new()
	instance.mesh = mesh
	instance.position = at
	instance.material_override = material
	parent.add_child(instance)
	return instance
