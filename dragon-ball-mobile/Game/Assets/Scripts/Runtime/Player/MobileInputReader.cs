using UnityEngine;
using UnityEngine.InputSystem;
using UnityEngine.InputSystem.EnhancedTouch;
using EnhancedTouch = UnityEngine.InputSystem.EnhancedTouch.Touch;
using InputTouchPhase = UnityEngine.InputSystem.TouchPhase;

namespace FracturedDestiny
{
    public sealed class MobileInputReader : MonoBehaviour
    {
        private const float JoystickRadius = 105f;
        private int moveTouchId = -1;
        private int lookTouchId = -1;
        private Vector2 moveOrigin;
        private Vector2 lookLastPosition;
        private Vector2 lastMousePosition;
        private bool mouseMoving;

        public Vector2 Move { get; private set; }
        public Vector2 LookDelta { get; private set; }
        public bool AttackPressed { get; private set; }
        public bool KiPressed { get; private set; }
        public bool FlightTogglePressed { get; private set; }
        public bool GuardHeld { get; private set; }
        public bool UpHeld { get; private set; }
        public bool DownHeld { get; private set; }

        private void OnEnable()
        {
            EnhancedTouchSupport.Enable();
        }

        private void OnDisable()
        {
            EnhancedTouchSupport.Disable();
            moveTouchId = -1;
            lookTouchId = -1;
            Move = Vector2.zero;
            LookDelta = Vector2.zero;
        }

        private void Update()
        {
            AttackPressed = false;
            KiPressed = false;
            FlightTogglePressed = false;
            GuardHeld = false;
            UpHeld = false;
            DownHeld = false;
            LookDelta = Vector2.zero;

            if (EnhancedTouch.activeTouches.Count > 0)
                ReadTouches();
            else
                ReadMouseForEditor();
        }

        private void ReadTouches()
        {
            var touches = EnhancedTouch.activeTouches;
            for (var i = 0; i < touches.Count; i++)
            {
                var touch = touches[i];
                var point = touch.screenPosition;

                if (touch.phase == InputTouchPhase.Began)
                {
                    if (Inside(point, 0.17f, 0.18f, 0.32f, 0.34f))
                    {
                        moveTouchId = touch.touchId;
                        moveOrigin = point;
                    }
                    else
                    {
                        ReadButtonDown(point);
                        if (IsLookZone(point))
                        {
                            lookTouchId = touch.touchId;
                            lookLastPosition = point;
                        }
                    }
                }

                if (touch.touchId == moveTouchId)
                {
                    if (touch.phase == InputTouchPhase.Ended || touch.phase == InputTouchPhase.Canceled)
                    {
                        moveTouchId = -1;
                        Move = Vector2.zero;
                    }
                    else
                    {
                        Move = Vector2.ClampMagnitude((point - moveOrigin) / JoystickRadius, 1f);
                    }
                }

                if (touch.touchId == lookTouchId)
                {
                    if (touch.phase == InputTouchPhase.Ended || touch.phase == InputTouchPhase.Canceled)
                    {
                        lookTouchId = -1;
                    }
                    else
                    {
                        LookDelta += point - lookLastPosition;
                        lookLastPosition = point;
                    }
                }

                if (touch.phase != InputTouchPhase.Ended && touch.phase != InputTouchPhase.Canceled)
                {
                    GuardHeld |= Inside(point, 0.66f, 0.15f, 0.12f, 0.16f);
                    UpHeld |= Inside(point, 0.94f, 0.43f, 0.10f, 0.14f);
                    DownHeld |= Inside(point, 0.94f, 0.11f, 0.10f, 0.14f);
                }
            }

            if (moveTouchId == -1 && touches.Count == 0)
                Move = Vector2.zero;
        }

