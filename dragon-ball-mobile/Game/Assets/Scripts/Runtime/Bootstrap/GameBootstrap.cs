using System.Collections.Generic;
using UnityEngine;

namespace FracturedDestiny
{
    public sealed class GameBootstrap : MonoBehaviour
    {
        private void Awake()
        {
            QualityBootstrap.Apply();
            CreateWorld();
        }

        private void CreateWorld()
        {
            MaterialCache.Ground = CreateMaterial("Ground", new Color(0.19f, 0.28f, 0.22f));
            MaterialCache.Rock = CreateMaterial("Rock", new Color(0.31f, 0.34f, 0.37f));
            MaterialCache.Player = CreateMaterial("Player", new Color(0.14f, 0.42f, 0.92f));
            MaterialCache.Target = CreateMaterial("Raider", new Color(0.72f, 0.25f, 0.18f));

            var ground = GameObject.CreatePrimitive(PrimitiveType.Plane);
            ground.name = "PrototypeGround";
            ground.transform.localScale = new Vector3(12f, 1f, 12f);
            ground.GetComponent<Renderer>().sharedMaterial = MaterialCache.Ground;

            CreateRock(new Vector3(-19f, 4f, 13f), new Vector3(13f, 9f, 10f));
            CreateRock(new Vector3(18f, 5f, 19f), new Vector3(15f, 11f, 12f));
            CreateRock(new Vector3(-24f, 6f, -18f), new Vector3(18f, 13f, 15f));
            CreateRock(new Vector3(24f, 7f, -20f), new Vector3(17f, 15f, 14f));
            CreateRock(new Vector3(0f, 2f, 34f), new Vector3(22f, 5f, 12f));

            var player = new GameObject("PlayerPrototype");
            player.tag = "Player";
            player.transform.position = Vector3.zero;

            var characterController = player.AddComponent<CharacterController>();
            characterController.height = 2.2f;
            characterController.radius = 0.42f;
            characterController.center = new Vector3(0f, 1.1f, 0f);
            characterController.stepOffset = 0.3f;
            characterController.slopeLimit = 45f;

            var fighterPrefab = Resources.Load<GameObject>("FracturedFighter");
            if (fighterPrefab != null)
            {
                var fighterVisual = Instantiate(fighterPrefab, player.transform, false);
                fighterVisual.name = "FracturedFighter";
                fighterVisual.transform.localPosition = Vector3.zero;
                fighterVisual.transform.localRotation = Quaternion.Euler(0f, 180f, 0f);
                fighterVisual.transform.localScale = Vector3.one;
            }
            else
            {
                var visual = GameObject.CreatePrimitive(PrimitiveType.Capsule);
                visual.name = "TemporaryCharacterVisual";
                visual.transform.SetParent(player.transform, false);
                visual.transform.localPosition = new Vector3(0f, 1.1f, 0f);
                visual.transform.localScale = new Vector3(0.82f, 1.1f, 0.82f);
                Destroy(visual.GetComponent<Collider>());
                visual.GetComponent<Renderer>().sharedMaterial = MaterialCache.Player;
            }

            var input = gameObject.AddComponent<MobileInputReader>();
            var playerHealth = player.AddComponent<CombatHealth>();
            playerHealth.Configure(180f);
            var ki = player.AddComponent<KiEnergy>();
            ki.Configure(100f, 9f);
            var progression = player.AddComponent<PlayerProgression>();
            var respawn = player.AddComponent<PlayerRespawnController>();
            respawn.Initialize(playerHealth, ki);

            var combat = player.AddComponent<CombatController>();
            combat.Initialize(playerHealth, ki);
            var motor = player.AddComponent<MobilePlayerController>();
            motor.Initialize(input, combat);

            var enemies = new List<CombatHealth>
            {
                CreateEnemy(new Vector3(5f, 0f, 9f), "Raider Alpha", player.transform, playerHealth),
                CreateEnemy(new Vector3(-7f, 0f, 14f), "Raider Beta", player.transform, playerHealth),
                CreateEnemy(new Vector3(1f, 0f, 24f), "Raider Gamma", player.transform, playerHealth)
            };

            var mission = gameObject.AddComponent<MissionDirector>();
            mission.Initialize(enemies.ToArray(), progression);

            var save = player.AddComponent<PlayerSaveController>();
            save.Initialize(player.transform, playerHealth, ki, progression, mission);

            var hud = gameObject.AddComponent<CombatHud>();
            hud.Initialize(playerHealth, ki, progression, mission, save);

            var cameraObject = new GameObject("Main Camera");
            cameraObject.tag = "MainCamera";
            var camera = cameraObject.AddComponent<Camera>();
            camera.fieldOfView = 64f;
            camera.nearClipPlane = 0.08f;
            camera.farClipPlane = 220f;
            cameraObject.AddComponent<AudioListener>();
            cameraObject.AddComponent<CameraFollow>().Initialize(player.transform);

            var lightObject = new GameObject("Sun");
            lightObject.transform.rotation = Quaternion.Euler(48f, -32f, 0f);
            var light = lightObject.AddComponent<Light>();
            light.type = LightType.Directional;
            light.intensity = 1.15f;
            light.shadows = QualitySettings.shadows == ShadowQuality.Disable
                ? LightShadows.None
                : LightShadows.Hard;
        }

        private static CombatHealth CreateEnemy(
            Vector3 position,
            string objectName,
            Transform player,
            CombatHealth playerHealth)
        {
            var enemy = new GameObject(objectName);
            enemy.transform.position = position;

            var controller = enemy.AddComponent<CharacterController>();
            controller.height = 2f;
            controller.radius = 0.42f;
            controller.center = new Vector3(0f, 1f, 0f);
            controller.stepOffset = 0.25f;

            var visual = GameObject.CreatePrimitive(PrimitiveType.Capsule);
            visual.name = "RaiderVisual";
            visual.transform.SetParent(enemy.transform, false);
            visual.transform.localPosition = new Vector3(0f, 1f, 0f);
            visual.transform.localScale = new Vector3(0.86f, 1f, 0.86f);
            Destroy(visual.GetComponent<Collider>());
            visual.GetComponent<Renderer>().sharedMaterial = MaterialCache.Target;

            var health = enemy.AddComponent<CombatHealth>();
            health.Configure(75f);
            enemy.AddComponent<EnemyBrain>().Initialize(player, playerHealth);
            return health;
        }

        private static void CreateRock(Vector3 position, Vector3 scale)
        {
            var rock = GameObject.CreatePrimitive(PrimitiveType.Sphere);
            rock.name = "EnvironmentRock";
            rock.transform.position = position;
            rock.transform.localScale = scale;
            rock.GetComponent<Renderer>().sharedMaterial = MaterialCache.Rock;
            Destroy(rock.GetComponent<Collider>());
        }

        private static Material CreateMaterial(string key, Color color)
        {
            var shader = Shader.Find("Universal Render Pipeline/Lit");
            if (shader == null)
                shader = Shader.Find("Standard");
            if (shader == null)
                shader = Shader.Find("Unlit/Color");

            var material = new Material(shader);
            material.name = key;
            if (material.HasProperty("_BaseColor"))
                material.SetColor("_BaseColor", color);
            if (material.HasProperty("_Color"))
                material.SetColor("_Color", color);
            return material;
        }
    }

    internal static class MaterialCache
    {
        public static Material Ground;
        public static Material Rock;
        public static Material Player;
        public static Material Target;
    }
}