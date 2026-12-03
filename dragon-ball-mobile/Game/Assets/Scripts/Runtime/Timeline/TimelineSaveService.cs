using System;
using System.IO;
using UnityEngine;

namespace FracturedDestiny.Timeline
{
    public static class TimelineSaveService
    {
        private const int CurrentSchemaVersion = 1;
        private const string SaveDirectoryName = "Timelines";

        public static bool Save(TimelineState state, out string error)
        {
            error = null;
            if (!ValidateState(state, out error))
                return false;

            var directory = Path.Combine(Application.persistentDataPath, SaveDirectoryName);
            var path = Path.Combine(directory, SafeFileName(state.timelineId) + ".json");
            var temporaryPath = path + ".tmp";
            var backupPath = path + ".bak";

            try
            {
                Directory.CreateDirectory(directory);
                File.WriteAllText(temporaryPath, JsonUtility.ToJson(state, true));

                var verification = JsonUtility.FromJson<TimelineState>(File.ReadAllText(temporaryPath));
                if (!ValidateState(verification, out error) || verification.timelineId != state.timelineId)
                {
                    TryDelete(temporaryPath);
                    error = "Save verification failed: " + error;
                    return false;
                }

                if (File.Exists(path))
                    File.Copy(path, backupPath, true);
                if (File.Exists(path))
                    File.Delete(path);
                File.Move(temporaryPath, path);
                return true;
            }
            catch (Exception exception)
            {
                error = exception.Message;
                TryDelete(temporaryPath);
                return false;
            }
        }

        public static bool TryLoad(string timelineId, out TimelineState state, out string error)
        {
            state = null;
            error = null;
            if (string.IsNullOrWhiteSpace(timelineId))
            {
                error = "Timeline ID is required.";
                return false;
            }

            var path = Path.Combine(Application.persistentDataPath, SaveDirectoryName, SafeFileName(timelineId) + ".json");
            var backupPath = path + ".bak";

            if (TryRead(path, timelineId, out state, out error))
                return true;

            var primaryError = error;
            if (TryRead(backupPath, timelineId, out state, out error))
            {
                error = "Primary save was invalid; backup restored. " + primaryError;
                return true;
            }

            error = "Primary and backup saves failed. Primary: " + primaryError + " Backup: " + error;
            state = null;
            return false;
        }

        private static bool TryRead(string path, string expectedId, out TimelineState state, out string error)
        {
            state = null;
            error = null;
            try
            {
                if (!File.Exists(path))
                {
                    error = "Save file does not exist: " + Path.GetFileName(path);
                    return false;
                }

                state = JsonUtility.FromJson<TimelineState>(File.ReadAllText(path));
                if (!ValidateState(state, out error) || state.timelineId != expectedId)
                {
                    state = null;
                    if (string.IsNullOrEmpty(error))
                        error = "Save timeline ID mismatch.";
                    return false;
                }
                return true;
            }
            catch (Exception exception)
            {
                error = exception.Message;
                state = null;
                return false;
            }
        }

        private static bool ValidateState(TimelineState state, out string error)
        {
            error = null;
            if (state == null)
            {
                error = "Timeline state is null.";
                return false;
            }
            if (state.schemaVersion != CurrentSchemaVersion)
            {
                error = "Unsupported timeline schema.";
                return false;
            }
            if (string.IsNullOrWhiteSpace(state.timelineId) || string.IsNullOrWhiteSpace(state.continuityId))
            {
                error = "Timeline and continuity IDs are required.";
                return false;
            }
            if (state.flags == null || state.events == null)
            {
                error = "Timeline collections are missing.";
                return false;
            }
            return true;
        }

        private static string SafeFileName(string value)
        {
            foreach (var invalid in Path.GetInvalidFileNameChars())
                value = value.Replace(invalid, '_');
            return value.Replace("/", "_").Replace("\\", "_");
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