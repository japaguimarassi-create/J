using UnityEngine;

namespace FracturedDestiny
{
    [RequireComponent(typeof(CharacterController))]
    public sealed class MobilePlayerController : MonoBehaviour
    {
        [SerializeField] private float groundSpeed = 7.5f;
        [SerializeField] private float flightSpeed = 15f;
        [SerializeField] private float rotationSpeed = 540f;
        [SerializeField] private float gravity = -24f;

        private CharacterController characterController;
        private MobileInputReader input;
        private CombatController combat;
        private Transform cameraTransform;
        private CameraFollow cameraFollow;
        private float verticalVelocity;
        private bool isFlying;

        public bool IsFlying => isFlying;

        public void Initialize(MobileInputReader inputReader, CombatController combatController)
        {
            input = inputReader;
            combat = combatController;
            characterController = GetComponent<CharacterController>();
        }

        private void Awake()
        {
            characterController = GetComponent<CharacterController>();
        }

        private void Update()
        {
            if (input == null || characterController == null)
                return;

            if (cameraTransform == null && Camera.main != null)
            {
                cameraTransform = Camera.main.transform;
                cameraFollow = cameraTransform.GetComponent<CameraFollow>();
            }

            if (cameraFollow != null && input.LookDelta.sqrMagnitude > 0.001f)
                cameraFollow.AddLook(input.LookDelta);

            if (input.FlightTogglePressed)
            {
                isFlying = !isFlying;
                verticalVelocity = 0f;
            }

            var cameraForward = cameraTransform != null
                ? Vector3.ProjectOnPlane(cameraTransform.forward, Vector3.up).normalized
                : Vector3.forward;
            var cameraRight = cameraTransform != null
                ? Vector3.ProjectOnPlane(cameraTransform.right, Vector3.up).normalized
                : Vector3.right;

            var moveDirection = cameraRight * input.Move.x + cameraForward * input.Move.y;
            if (moveDirection.sqrMagnitude > 1f)
                moveDirection.Normalize();

            var velocity = moveDirection * (isFlying ? flightSpeed : groundSpeed);
            if (isFlying)
            {
                verticalVelocity = (input.UpHeld ? 1f : 0f) - (input.DownHeld ? 1f : 0f);
                velocity += Vector3.up * verticalVelocity * flightSpeed;
            }
            else
            {
                if (characterController.isGrounded && verticalVelocity < 0f)
                    verticalVelocity = -2f;
                verticalVelocity += gravity * Time.deltaTime;
                velocity.y = verticalVelocity;
            }

            characterController.Move(velocity * Time.deltaTime);

            if (moveDirection.sqrMagnitude > 0.02f)
            {
                var targetRotation = Quaternion.LookRotation(moveDirection, Vector3.up);
                transform.rotation = Quaternion.RotateTowards(
                    transform.rotation,
                    targetRotation,
                    rotationSpeed * Time.deltaTime);
            }

            if (combat != null)
            {
                combat.SetGuarding(input.GuardHeld);
                if (input.KiPressed)
                    combat.FireKi(transform.forward);
                if (input.AttackPressed)
                    combat.PerformPrototypeStrike();
            }
        }
    }
}