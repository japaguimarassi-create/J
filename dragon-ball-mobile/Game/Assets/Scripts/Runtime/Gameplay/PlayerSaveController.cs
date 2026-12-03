using System;
using System.IO;
using UnityEngine;

namespace FracturedDestiny
{
    public sealed class PlayerSaveController : MonoBehaviour
    {
        [Serializable]
        private sealed class SaveData
        {
            public int schemaVersion = 1;
            public Vector3 position;
            public float health;
            public float ki;
            public int level;
            public int experience;
            public bool missionComplete;
        }

        private const int CurrentSchemaVersion = 1;
        private const float AutosaveInterval = 30f;
        private string savePath;
        private CombatHealth health;
        private KiEnergy energy;
        private PlayerProgression progression;
        private MissionDirector mission;
        private Transform player;
        private float autosaveTimer;

        public string LastSaveMessage { get; private set; } = "Not saved yet";

        public void Initialize(
            Transform playerTransform,
            CombatHealth playerHealth,
            KiEnergy playerEnergy,
            PlayerProgression playerProgression,
            MissionDirector missionDirector)
        {
            player = playerTransform;
            health = playerHealth;
            energy = playerEnergy;
            progression = playerProgression;
            mission = missionDirector;
            savePath = Path.Combine(Application.persistentDataPath, "fractured-destiny-save.json");

            if (mission != null)
                mission.MissionCompleted += HandleMissionCompleted;
            Load();
        }

        private void Update()
        {
            autosaveTimer += Time.unscaledDeltaTime;
            if (autosaveTimer >= AutosaveInterval)
            {
                autosaveTimer = 0f;
                SaveNow();
            }
        }

        public bool SaveNow()
        {
            if (player == null || health == null || energy == null || progression == null || string.IsNullOrEmpty(savePath))
            {
                LastSaveMessage = "Save unavailable";
                return false;
            }

            var data = new SaveData
            {
                position = player.position,
                health = health.CurrentHealth,
                ki = energy.CurrentKi,
                level = progression.Level,
                experience = progression.Experience,
                missionComplete = mission != null && mission.IsComplete
            };

            var temporaryPath = savePath + ".tmp";
            var backupPath = savePath + ".bak";

            try
            {
                var directory = Path.GetDirectoryName(savePath);
                if (!string.IsNullOrEmpty(directory))
                    Directory.CreateDirectory(directory);

                File.WriteAllText(temporaryPath, JsonUtility.ToJson(data, true));
                var check = JsonUtility.FromJson<SaveData>(File.ReadAllText(temporaryPath));
                if (!IsValid(check))
                    throw new InvalidDataException("Save verification failed.");

                if (File.Exists(savePath))
                    File.Copy(savePath, backupPath, true);
                if (File.Exists(savePath))
                    File.Delete(savePath);
                File.Move(temporaryPath, savePath);

                LastSaveMessage = "Saved";
                return true;
            }
            catch (Exception exception)
            {
                LastSaveMessage = "Save failed: " + exception.Message;
                Debug.LogWarning(LastSaveMessage);
                TryDelete(temporaryPath);
                return false;
            }
        }

        private void Load()
        {
            if (string.IsNullOrEmpty(savePath))
                return;
            if (!File.Exists(savePath))
            {
                TryRestoreBackup();
                return;
            }

            try
            {
                var data = JsonUtility.FromJson<SaveData>(File.ReadAllText(savePath));
                if (!IsValid(data))
                    throw new InvalidDataException("Save data is invalid or unsupported.");

                Apply(data);
                LastSaveMessage = "Loaded";
            }
            catch (Exception exception)
            {
                LastSaveMessage = "Load failed: " + exception.Message;
                Debug.LogWarning(LastSaveMessage);
                TryRestoreBackup();
            }
        }

        private void TryRestoreBackup()
        {
            var backupPath = savePath + ".bak";
            if (!File.Exists(backupPath))
                return;

            try
            {
                var data = JsonUtility.FromJson<SaveData>(File.ReadAllText(backupPath));
                if (!IsValid(data))
                    throw new InvalidDataException("Backup data is invalid.");

                Apply(data);
                File.Copy(backupPath, savePath, true);
                LastSaveMessage = "Recovered backup";
            }
            catch (Exception exception)
            {
                LastSaveMessage = "Backup recovery failed: " + exception.Message;
                Debug.LogWarning(LastSaveMessage);
            }
        }

        private void Apply(SaveData data)
        {
            player.position = data.position;
            health.Restore(data.health);
            energy.Restore(data.ki);
            progression.Restore(data.level, data.experience);
            if (mission != null)
                mission.RestoreComplete(data.missionComplete);
        }

        private static bool IsValid(SaveData data)
        {
            return data != null
                && data.schemaVersion == CurrentSchemaVersion
                && IsFinite(data.position.x)
                && IsFinite(data.position.y)
                && IsFinite(data.position.z)
                && IsFinite(data.health)
                && IsFinite(data.ki)
                && data.health >= 0f
                && data.ki >= 0f
                && data.level >= 1
                && data.experience >= 0;
        }

        private static bool IsFinite(float value)
        {
            return !float.IsNaN(value) && !float.IsInfinity(value);
        }

        private void HandleMissionCompleted()
        {
            SaveNow();
        }

        private void OnDestroy()
        {
            if (mission != null)
                mission.MissionCompleted -= HandleMissionCompleted;
        }

        private void OnApplicationPause(bool paused)
        {
            if (paused)
                SaveNow();
        }

        private void OnApplicationQuit()
        {
            SaveNow();
        }

        private static void TryDelete(string path)
        {
            try
            {
                if (File.Exists(path))
                    File.Delete(path);
            }
            catch
            {
            }
        }
    }
}