using System;
using System.Collections.Generic;
using FracturedDestiny.Timeline;
using UnityEngine;

namespace FracturedDestiny
{
    public sealed class MissionDirector : MonoBehaviour
    {
        private readonly List<CombatHealth> enemies = new List<CombatHealth>();
        private PlayerProgression progression;
        private TimelineEngine timeline;
        private int defeatedCount;
        private bool completed;

        public int DefeatedCount => defeatedCount;
        public int EnemyCount => enemies.Count;
        public bool IsComplete => completed;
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
            if (TimelineSaveService.TryLoad("earth-training-main", out loadedState, out loadError))
            {
                timeline = new TimelineEngine(loadedState);
                if (loadedState.HasEvent("first_contact_training_cleared"))
                    RestoreComplete(true);
            }
            else
            {
                timeline = new TimelineEngine(new TimelineState
                {
                    timelineId = "earth-training-main",
                    continuityId = "fractured-destiny-original-continuity"
                });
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

        public void RestoreComplete(bool value)
        {
            if (!value || completed)
                return;

            completed = true;
            defeatedCount = enemies.Count;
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

        private void OnDestroy()
        {
            for (var i = 0; i < enemies.Count; i++)
                if (enemies[i] != null)
                    enemies[i].Died -= OnEnemyDefeated;
        }
    }
}