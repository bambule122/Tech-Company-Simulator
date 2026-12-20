using System;
using UnityEngine;
using MMO.Creator.Simulation;
using MMO.Creator.World;

namespace MMO.Creator.Save
{
    [DefaultExecutionOrder(1000)]
    public sealed class WorldAutoSave : MonoBehaviour
    {
        [SerializeField, Min(15f)] private float intervalSeconds = 120f;
        private float elapsed;
        private WorldGrid world;
        private SimulationClock clock;
        public event Action<Exception> SaveFailed;

        private void Awake()
        {
            world = FindFirstObjectByType<WorldGrid>();
            clock = FindFirstObjectByType<SimulationClock>();
            if (world == null || clock == null)
                throw new InvalidOperationException("Autosave requires a world and simulation clock.");
        }

        private void Update()
        {
            elapsed += Time.unscaledDeltaTime;
            if (elapsed < intervalSeconds) return;
            elapsed = 0f;
            TrySave();
        }

        private void OnApplicationPause(bool paused)
        {
            if (paused) TrySave();
        }

        private void OnApplicationQuit() => TrySave();

        public void SaveNow()
        {
            SaveService.Save(world, world.GenerationSeed, clock);
            elapsed = 0f;
        }

        private void TrySave()
        {
            try { SaveNow(); }
            catch (Exception exception)
            {
                Debug.LogError($"World autosave failed: {exception}");
                SaveFailed?.Invoke(exception);
            }
        }
    }
}