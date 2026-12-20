using UnityEngine;

namespace MMO.Creator.Core
{
    [DefaultExecutionOrder(-1000)]
    public sealed class GameBootstrap : MonoBehaviour
    {
        [RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.AfterSceneLoad)]
        private static void EnsureBootstrap()
        {
            if (FindFirstObjectByType<GameBootstrap>() != null) return;
            var root = new GameObject("MMO Creator Runtime");
            root.AddComponent<GameBootstrap>();
        }

        private void Awake()
        {
            DontDestroyOnLoad(gameObject);
            Application.targetFrameRate = 60;
            QualitySettings.vSyncCount = 0;
            if (Camera.main == null)
            {
                var cameraObject = new GameObject("Main Camera");
                cameraObject.tag = "MainCamera";
                var camera = cameraObject.AddComponent<Camera>();
                camera.orthographic = true;
                camera.orthographicSize = 12f;
                camera.transform.position = new Vector3(12f, 18f, -12f);
                camera.transform.rotation = Quaternion.Euler(45f, -45f, 0f);
                cameraObject.AddComponent<AudioListener>();
                cameraObject.AddComponent<World.IsometricCameraController>();
            }
            else if (Camera.main.GetComponent<World.IsometricCameraController>() == null)
                Camera.main.gameObject.AddComponent<World.IsometricCameraController>();

            if (FindFirstObjectByType<World.WorldGrid>() == null)
            {
                var world = new GameObject("World");
                world.AddComponent<World.WorldGrid>();
            }
            if (FindFirstObjectByType<Simulation.SimulationClock>() == null)
            {
                var simulation = new GameObject("Simulation");
                simulation.AddComponent<Simulation.SimulationClock>();
            }
        }
    }
}