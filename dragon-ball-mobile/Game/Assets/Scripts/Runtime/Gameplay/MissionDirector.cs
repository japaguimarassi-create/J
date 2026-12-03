using System;
using System.Collections.Generic;
using FracturedDestiny.Timeline;
using UnityEngine;

namespace FracturedDestiny
{
    public sealed class MissionDirector : MonoBehaviour
    {
        private const string ActiveTimelineKey = "FracturedDestiny.ActiveTimeline";
        private const string MainTimelineId = "earth-training-main";
        private readonly List<CombatHealth> enemies = new List<CombatHealth>();
        private PlayerProgression progression;
        private TimelineEngine timeline;
        private int defeatedCount;
        private bool completed;
        private bool branchChosen;
        private string activeTimelineId = MainTimelineId;
        private string selectedBranchId = string.Empty;

        public int DefeatedCount => defeatedCount;
        public int EnemyCount => enemies.Count;
        public bool IsComplete => completed;
        public bool HasBranchChoice => branchChosen;
        public string ActiveTimelineId => activeTimelineId;
        public string SelectedBranchId => selectedBranchId;
        public string MissionTitle => "First Contact";
        public event Action MissionCompleted;

        public void Initialize(CombatHealth[] enemyHealth, PlayerProgression playerProgression)
        {
            progression = playerProgression;
            enemies.Clear();

            if (enemyHealth != null)
            {
                for (var i = 0; i < enemyHealth.Length; i++)
                {
                    var health = enemyHealth[i];
                    if (health == null)
                        continue;

                    enemies.Add(health);
                    health.Died += OnEnemyDefeated;
                }
            }

            TimelineState loadedState;
            string loadError;
            activeTimelineId = PlayerPrefs.GetString(ActiveTimelineKey, MainTimelineId);

            if (!TimelineSaveService.TryLoad(activeTimelineId, out loadedState, out loadError))
            {
                activeTimelineId = MainTimelineId;
                if (!TimelineSaveService.TryLoad(activeTimelineId, out loadedState, out loadError))
                    loadedState = null;

                PlayerPrefs.SetString(ActiveTimelineKey, activeTimelineId);
                PlayerPrefs.Save();
            }

            if (loadedState == null)
            {
                timeline = new TimelineEngine(new TimelineState
                {
                    timelineId = MainTimelineId,
                    continuityId = "fractured-destiny-original-continuity"
                });
                activeTimelineId = MainTimelineId;
            }
            else
            {
                timeline = new TimelineEngine(loadedState);
                branchChosen = loadedState.HasEvent("first_contact_aftermath_choice");
                if (branchChosen)
                {
                    for (var i = loadedState.events.Count - 1; i >= 0; i--)
                    {
                        var record = loadedState.events[i];
                        if (record != null && record.eventId == "first_contact_aftermath_choice")
                        {
                            selectedBranchId = record.choiceId;
                            break;
                        }
                    }
                }

                if (loadedState.HasEvent("first_contact_training_cleared"))
                    RestoreComplete(true);
            }
        }

        private void OnEnemyDefeated(CombatHealth enemy)
        {
            if (completed || enemy == null)
                return;

            defeatedCount++;
            if (progression != null)
                progression.AddExperience(25);

            if (defeatedCount >= enemies.Count)
                CompleteMission();
        }

        private void CompleteMission()
        {
            if (completed)
                return;

            completed = true;
            if (progression != null)
                progression.AddExperience(75);

            if (timeline != null)
            {
                var result = timeline.TryApply(new TimelineEventDefinition
                {
                    eventId = "first_contact_training_cleared",
                    setFlags = new List<TimelineFlag>
                    {
                        new TimelineFlag("earth_training_complete", true),
                        new TimelineFlag("first_contact_reward_unlocked", true)
                    }
                }, "defeat_all_training_raiders");

                if (!result.Success)
                    Debug.LogWarning("Timeline event was not applied: " + result.Message);

                string saveError;
                if (!TimelineSaveService.Save(timeline.State, out saveError))
                    Debug.LogWarning("Timeline save failed: " + saveError);
            }

            Debug.Log("Mission complete: First Contact. Reward: 75 XP.");
            MissionCompleted?.Invoke();
        }

