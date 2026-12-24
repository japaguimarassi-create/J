extends Node

signal updated

const QUESTS: Dictionary = {
	"meet_sheriff": {
		"title": "Um estranho no Vale",
		"description": "Encontre o xerife Elias na rua principal.",
		"objective": "Fale com o xerife Elias."
	},
	"collect_supplies": {
		"title": "Provisões para a estrada",
		"description": "Recolha os três caixotes de mantimentos espalhados perto da povoação.",
		"objective": "Encontre 3 caixotes de mantimentos."
	},
	"deliver_supplies": {
		"title": "Uma entrega necessária",
		"description": "Leve os mantimentos ao garimpeiro Tomás, perto da trilha.",
		"objective": "Entregue os mantimentos a Tomás."
	},
	"the_last_letter": {
		"title": "A última mensagem",
		"description": "Leve a carta de Tomás ao agente da estação.",
		"objective": "Encontre o agente da estação."
	}
}

var active_id: String = "meet_sheriff"
var completed_ids: Array[String] = []
var collected_crates: Array[String] = []
var story_complete: bool = false

func get_active_title() -> String:
	if active_id.is_empty():
		return "História concluída"
	var data: Dictionary = QUESTS.get(active_id, {})
	return str(data.get("title", "Objetivo desconhecido"))

func get_active_description() -> String:
	if active_id.is_empty():
		return "Você conhece o Vale de Cinza. Explore, negocie e aproveite a estrada."
	var data: Dictionary = QUESTS.get(active_id, {})
	return str(data.get("description", ""))

func get_objective_text() -> String:
	if active_id == "collect_supplies":
		return "Mantimentos: %d/3" % collected_crates.size()
	if active_id.is_empty():
		return "Campanha concluída"
	var data: Dictionary = QUESTS.get(active_id, {})
	return str(data.get("objective", ""))

func handle_interaction(interaction_id: String, inventory: Variant) -> String:
	match active_id:
		"meet_sheriff":
			if interaction_id == "sheriff":
				_complete_current()
				active_id = "collect_supplies"
				updated.emit()
				return "Xerife Elias: A estrada anda perigosa. Há três caixotes de mantimentos perdidos perto da povoação. Recolha-os e leve-os ao garimpeiro Tomás."
		"collect_supplies":
			if interaction_id.begins_with("crate_"):
				if collected_crates.has(interaction_id):
					return "Este caixote já foi recolhido."
				collected_crates.append(interaction_id)
				inventory.add_item("supply", 1)
				var amount: int = collected_crates.size()
				if amount >= 3:
					_complete_current()
					active_id = "deliver_supplies"
					inventory.money += 12
					inventory.changed.emit()
					updated.emit()
					return "Você reuniu os três caixotes. Recebeu $12. Leve os mantimentos a Tomás."
				updated.emit()
				return "Caixote recolhido. Mantimentos: %d/3." % amount
		"deliver_supplies":
			if interaction_id == "prospector":
				if not inventory.remove_item("supply", 3):
					return "Tomás: Preciso dos três pacotes. Continue procurando os caixotes."
				_complete_current()
				active_id = "the_last_letter"
				inventory.money += 25
				inventory.changed.emit()
				updated.emit()
				return "Tomás: Obrigado. A companhia ferroviária está escondendo algo. Leve esta carta ao agente da estação. Você recebeu $25."
		"the_last_letter":
			if interaction_id == "station_agent":
				_complete_current()
				active_id = ""
				story_complete = true
				inventory.money += 50
				inventory.changed.emit()
				updated.emit()
				return "Agente: A carta chegou. O Vale não será esquecido.\n\nA história principal de Cinzas do Oeste foi concluída. Você recebeu $50. O mundo permanece aberto para exploração."
	if interaction_id == "merchant":
		return "A comerciante oferece mantimentos, água, carne seca e compra ervas medicinais."
	if interaction_id == "campfire":
		return "Uma pausa na fogueira permite descansar e avançar o horário."
	return "Não há nada novo a dizer agora."

func _complete_current() -> void:
	if not active_id.is_empty() and not completed_ids.has(active_id):
		completed_ids.append(active_id)

func to_dictionary() -> Dictionary:
	return {
		"active_id": active_id,
		"completed_ids": completed_ids.duplicate(),
		"collected_crates": collected_crates.duplicate(),
		"story_complete": story_complete
	}

func from_dictionary(data: Dictionary) -> void:
	active_id = str(data.get("active_id", "meet_sheriff"))
	if not active_id.is_empty() and not QUESTS.has(active_id):
		active_id = "meet_sheriff"
	completed_ids.clear()
	collected_crates.clear()
	var saved_completed: Variant = data.get("completed_ids", [])
	var saved_crates: Variant = data.get("collected_crates", [])
	if saved_completed is Array:
		for entry in saved_completed:
			if QUESTS.has(str(entry)) and not completed_ids.has(str(entry)):
				completed_ids.append(str(entry))
	if saved_crates is Array:
		for entry in saved_crates:
			var crate_id: String = str(entry)
			if crate_id in ["crate_1", "crate_2", "crate_3"] and not collected_crates.has(crate_id):
				collected_crates.append(crate_id)
	story_complete = bool(data.get("story_complete", active_id.is_empty()))
	updated.emit()
