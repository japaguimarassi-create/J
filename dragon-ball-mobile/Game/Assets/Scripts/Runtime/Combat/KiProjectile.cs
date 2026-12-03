using UnityEngine;

namespace FracturedDestiny
{
    [RequireComponent(typeof(Rigidbody))]
    [RequireComponent(typeof(SphereCollider))]
    public sealed class KiProjectile : MonoBehaviour
    {
        private Vector3 direction;
        private float speed;
        private float remainingLifetime;
        private float damage;
        private CombatHealth owner;
        private Rigidbody body;
        private bool hasHit;

        public void Initialize(
            Vector3 travelDirection,
            float travelSpeed,
            float lifetime,
            float damageAmount,
            CombatHealth projectileOwner)
        {
            direction = travelDirection.sqrMagnitude > 0.001f
                ? travelDirection.normalized
                : Vector3.forward;
            speed = Mathf.Max(1f, travelSpeed);
            remainingLifetime = Mathf.Max(0.1f, lifetime);
            damage = Mathf.Max(0f, damageAmount);
            owner = projectileOwner;
            body = GetComponent<Rigidbody>();
        }

        private void FixedUpdate()
        {
            if (body != null)
                body.MovePosition(body.position + direction * (speed * Time.fixedDeltaTime));
        }

        private void Update()
        {
            remainingLifetime -= Time.deltaTime;
            if (remainingLifetime <= 0f)
                Destroy(gameObject);
        }

        private void OnTriggerEnter(Collider other)
        {
            if (hasHit || other == null)
                return;

            var target = other.GetComponentInParent<CombatHealth>();
            if (target == null || target.IsDead)
                return;
            if (owner != null && target.transform.root == owner.transform.root)
                return;

            hasHit = true;
            target.ApplyDamage(damage, owner == null ? gameObject : owner.gameObject, direction);
            Destroy(gameObject);
        }
    }
}