        private void ChooseBranch(string choiceId)
        {
            if (!completed || branchChosen || timeline == null)
                return;
            if (choiceId != "protect-survivors" && choiceId != "pursue-raiders")
                return;

            var branchId = "earth-training-" + choiceId;
            var fork = timeline.Fork(branchId, timeline.State.continuityId);
            var branchEngine = new TimelineEngine(fork);
            var result = branchEngine.TryApply(new TimelineEventDefinition
            {
                eventId = "first_contact_aftermath_choice",
                requiredFlags = new List<string> { "earth_training_complete" },
                setFlags = new List<TimelineFlag>
                {
                    new TimelineFlag("branch_" + choiceId, true)
                }
            }, choiceId);

            if (!result.Success)
            {
                Debug.LogWarning("Timeline branch was not created: " + result.Message);
                return;
            }

            string saveError;
            if (!TimelineSaveService.Save(branchEngine.State, out saveError))
            {
                Debug.LogWarning("Timeline branch save failed: " + saveError);
                return;
            }

            timeline = branchEngine;
            activeTimelineId = branchId;
            selectedBranchId = choiceId;
            branchChosen = true;
            PlayerPrefs.SetString(ActiveTimelineKey, activeTimelineId);
            PlayerPrefs.Save();
            Debug.Log("Timeline branch selected: " + choiceId);
        }

        public void RestoreComplete(bool value)
        {
            if (!value || completed)
                return;

            completed = true;
            defeatedCount = enemies.Count;
            EnsureCompletionEvent();
            for (var i = 0; i < enemies.Count; i++)
            {
                var health = enemies[i];
                if (health == null)
                    continue;

                health.Died -= OnEnemyDefeated;
                health.KillSilently();
                var brain = health.GetComponent<EnemyBrain>();
                if (brain != null)
                    brain.enabled = false;
                var motor = health.GetComponent<CharacterController>();
                if (motor != null)
                    motor.enabled = false;
            }
        }

        private void EnsureCompletionEvent()
        {
            if (timeline == null || timeline.State.HasEvent("first_contact_training_cleared"))
                return;

            var result = timeline.TryApply(new TimelineEventDefinition
            {
                eventId = "first_contact_training_cleared",
                setFlags = new List<TimelineFlag>
                {
                    new TimelineFlag("earth_training_complete", true),
                    new TimelineFlag("first_contact_reward_unlocked", true)
                }
            }, "restored_from_profile");

            if (!result.Success)
            {
                Debug.LogWarning("Could not reconcile mission and timeline saves: " + result.Message);
                return;
            }

            string saveError;
            if (!TimelineSaveService.Save(timeline.State, out saveError))
                Debug.LogWarning("Could not save reconciled timeline: " + saveError);
        }

        private void OnGUI()
        {
            if (!completed || branchChosen)
                return;

            var width = Mathf.Min(470f, Screen.width - 36f);
            var height = 148f;
            var left = (Screen.width - width) * 0.5f;
            var top = (Screen.height - height) * 0.5f;
            GUI.Box(new Rect(left, top, width, height), "FIRST CONTACT — TIMELINE CHOICE");
            GUI.Label(new Rect(left + 14f, top + 30f, width - 28f, 34f),
                "The raiders have fallen. What should happen next?");

            var buttonWidth = (width - 42f) * 0.5f;
            if (GUI.Button(new Rect(left + 14f, top + 82f, buttonWidth, 44f), "PROTECT SURVIVORS"))
                ChooseBranch("protect-survivors");
            if (GUI.Button(new Rect(left + 28f + buttonWidth, top + 82f, buttonWidth, 44f), "PURSUE RAIDERS"))
                ChooseBranch("pursue-raiders");
        }

        private void OnDestroy()
        {
            for (var i = 0; i < enemies.Count; i++)
                if (enemies[i] != null)
                    enemies[i].Died -= OnEnemyDefeated;
        }
    }
}