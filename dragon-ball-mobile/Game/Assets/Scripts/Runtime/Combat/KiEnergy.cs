using UnityEngine;

namespace FracturedDestiny
{
    public sealed class KiEnergy : MonoBehaviour
    {
        [SerializeField] private float maxKi = 100f;
        [SerializeField] private float regenerationPerSecond = 8f;

        public float MaxKi => maxKi;
        public float CurrentKi { get; private set; }

        private void Awake()
        {
            CurrentKi = Mathf.Max(0f, maxKi);
        }

        private void Update()
        {
            if (CurrentKi < maxKi)
                CurrentKi = Mathf.Min(maxKi, CurrentKi + regenerationPerSecond * Time.deltaTime);
        }

        public void Configure(float capacity, float regeneration)
        {
            maxKi = Mathf.Max(1f, capacity);
            regenerationPerSecond = Mathf.Max(0f, regeneration);
            CurrentKi = maxKi;
        }

        public bool TrySpend(float amount)
        {
            if (amount <= 0f)
                return true;
            if (CurrentKi + 0.001f < amount)
                return false;

            CurrentKi = Mathf.Max(0f, CurrentKi - amount);
            return true;
        }

        public void Restore(float value)
        {
            CurrentKi = Mathf.Clamp(value, 0f, maxKi);
        }
    }
}