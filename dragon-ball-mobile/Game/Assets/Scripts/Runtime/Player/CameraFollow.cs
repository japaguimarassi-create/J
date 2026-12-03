using UnityEngine;

namespace FracturedDestiny
{
    public sealed class CameraFollow : MonoBehaviour
    {
        [SerializeField] private Vector3 offset = new Vector3(0f, 4.2f, -7.5f);
        [SerializeField] private float smoothSpeed = 9f;
        [SerializeField] private float lookHeight = 1.2f;

        private Transform target;

        public void Initialize(Transform followTarget)
        {
            target = followTarget;
        }

        private void LateUpdate()
        {
            if (target == null)
                return;

            var desiredPosition = target.position + target.rotation * offset;
            transform.position = Vector3.Lerp(
                transform.position,
                desiredPosition,
                1f - Mathf.Exp(-smoothSpeed * Time.deltaTime));

            var lookPoint = target.position + Vector3.up * lookHeight;
            transform.rotation = Quaternion.LookRotation(lookPoint - transform.position, Vector3.up);
        }
    }
}
