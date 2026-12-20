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
            new GameObject("MMO Creator Runtime").AddComponent<GameBootstrap>();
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

            if (FindFirstObjectByType<Light>() == null)
            {
                var lightObject = new GameObject("World Key Light");
                var light = lightObject.AddComponent<Light>();
                light.type = LightType.Directional;
                light.intensity = 1.15f;
                light.color = new Color(1f, 0.96f, 0.86f);
                lightObject.transform.rotation = Quaternion.Euler(50f, -30f, 0f);
            }

            if (FindFirstObjectByType<World.WorldGrid>() == null)
                new GameObject("World").AddComponent<World.WorldGrid>();
            if (FindFirstObjectByType<Simulation.SimulationClock>() == null)
                new GameObject("Simulation").AddComponent<Simulation.SimulationClock>();
            if (FindFirstObjectByType<Save.WorldAutoSave>() == null)
                new GameObject("World Autosave").AddComponent<Save.WorldAutoSave>();
        }
    }
}