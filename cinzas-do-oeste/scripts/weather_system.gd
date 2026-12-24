extends Node

signal weather_changed(weather_name: String)

var environment: Environment
var sun: DirectionalLight3D
var weather_name: String = "Céu limpo"
var transition_remaining: float = 150.0
var random := RandomNumberGenerator.new()

func configure(target_environment: Environment, target_sun: DirectionalLight3D) -> void:
	environment = target_environment
	sun = target_sun
	random.randomize()
	_apply_weather(weather_name)

func _process(delta: float) -> void:
	if environment == null or sun == null:
		return
	transition_remaining -= delta
	if transition_remaining <= 0.0:
		var options: Array[String] = ["Céu limpo", "Nublado", "Neblina", "Chuva leve"]
		var next_weather: String = options[random.randi_range(0, options.size() - 1)]
		_apply_weather(next_weather)
		transition_remaining = random.randf_range(120.0, 240.0)

func set_weather(next_weather: String) -> void:
	if next_weather in ["Céu limpo", "Nublado", "Neblina", "Chuva leve"]:
		_apply_weather(next_weather)

func _apply_weather(value: String) -> void:
	weather_name = value
	match weather_name:
		"Nublado":
			environment.ambient_light_energy = 0.48
			environment.fog_enabled = true
			environment.fog_light_color = Color(0.48, 0.49, 0.49)
			environment.fog_density = 0.006
			sun.light_energy = 0.62
		"Neblina":
			environment.ambient_light_energy = 0.55
			environment.fog_enabled = true
			environment.fog_light_color = Color(0.68, 0.63, 0.55)
			environment.fog_density = 0.018
			sun.light_energy = 0.52
		"Chuva leve":
			environment.ambient_light_energy = 0.42
			environment.fog_enabled = true
			environment.fog_light_color = Color(0.35, 0.40, 0.46)
			environment.fog_density = 0.009
			sun.light_energy = 0.38
		_:
			environment.ambient_light_energy = 0.72
			environment.fog_enabled = false
			sun.light_energy = 1.0
	weather_changed.emit(weather_name)
