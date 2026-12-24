extends Node

signal changed

const ITEM_CATALOG: Dictionary = {
	"supply": {"name": "Mantimentos", "description": "Pacotes de provisões.", "value": 4},
	"herb": {"name": "Ervas medicinais", "description": "Ervas colhidas no vale.", "value": 3},
	"jerky": {"name": "Carne seca", "description": "Alimento leve para viagem.", "value": 6},
	"water": {"name": "Água", "description": "Cantíl de água potável.", "value": 5}
}

var items: Dictionary = {}
var money: int = 35

func _ready() -> void:
	for item_id in ITEM_CATALOG.keys():
		items[item_id] = 0

func count(item_id: String) -> int:
	return int(items.get(item_id, 0))

func add_item(item_id: String, amount: int = 1) -> bool:
	if not ITEM_CATALOG.has(item_id) or amount <= 0:
		return false
	items[item_id] = count(item_id) + amount
	changed.emit()
	return true

func remove_item(item_id: String, amount: int = 1) -> bool:
	if amount <= 0 or count(item_id) < amount:
		return false
	items[item_id] = count(item_id) - amount
	changed.emit()
	return true

func buy_item(item_id: String, price: int, amount: int = 1) -> bool:
	if not ITEM_CATALOG.has(item_id) or price < 0 or amount <= 0:
		return false
	var total: int = price * amount
	if money < total:
		return false
	money -= total
	items[item_id] = count(item_id) + amount
	changed.emit()
	return true

func sell_item(item_id: String, price: int, amount: int = 1) -> bool:
	if price < 0 or amount <= 0 or not remove_item(item_id, amount):
		return false
	money += price * amount
	changed.emit()
	return true

func use_item(item_id: String) -> bool:
	if not remove_item(item_id, 1):
		return false
	return true

func get_summary() -> String:
	var lines: PackedStringArray = []
	lines.append("Dinheiro: $%d" % money)
	for item_id in ITEM_CATALOG.keys():
		var entry: Dictionary = ITEM_CATALOG[item_id]
		lines.append("%s: %d" % [str(entry["name"]), count(str(item_id))])
	return "\n".join(lines)

func to_dictionary() -> Dictionary:
	return {"items": items.duplicate(true), "money": money}

func from_dictionary(data: Dictionary) -> void:
	var loaded_items: Variant = data.get("items", {})
	if loaded_items is Dictionary:
		for item_id in ITEM_CATALOG.keys():
			items[item_id] = maxi(0, int(loaded_items.get(item_id, 0)))
	money = clampi(int(data.get("money", 35)), 0, 999999)
	changed.emit()
