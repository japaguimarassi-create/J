extends Control

var player: Node3D
var quest_system: Variant
var map_range: float = 72.0

func configure(player_node: Node3D, quest_manager: Variant) -> void:
	player = player_node
	quest_system = quest_manager
	mouse_filter = Control.MOUSE_FILTER_IGNORE
	queue_redraw()

func _process(_delta: float) -> void:
	if is_instance_valid(player):
		queue_redraw()

func _draw() -> void:
	var center: Vector2 = size * 0.5
	var radius: float = minf(size.x, size.y) * 0.47
	draw_circle(center, radius, Color(0.035, 0.045, 0.048, 0.86))
	draw_arc(center, radius, 0.0, TAU, 56, Color(0.72, 0.57, 0.37, 0.88), 2.0, true)
	draw_arc(center, radius * 0.66, 0.0, TAU, 48, Color(0.64, 0.61, 0.54, 0.24), 1.0, true)
	draw_line(Vector2(center.x - radius, center.y), Vector2(center.x + radius, center.y), Color(0.64, 0.61, 0.54, 0.18), 1.0)
	draw_line(Vector2(center.x, center.y - radius), Vector2(center.x, center.y + radius), Color(0.64, 0.61, 0.54, 0.18), 1.0)
	if not is_instance_valid(player):
		return
	for candidate in get_tree().get_nodes_in_group("interactable"):
		if not candidate is Node3D:
			continue
		var target: Node3D = candidate
		if not target.visible:
			continue
		var offset: Vector3 = target.global_position - player.global_position
		var map_offset := Vector2(offset.x, offset.z) * (radius / map_range)
		if map_offset.length() > radius:
			continue
		var marker_color := _marker_color(str(target.get_meta("interaction_id", "")))
		draw_circle(center + map_offset, 3.4, marker_color)
	draw_circle(center, 5.0, Color(0.97, 0.87, 0.66))
	draw_line(center, center + Vector2(0.0, -10.0), Color(0.12, 0.10, 0.08), 2.0)

func _marker_color(interaction_id: String) -> Color:
	if interaction_id in ["sheriff", "prospector", "station_agent"]:
		return Color(1.0, 0.72, 0.28)
	if interaction_id == "merchant":
		return Color(0.40, 0.78, 0.54)
	if interaction_id.begins_with("crate_"):
		return Color(0.82, 0.72, 0.52)
	if interaction_id.begins_with("herb_patch_"):
		return Color(0.45, 0.80, 0.35)
	return Color(0.75, 0.78, 0.82)
