using UnityEngine;

namespace FracturedDestiny
{
    public sealed class MobileInputReader : MonoBehaviour
    {
        private const float JoystickRadius = 105f;
        private int moveFingerId = -1;
        private Vector2 moveOrigin;
        private bool mouseMoving;

        public Vector2 Move { get; private set; }
        public bool AttackPressed { get; private set; }
        public bool KiPressed { get; private set; }
        public bool FlightTogglePressed { get; private set; }
        public bool GuardHeld { get; private set; }
        public bool UpHeld { get; private set; }
        public bool DownHeld { get; private set; }

        private void Update()
        {
            AttackPressed = false;
            KiPressed = false;
            FlightTogglePressed = false;
            GuardHeld = false;
            UpHeld = false;
            DownHeld = false;

            if (Input.touchCount > 0)
                ReadTouches();
            else
                ReadMouseForEditor();
        }

        private void ReadTouches()
        {
            for (var i = 0; i < Input.touchCount; i++)
            {
                var touch = Input.GetTouch(i);
                var point = touch.position;

                if (touch.phase == TouchPhase.Began)
                {
                    if (Inside(point, 0.17f, 0.18f, 0.32f, 0.34f))
                    {
                        moveFingerId = touch.fingerId;
                        moveOrigin = point;
                    }
                    else
                    {
                        ReadButtonDown(point);
                    }
                }

                if (touch.fingerId == moveFingerId)
                {
                    if (touch.phase == TouchPhase.Ended || touch.phase == TouchPhase.Canceled)
                    {
                        moveFingerId = -1;
                        Move = Vector2.zero;
                    }
                    else
                    {
                        Move = Vector2.ClampMagnitude((point - moveOrigin) / JoystickRadius, 1f);
                    }
                }

                if (touch.phase != TouchPhase.Ended && touch.phase != TouchPhase.Canceled)
                {
                    GuardHeld |= Inside(point, 0.66f, 0.15f, 0.12f, 0.16f);
                    UpHeld |= Inside(point, 0.94f, 0.43f, 0.10f, 0.14f);
                    DownHeld |= Inside(point, 0.94f, 0.11f, 0.10f, 0.14f);
                }
            }
        }

        private void ReadMouseForEditor()
        {
            if (Input.GetMouseButtonDown(0))
            {
                var point = (Vector2)Input.mousePosition;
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

            if (Input.GetMouseButton(0) && mouseMoving)
                Move = Vector2.ClampMagnitude(((Vector2)Input.mousePosition - moveOrigin) / JoystickRadius, 1f);

            if (Input.GetMouseButtonUp(0))
            {
                mouseMoving = false;
                Move = Vector2.zero;
            }

            if (Input.GetMouseButton(0))
            {
                var point = (Vector2)Input.mousePosition;
                GuardHeld = Inside(point, 0.66f, 0.15f, 0.12f, 0.16f);
                UpHeld = Inside(point, 0.94f, 0.43f, 0.10f, 0.14f);
                DownHeld = Inside(point, 0.94f, 0.11f, 0.10f, 0.14f);
            }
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
            GUI.Label(new Rect(18f, 14f, 360f, 30f), "FRACTURED DESTINY MOBILE | PROTOTYPE 0.1");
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
