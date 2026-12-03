using System.IO;
using UnityEditor;
using UnityEngine;

namespace FracturedDestiny.Editor
{
    public sealed class FracturedFighterAssetPostprocessor : AssetPostprocessor
    {
        private const string ModelPath = "Assets/Art/Generated/FracturedFighter.glb";
        private const string PrefabFolder = "Assets/Resources";
        private const string PrefabPath = PrefabFolder + "/FracturedFighter.prefab";

        private static void OnPostprocessAllAssets(
            string[] importedAssets,
            string[] deletedAssets,
            string[] movedAssets,
            string[] movedFromAssetPaths)
        {
            for (var i = 0; i < importedAssets.Length; i++)
            {
                if (importedAssets[i] == ModelPath)
                {
                    EditorApplication.delayCall += GeneratePlayerPrefab;
                    return;
                }
            }
        }

        [MenuItem("Fractured Destiny/Generate Original Fighter Prefab")]
        public static void GeneratePlayerPrefab()
        {
            var source = AssetDatabase.LoadAssetAtPath<GameObject>(ModelPath);
            if (source == null)
            {
                Debug.LogWarning("Generated fighter GLB is not imported yet: " + ModelPath);
                return;
            }

            Directory.CreateDirectory(PrefabFolder);
            var instance = PrefabUtility.InstantiatePrefab(source) as GameObject;
            if (instance == null)
            {
                Debug.LogError("Unity glTFast could not instantiate the generated fighter asset.");
                return;
            }

            instance.name = "FracturedFighter";
            instance.transform.SetPositionAndRotation(Vector3.zero, Quaternion.identity);
            instance.transform.localScale = Vector3.one;

            try
            {
                var saved = PrefabUtility.SaveAsPrefabAsset(instance, PrefabPath);
                if (saved == null)
                {
                    Debug.LogError("Could not save the generated fighter prefab.");
                    return;
                }

                AssetDatabase.SaveAssets();
                AssetDatabase.Refresh();
                Debug.Log("Generated original fighter prefab: " + PrefabPath);
            }
            finally
            {
                Object.DestroyImmediate(instance);
            }
        }
    }
}