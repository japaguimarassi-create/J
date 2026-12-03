using UnityEngine;

namespace FracturedDestiny
{
    [RequireComponent(typeof(CharacterController))]
    [RequireComponent(typeof(CombatHealth))]
    public sealed class PlayerRespawnController : MonoBehaviour
    {
        [SerializeField] private float recoveryDelay = 2.25f;
        [SerializeField] private float recoveryHealthRatio = 0.55f;
        [SerializeField] private float recoveryKiRatio = 0.5f;

        private CharacterController motor;
        private CombatHealth health;
        private KiEnergy energy;
        private Vector3 spawnPosition;
        private Quaternion spawnRotation;
        private float respawnAt;
        private bool respawnPending;

        public bool IsRespawning => respawnPending;

        public void Initialize(CombatHealth playerHealth, KiEnergy playerEnergy)
        {
            health = playerHealth;
            energy = playerEnergy;
            spawnPosition = transform.position;
            spawnRotation = transform.rotation;

            if (health != null)
                health.Died += HandleDeath;
        }

        private void Awake()
        {
            motor = GetComponent<CharacterController>();
            if (health == null)
                health = GetComponent<CombatHealth>();
            if (energy == null)
                energy = GetComponent<KiEnergy>();
        }

        private void Update()
        {
            if (health != null && health.IsDead && !respawnPending)
                HandleDeath(health);

            if (respawnPending && Time.time >= respawnAt)
                Respawn();
        }

        private void HandleDeath(CombatHealth deadHealth)
        {
            if (respawnPending)
                return;

            respawnPending = true;
            respawnAt = Time.time + Mathf.Max(0.5f, recoveryDelay);
        }

        private void Respawn()
        {
            if (motor != null)
                motor.enabled = false;

            transform.SetPositionAndRotation(spawnPosition, spawnRotation);

            if (motor != null)
                motor.enabled = true;
            if (health != null)
                health.Restore(health.MaxHealth * recoveryHealthRatio);
            if (energy != null)
                energy.Restore(energy.MaxKi * recoveryKiRatio);

            respawnPending = false;
        }

        private void OnDestroy()
        {
            if (health != null)
                health.Died -= HandleDeath;
        }
    }
}