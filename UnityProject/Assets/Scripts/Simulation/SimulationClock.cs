using System;
using UnityEngine;

namespace MMO.Creator.Simulation
{
    public sealed class SimulationClock : MonoBehaviour
    {
        [SerializeField, Min(0f)] private float gameMinutesPerRealSecond = 1f;
        [SerializeField] private long elapsedGameMinutes;
        [SerializeField] private bool isPaused;
        private double fractionalMinuteAccumulator;

        public long ElapsedGameMinutes => elapsedGameMinutes;
        public bool IsPaused => isPaused;
        public float SpeedMultiplier { get; private set; } = 1f;
        public event Action<long> TimeAdvanced;

        private void Update()
        {
            if (!isPaused)
                AdvanceRealSeconds(Time.unscaledDeltaTime);
        }

        public void AdvanceRealSeconds(float realSeconds)
        {
            if (float.IsNaN(realSeconds) || float.IsInfinity(realSeconds) || realSeconds < 0f)
                throw new ArgumentOutOfRangeException(nameof(realSeconds));
            if (isPaused || realSeconds == 0f || gameMinutesPerRealSecond <= 0f) return;

            fractionalMinuteAccumulator += (double)gameMinutesPerRealSecond * SpeedMultiplier * realSeconds;
            if (fractionalMinuteAccumulator < 1d) return;

            double wholeMinutes = Math.Floor(fractionalMinuteAccumulator);
            if (wholeMinutes > long.MaxValue - elapsedGameMinutes)
                throw new OverflowException("Simulation clock exceeded its supported time range.");
            long delta = (long)wholeMinutes;
            fractionalMinuteAccumulator -= delta;
            elapsedGameMinutes += delta;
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
            fractionalMinuteAccumulator = 0d;
        }
    }
}