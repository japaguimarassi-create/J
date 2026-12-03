using System.IO;
using FracturedDestiny;
using UnityEditor;
using UnityEditor.Build;
using UnityEditor.Build.Reporting;
using UnityEditor.SceneManagement;
using UnityEngine;

namespace FracturedDestiny.Editor
{
    public static class AndroidBuild
    {
        private const string ScenePath = "Assets/Scenes/MobilePrototype.unity";
        private const string OutputPath = "Builds/Android/FracturedDestiny-Mobile-Alpha.apk";

        [MenuItem("Fractured Destiny/Generate Mobile Prototype Scene")]
        public static void GeneratePrototypeScene()
        {
            Directory.CreateDirectory("Assets/Scenes");
            var scene = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);
            var bootstrap = new GameObject("GameBootstrap");
            bootstrap.AddComponent<GameBootstrap>();
            EditorSceneManager.SaveScene(scene, ScenePath);
            EditorBuildSettings.scenes = new[]
            {
                new EditorBuildSettingsScene(ScenePath, true)
            };
            AssetDatabase.Refresh();
            Debug.Log("Mobile prototype scene generated: " + ScenePath);
        }

        public static void PerformBuild()
        {
            if (!File.Exists(ScenePath))
                GeneratePrototypeScene();

            if (!EditorUserBuildSettings.SwitchActiveBuildTarget(BuildTargetGroup.Android, BuildTarget.Android))
                throw new BuildFailedException("Could not switch the active build target to Android.");

            PlayerSettings.productName = "Fractured Destiny Mobile";
            PlayerSettings.companyName = "Fractured Destiny";
            PlayerSettings.applicationIdentifier = "com.fractureddestiny.mobile";
            PlayerSettings.Android.minSdkVersion = AndroidSdkVersions.AndroidApiLevel25;
            PlayerSettings.Android.targetArchitectures = AndroidArchitecture.ARM64;
            PlayerSettings.SetScriptingBackend(NamedBuildTarget.Android, ScriptingImplementation.IL2CPP);
            PlayerSettings.SetManagedStrippingLevel(NamedBuildTarget.Android, ManagedStrippingLevel.Medium);
            EditorUserBuildSettings.buildAppBundle = false;

            Directory.CreateDirectory(Path.GetDirectoryName(OutputPath));
            EditorBuildSettings.scenes = new[]
            {
                new EditorBuildSettingsScene(ScenePath, true)
            };

            var options = new BuildPlayerOptions
            {
                scenes = new[] { ScenePath },
                locationPathName = OutputPath,
                target = BuildTarget.Android,
                options = BuildOptions.None
            };

            var report = BuildPipeline.BuildPlayer(options);
            if (report.summary.result != BuildResult.Succeeded)
            {
                throw new BuildFailedException(
                    "Android build failed: " + report.summary.result +
                    " | errors: " + report.summary.totalErrors);
            }

            Debug.Log("Android APK created: " + OutputPath);
        }
    }
}
