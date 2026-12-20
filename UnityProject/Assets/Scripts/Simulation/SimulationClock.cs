using System;
using UnityEngine;

namespace MMO.Creator.Simulation
{
    public sealed class SimulationClock : MonoBehaviour
    {
        [SerializeField, Min(0f)] private float gameMinutesPerRealSecond = 1f;
        [SerializeField] private long elapsedGameMinutes;
        [SerializeField] private bool isPaused;
        public long ElapsedGameMinutes => elapsedGameMinutes;
        public bool IsPaused => isPaused;
        public float SpeedMultiplier { get; private set; } = 1f;
        public event Action<long> TimeAdvanced;

        private void Update()
        {
            if (isPaused || gameMinutesPerRealSecond <= 0f) return;
            long delta = Math.Max(0L, (long)Math.Floor(gameMinutesPerRealSecond * SpeedMultiplier * Time.deltaTime));
            if (delta == 0) return;
            elapsedGameMinutes = checked(elapsedGameMinutes + delta);
            TimeAdvanced?.Invoke(elapsedGameMinutes);
        }

        public void SetPaused(bool paused) => isPaused = paused;
        public bool SetSpeed(float multiplier)
        {
            if (multiplier != 1f && multiplier != 2f && multiplier != 5f && multiplier != 10f) return false;
            SpeedMultiplier = multiplier;
            return true;
        }
        public void RestoreTime(long minutes)
        {
            if (minutes < 0) throw new ArgumentOutOfRangeException(nameof(minutes));
            elapsedGameMinutes = minutes;
        }
    }
}