        private void ReadMouseForEditor()
        {
            var mouse = Mouse.current;
            if (mouse == null)
            {
                Move = Vector2.zero;
                return;
            }

            var point = mouse.position.ReadValue();

            if (mouse.leftButton.wasPressedThisFrame)
            {
                if (Inside(point, 0.17f, 0.18f, 0.32f, 0.34f))
                {
                    mouseMoving = true;
                    moveOrigin = point;
                }
                else
                {
                    ReadButtonDown(point);
                }
            }

            if (mouse.leftButton.isPressed && mouseMoving)
                Move = Vector2.ClampMagnitude((point - moveOrigin) / JoystickRadius, 1f);

            if (mouse.leftButton.wasReleasedThisFrame)
            {
                mouseMoving = false;
                Move = Vector2.zero;
            }

            if (mouse.rightButton.wasPressedThisFrame)
                lastMousePosition = point;

            if (mouse.rightButton.isPressed)
            {
                LookDelta = point - lastMousePosition;
                GuardHeld = Inside(point, 0.66f, 0.15f, 0.12f, 0.16f);
                UpHeld = Inside(point, 0.94f, 0.43f, 0.10f, 0.14f);
                DownHeld = Inside(point, 0.94f, 0.11f, 0.10f, 0.14f);
            }

            lastMousePosition = point;
        }

        private bool IsLookZone(Vector2 point)
        {
            if (point.x < Screen.width * 0.48f)
                return false;
            if (point.y < Screen.height * 0.52f || point.y > Screen.height * 0.9f)
                return false;

            return !Inside(point, 0.17f, 0.18f, 0.32f, 0.34f)
                && !Inside(point, 0.66f, 0.15f, 0.12f, 0.16f)
                && !Inside(point, 0.79f, 0.18f, 0.13f, 0.19f)
                && !Inside(point, 0.91f, 0.27f, 0.13f, 0.19f)
                && !Inside(point, 0.83f, 0.43f, 0.16f, 0.15f)
                && !Inside(point, 0.94f, 0.43f, 0.10f, 0.14f)
                && !Inside(point, 0.94f, 0.11f, 0.10f, 0.14f);
        }

        private void ReadButtonDown(Vector2 point)
        {
            if (Inside(point, 0.79f, 0.18f, 0.13f, 0.19f))
                AttackPressed = true;
            else if (Inside(point, 0.91f, 0.27f, 0.13f, 0.19f))
                KiPressed = true;
            else if (Inside(point, 0.83f, 0.43f, 0.16f, 0.15f))
                FlightTogglePressed = true;
        }

        private static bool Inside(Vector2 point, float centerX, float centerY, float width, float height)
        {
            var x = point.x / Mathf.Max(1f, Screen.width);
            var y = point.y / Mathf.Max(1f, Screen.height);
            return x >= centerX - width * 0.5f
                && x <= centerX + width * 0.5f
                && y >= centerY - height * 0.5f
                && y <= centerY + height * 0.5f;
        }

        private void OnGUI()
        {
            var oldColor = GUI.color;
            GUI.color = new Color(0.08f, 0.12f, 0.19f, 0.52f);
            GUI.Box(ToGuiRect(0.17f, 0.18f, 0.27f, 0.27f), "MOVE");
            GUI.Box(ToGuiRect(0.79f, 0.18f, 0.13f, 0.16f), "ATTACK");
            GUI.Box(ToGuiRect(0.91f, 0.27f, 0.13f, 0.16f), "KI");
            GUI.Box(ToGuiRect(0.83f, 0.43f, 0.16f, 0.13f), "FLIGHT");
            GUI.Box(ToGuiRect(0.66f, 0.15f, 0.12f, 0.13f), "GUARD");
            GUI.Box(ToGuiRect(0.94f, 0.43f, 0.09f, 0.12f), "UP");
            GUI.Box(ToGuiRect(0.94f, 0.11f, 0.09f, 0.12f), "DOWN");
            GUI.color = Color.white;
            GUI.Label(new Rect(18f, 14f, 360f, 30f), "FRACTURED DESTINY MOBILE | ALPHA SLICE");
            GUI.color = oldColor;
        }

        private static Rect ToGuiRect(float centerX, float centerY, float width, float height)
        {
            var pixelWidth = width * Screen.width;
            var pixelHeight = height * Screen.height;
            return new Rect(
                centerX * Screen.width - pixelWidth * 0.5f,
                (1f - centerY) * Screen.height - pixelHeight * 0.5f,
                pixelWidth,
                pixelHeight);
        }
    }
}