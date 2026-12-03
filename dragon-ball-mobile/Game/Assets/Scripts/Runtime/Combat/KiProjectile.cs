using UnityEngine;

namespace FracturedDestiny
{
    public sealed class KiProjectile : MonoBehaviour
    {
        private Vector3 direction;
        private float speed;
        private float remainingLifetime;

        public void Initialize(Vector3 travelDirection, float travelSpeed, float lifetime)
        {
            direction = travelDirection.sqrMagnitude > 0.001f
                ? travelDirection.normalized
                : Vector3.forward;
            speed = Mathf.Max(1f, travelSpeed);
            remainingLifetime = Mathf.Max(0.1f, lifetime);
        }

        private void Update()
        {
            transform.position += direction * (speed * Time.deltaTime);
            remainingLifetime -= Time.deltaTime;
            if (remainingLifetime <= 0f)
                Destroy(gameObject);
        }
    }
}
