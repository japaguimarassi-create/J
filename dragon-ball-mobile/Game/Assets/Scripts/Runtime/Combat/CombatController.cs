using UnityEngine;

namespace FracturedDestiny
{
    public sealed class CombatController : MonoBehaviour
    {
        [SerializeField] private float projectileSpeed = 32f;
        [SerializeField] private float projectileLifetime = 2.4f;

        public void FireKi(Vector3 direction)
        {
            var origin = transform.position + Vector3.up * 1.15f + direction.normalized * 0.9f;
            var projectile = GameObject.CreatePrimitive(PrimitiveType.Sphere);
            projectile.name = "PrototypeKiProjectile";
            projectile.transform.position = origin;
            projectile.transform.localScale = Vector3.one * 0.42f;

            var collider = projectile.GetComponent<Collider>();
            if (collider != null)
                Destroy(collider);

            var shader = Shader.Find("Universal Render Pipeline/Lit");
            if (shader == null)
                shader = Shader.Find("Standard");

            var material = new Material(shader);
            var cyan = new Color(0.2f, 0.75f, 1f, 1f);
            if (material.HasProperty("_BaseColor"))
                material.SetColor("_BaseColor", cyan);
            if (material.HasProperty("_Color"))
                material.SetColor("_Color", cyan);
            if (material.HasProperty("_EmissionColor"))
            {
                material.EnableKeyword("_EMISSION");
                material.SetColor("_EmissionColor", cyan * 2.5f);
            }

            projectile.GetComponent<Renderer>().sharedMaterial = material;
            projectile.AddComponent<KiProjectile>().Initialize(
                direction,
                projectileSpeed,
                projectileLifetime);
        }

        public void PerformPrototypeStrike()
        {
            Debug.Log("Prototype strike input received. Production combo and hit-reaction systems are not connected yet.");
        }
    }
}
