using UnityEngine;

namespace FracturedDestiny
{
    public sealed class CombatHud : MonoBehaviour
    {
        private CombatHealth health;
        private KiEnergy energy;
        private PlayerProgression progression;
        private MissionDirector mission;
        private PlayerSaveController save;

        public void Initialize(
            CombatHealth playerHealth,
            KiEnergy playerEnergy,
            PlayerProgression playerProgression,
            MissionDirector missionDirector,
            PlayerSaveController saveController)
        {
            health = playerHealth;
            energy = playerEnergy;
            progression = playerProgression;
            mission = missionDirector;
            save = saveController;
        }

        private void OnGUI()
        {
            var oldColor = GUI.color;
            var scale = Mathf.Clamp(Screen.width / 900f, 0.72f, 1.15f);
            var left = 18f * scale;
            var top = 54f * scale;
            var width = 230f * scale;
            var height = 16f * scale;

            GUI.color = new Color(0.04f, 0.06f, 0.1f, 0.78f);
            GUI.Box(new Rect(left - 7f, top - 9f, width + 18f, 105f * scale), GUIContent.none);

            if (health != null)
            {
                GUI.color = Color.white;
                GUI.Label(new Rect(left, top, width, height), "HP  " +
                    Mathf.CeilToInt(health.CurrentHealth) + " / " + Mathf.CeilToInt(health.MaxHealth));
                DrawBar(new Rect(left, top + height, width, 9f * scale),
                    health.MaxHealth <= 0f ? 0f : health.CurrentHealth / health.MaxHealth,
                    new Color(0.78f, 0.16f, 0.18f, 1f));

                if (health.IsDead)
                    GUI.Label(new Rect(left, top + 21f * scale, width + 70f, height), "RECOVERING...");
            }

            if (energy != null)
            {
                GUI.color = Color.white;
                GUI.Label(new Rect(left, top + 25f * scale, width, height), "KI  " +
                    Mathf.CeilToInt(energy.CurrentKi) + " / " + Mathf.CeilToInt(energy.MaxKi));
                DrawBar(new Rect(left, top + 42f * scale, width, 9f * scale),
                    energy.MaxKi <= 0f ? 0f : energy.CurrentKi / energy.MaxKi,
                    new Color(0.12f, 0.62f, 0.95f, 1f));
            }

            var levelText = progression == null ? "LEVEL 1" :
                "LEVEL " + progression.Level + "  XP " + progression.Experience + "/" + progression.ExperienceToNextLevel;
            GUI.color = Color.white;
            GUI.Label(new Rect(left, top + 57f * scale, width + 45f, height), levelText);

            if (mission != null)
            {
                var objective = mission.IsComplete
                    ? (mission.HasBranchChoice
                        ? "TIMELINE: " + mission.SelectedBranchId
                        : "MISSION COMPLETE  |  Choose an outcome")
                    : "FIRST CONTACT  |  Defeat raiders: " + mission.DefeatedCount + "/" + mission.EnemyCount;
                GUI.Label(new Rect(left, top + 82f * scale, width + 260f, height), objective);
            }

            if (save != null && GUI.Button(new Rect(Screen.width - 112f, 16f, 94f, 34f), "SAVE"))
                save.SaveNow();

            if (save != null)
            {
                GUI.color = new Color(1f, 1f, 1f, 0.8f);
                GUI.Label(new Rect(Screen.width - 190f, 52f, 180f, 24f), save.LastSaveMessage);
            }

            GUI.color = oldColor;
        }

        private static void DrawBar(Rect rect, float value, Color fill)
        {
            var oldColor = GUI.color;
            GUI.color = new Color(0.08f, 0.1f, 0.14f, 0.95f);
            GUI.DrawTexture(rect, Texture2D.whiteTexture);
            GUI.color = fill;
            rect.width *= Mathf.Clamp01(value);
            GUI.DrawTexture(rect, Texture2D.whiteTexture);
            GUI.color = oldColor;
        }
    }
}