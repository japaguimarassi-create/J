using UnityEngine;

namespace FracturedDestiny
{
    public sealed class CameraFollow : MonoBehaviour
    {
        [SerializeField] private Vector3 offset = new Vector3(0f, 4.2f, -7.5f);
        [SerializeField] private float smoothSpeed = 9f;
        [SerializeField] private float lookHeight = 1.2f;
        [SerializeField] private float lookSensitivity = 0.18f;
        [SerializeField] private float minimumPitch = -5f;
        [SerializeField] private float maximumPitch = 58f;

        private Transform target;
        private float yaw;
        private float pitch = 12f;

        public void Initialize(Transform followTarget)
        {
            target = followTarget;
            if (target != null)
                yaw = target.eulerAngles.y;
        }

        public void AddLook(Vector2 delta)
        {
            yaw += delta.x * lookSensitivity;
            pitch = Mathf.Clamp(pitch - delta.y * lookSensitivity, minimumPitch, maximumPitch);
        }

        private void LateUpdate()
        {
            if (target == null)
                return;

            var orbit = Quaternion.Euler(pitch, yaw, 0f);
            var desiredPosition = target.position + orbit * offset;
            transform.position = Vector3.Lerp(
                transform.position,
                desiredPosition,
                1f - Mathf.Exp(-smoothSpeed * Time.deltaTime));

            var lookPoint = target.position + Vector3.up * lookHeight;
            var direction = lookPoint - transform.position;
            if (direction.sqrMagnitude > 0.001f)
                transform.rotation = Quaternion.LookRotation(direction, Vector3.up);
        }
    }
}