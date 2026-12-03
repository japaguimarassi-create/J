using UnityEngine;

namespace FracturedDestiny
{
    [RequireComponent(typeof(CharacterController))]
    [RequireComponent(typeof(CombatHealth))]
    public sealed class EnemyBrain : MonoBehaviour
    {
        [SerializeField] private float moveSpeed = 3.4f;
        [SerializeField] private float attackDistance = 2.1f;
        [SerializeField] private float attackDamage = 9f;
        [SerializeField] private float attackCooldown = 1.25f;
        [SerializeField] private float turnSpeed = 420f;

        private CharacterController motor;
        private CombatHealth health;
        private Transform target;
        private CombatHealth targetHealth;
        private float nextAttackTime;
        private float verticalVelocity;

        public void Initialize(Transform targetTransform, CombatHealth playerHealth)
        {
            target = targetTransform;
            targetHealth = playerHealth;
            motor = GetComponent<CharacterController>();
            health = GetComponent<CombatHealth>();
        }

        private void Awake()
        {
            motor = GetComponent<CharacterController>();
            health = GetComponent<CombatHealth>();
        }

        private void Update()
        {
            if (health == null || health.IsDead || target == null || targetHealth == null || targetHealth.IsDead)
                return;

            var offset = target.position - transform.position;
            var horizontal = Vector3.ProjectOnPlane(offset, Vector3.up);
            var distance = horizontal.magnitude;

            if (distance > 0.05f)
            {
                var desired = Quaternion.LookRotation(horizontal.normalized, Vector3.up);
                transform.rotation = Quaternion.RotateTowards(transform.rotation, desired, turnSpeed * Time.deltaTime);
            }

            if (distance > attackDistance)
            {
                if (motor.isGrounded && verticalVelocity < 0f)
                    verticalVelocity = -2f;
                verticalVelocity += Physics.gravity.y * Time.deltaTime;
                var movement = horizontal.normalized * moveSpeed;
                movement.y = verticalVelocity;
                motor.Move(movement * Time.deltaTime);
                return;
            }

            if (Time.time >= nextAttackTime)
            {
                nextAttackTime = Time.time + attackCooldown;
                targetHealth.ApplyDamage(attackDamage, gameObject, transform.forward);
            }
        }
    }
}