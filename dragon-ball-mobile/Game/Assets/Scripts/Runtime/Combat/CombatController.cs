using System.Collections.Generic;
using UnityEngine;

namespace FracturedDestiny
{
    public sealed class CombatController : MonoBehaviour
    {
        [SerializeField] private float projectileSpeed = 32f;
        [SerializeField] private float projectileLifetime = 2.4f;
        [SerializeField] private float projectileCost = 16f;
        [SerializeField] private float projectileDamage = 34f;
        [SerializeField] private float attackDamage = 18f;
        [SerializeField] private float meleeRange = 2.25f;
        [SerializeField] private float attackCooldown = 0.48f;

        private CombatHealth ownerHealth;
        private KiEnergy kiEnergy;
        private float nextAttackTime;
        private float lastAttackTime = -10f;
        private int comboIndex;
        private static Material projectileMaterial;

        public void Initialize(CombatHealth health, KiEnergy energy)
        {
            ownerHealth = health;
            kiEnergy = energy;
        }

        private void Awake()
        {
            if (ownerHealth == null)
                ownerHealth = GetComponent<CombatHealth>();
            if (kiEnergy == null)
                kiEnergy = GetComponent<KiEnergy>();
        }

        public void SetGuarding(bool guarding)
        {
            if (ownerHealth != null)
                ownerHealth.SetGuarding(guarding);
        }

        public void FireKi(Vector3 direction)
        {
            if (ownerHealth == null || ownerHealth.IsDead)
                return;
            if (kiEnergy != null && !kiEnergy.TrySpend(projectileCost))
                return;

            var travelDirection = direction.sqrMagnitude > 0.001f
                ? direction.normalized
                : transform.forward;
            var origin = transform.position + Vector3.up * 1.15f + travelDirection * 0.9f;

            var projectile = GameObject.CreatePrimitive(PrimitiveType.Sphere);
            projectile.name = "KiProjectile";
            projectile.transform.position = origin;
            projectile.transform.rotation = Quaternion.LookRotation(travelDirection);
            projectile.transform.localScale = Vector3.one * 0.42f;

            var sphereCollider = projectile.GetComponent<SphereCollider>();
            sphereCollider.isTrigger = true;

            var body = projectile.AddComponent<Rigidbody>();
            body.useGravity = false;
            body.isKinematic = true;
            body.collisionDetectionMode = CollisionDetectionMode.ContinuousSpeculative;

            var renderer = projectile.GetComponent<Renderer>();
            if (renderer != null)
                renderer.sharedMaterial = GetProjectileMaterial();

            projectile.AddComponent<KiProjectile>().Initialize(
                travelDirection,
                projectileSpeed,
                projectileLifetime,
                projectileDamage,
                ownerHealth);
        }

        public void PerformPrototypeStrike()
        {
            if (ownerHealth == null || ownerHealth.IsDead || Time.time < nextAttackTime)
                return;

            nextAttackTime = Time.time + attackCooldown;
            if (Time.time - lastAttackTime > 1.15f)
                comboIndex = 0;
            comboIndex = Mathf.Min(comboIndex + 1, 3);
            lastAttackTime = Time.time;

            var multiplier = 1f + (comboIndex - 1) * 0.18f;
            var center = transform.position + Vector3.up * 1f + transform.forward * 0.65f;
            var hits = Physics.OverlapSphere(center, meleeRange);
            var damaged = new HashSet<int>();

            for (var i = 0; i < hits.Length; i++)
            {
                var target = hits[i].GetComponentInParent<CombatHealth>();
                if (target == null || target == ownerHealth || target.IsDead)
                    continue;
                if (target.transform.root == transform.root)
                    continue;
                if (!damaged.Add(target.GetInstanceID()))
                    continue;

                var direction = target.transform.position - transform.position;
                if (direction.sqrMagnitude > 0.001f &&
                    Vector3.Dot(transform.forward, direction.normalized) < -0.1f)
                    continue;

                target.ApplyDamage(attackDamage * multiplier, gameObject, transform.forward);
            }
        }

        private static Material GetProjectileMaterial()
        {
            if (projectileMaterial != null)
                return projectileMaterial;

            var shader = Shader.Find("Universal Render Pipeline/Unlit");
            if (shader == null)
                shader = Shader.Find("Unlit/Color");
            if (shader == null)
                shader = Shader.Find("Standard");

            projectileMaterial = new Material(shader);
            projectileMaterial.name = "SharedKiProjectileMaterial";
            var cyan = new Color(0.2f, 0.75f, 1f, 1f);
            if (projectileMaterial.HasProperty("_BaseColor"))
                projectileMaterial.SetColor("_BaseColor", cyan);
            if (projectileMaterial.HasProperty("_Color"))
                projectileMaterial.SetColor("_Color", cyan);
            if (projectileMaterial.HasProperty("_EmissionColor"))
            {
                projectileMaterial.EnableKeyword("_EMISSION");
                projectileMaterial.SetColor("_EmissionColor", cyan * 2.5f);
            }

            return projectileMaterial;
        }

        private void OnDrawGizmosSelected()
        {
            Gizmos.color = Color.cyan;
            Gizmos.DrawWireSphere(
                transform.position + Vector3.up + transform.forward * 0.65f,
                meleeRange);
        }
    }
}