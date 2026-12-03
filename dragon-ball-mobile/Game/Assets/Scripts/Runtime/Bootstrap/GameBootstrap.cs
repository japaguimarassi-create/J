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
            MaterialCache.Target = CreateMaterial("Target", new Color(0.72f, 0.25f, 0.18f));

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
            player.transform.position = Vector3.zero;
            var characterController = player.AddComponent<CharacterController>();
            characterController.height = 2f;
            characterController.radius = 0.42f;
            characterController.center = new Vector3(0f, 1f, 0f);
            characterController.stepOffset = 0.3f;
            characterController.slopeLimit = 45f;

            var visual = GameObject.CreatePrimitive(PrimitiveType.Capsule);
            visual.name = "TemporaryCharacterVisual";
            visual.transform.SetParent(player.transform, false);
            visual.transform.localPosition = new Vector3(0f, 1f, 0f);
            visual.transform.localScale = new Vector3(0.82f, 1f, 0.82f);
            Destroy(visual.GetComponent<Collider>());
            visual.GetComponent<Renderer>().sharedMaterial = MaterialCache.Player;

            var input = gameObject.AddComponent<MobileInputReader>();
            var combat = player.AddComponent<CombatController>();
            var motor = player.AddComponent<MobilePlayerController>();
            motor.Initialize(input, combat);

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

            CreateTarget(new Vector3(5f, 1f, 9f), "Training Target");
            CreateTarget(new Vector3(-7f, 1f, 14f), "Training Target 2");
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

        private static void CreateTarget(Vector3 position, string objectName)
        {
            var target = GameObject.CreatePrimitive(PrimitiveType.Capsule);
            target.name = objectName;
            target.transform.position = position;
            target.transform.localScale = new Vector3(0.8f, 1.1f, 0.8f);
            target.GetComponent<Renderer>().sharedMaterial = MaterialCache.Target;
        }

        private static Material CreateMaterial(string key, Color color)
        {
            var shader = Shader.Find("Universal Render Pipeline/Lit");
            if (shader == null)
                shader = Shader.Find("Standard");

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
