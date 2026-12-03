using System;
using UnityEngine;

namespace FracturedDestiny
{
    public sealed class CombatHealth : MonoBehaviour
    {
        [SerializeField] private float maxHealth = 100f;
        [SerializeField] private float guardDamageMultiplier = 0.35f;

        public float MaxHealth => maxHealth;
        public float CurrentHealth { get; private set; }
        public bool IsDead { get; private set; }
        public bool IsGuarding { get; private set; }

        public event Action<CombatHealth, float> Damaged;
        public event Action<CombatHealth> Died;

        private void Awake()
        {
            CurrentHealth = Mathf.Max(1f, maxHealth);
        }

        public void Configure(float health)
        {
            maxHealth = Mathf.Max(1f, health);
            CurrentHealth = maxHealth;
            IsDead = false;
        }

        public float ApplyDamage(float amount, GameObject source, Vector3 direction)
        {
            if (IsDead || amount <= 0f)
                return 0f;

            var applied = amount * (IsGuarding ? guardDamageMultiplier : 1f);
            CurrentHealth = Mathf.Max(0f, CurrentHealth - applied);
            Damaged?.Invoke(this, applied);

            if (CurrentHealth <= 0f)
            {
                IsDead = true;
                IsGuarding = false;
                Died?.Invoke(this);
            }

            return applied;
        }

        public void SetGuarding(bool guarding)
        {
            IsGuarding = guarding && !IsDead;
        }

        public void Restore(float value)
        {
            CurrentHealth = Mathf.Clamp(value, 0f, maxHealth);
            IsDead = CurrentHealth <= 0f;
            if (IsDead)
                IsGuarding = false;
        }

        public void KillSilently()
        {
            CurrentHealth = 0f;
            IsDead = true;
            IsGuarding = false;
        }
    }
}