using UnityEngine;
using UnityEngine.InputSystem;

namespace MMO.Creator.World
{
    public sealed class IsometricCameraController : MonoBehaviour
    {
        [SerializeField] private float panSpeed = 18f;
        [SerializeField] private float zoomSpeed = 5f;
        [SerializeField] private float minZoom = 5f;
        [SerializeField] private float maxZoom = 35f;
        [SerializeField] private float rotationSpeed = 90f;
        private Camera controlledCamera;
        private Vector2 lastPointer;
        private bool dragging;

        private void Awake()
        {
            controlledCamera = GetComponent<Camera>();
            if (controlledCamera == null) controlledCamera = Camera.main;
        }

        private void Update()
        {
            if (controlledCamera == null) return;
            var keyboard = Keyboard.current;
            if (keyboard != null)
            {
                Vector3 move = Vector3.zero;
                if (keyboard.wKey.isPressed || keyboard.upArrowKey.isPressed) move += Vector3.forward;
                if (keyboard.sKey.isPressed || keyboard.downArrowKey.isPressed) move += Vector3.back;
                if (keyboard.aKey.isPressed || keyboard.leftArrowKey.isPressed) move += Vector3.left;
                if (keyboard.dKey.isPressed || keyboard.rightArrowKey.isPressed) move += Vector3.right;
                transform.position += move * (panSpeed * Time.unscaledDeltaTime);
                if (keyboard.qKey.isPressed) transform.RotateAround(Vector3.zero, Vector3.up, -rotationSpeed * Time.unscaledDeltaTime);
                if (keyboard.eKey.isPressed) transform.RotateAround(Vector3.zero, Vector3.up, rotationSpeed * Time.unscaledDeltaTime);
            }
            var pointer = Pointer.current;
            if (pointer != null)
            {
                float scroll = pointer.scroll.ReadValue().y;
                if (Mathf.Abs(scroll) > 0.01f)
                    controlledCamera.orthographicSize = Mathf.Clamp(controlledCamera.orthographicSize - scroll * zoomSpeed * 0.01f, minZoom, maxZoom);
                if (pointer.press.isPressed)
                {
                    Vector2 current = pointer.position.ReadValue();
                    if (dragging)
                    {
                        Vector2 delta = current - lastPointer;
                        transform.position += (-transform.right * delta.x - transform.up * delta.y) * (panSpeed * 0.0025f);
                    }
                    lastPointer = current;
                    dragging = true;
                }
                else dragging = false;
            }
        }
    }
}