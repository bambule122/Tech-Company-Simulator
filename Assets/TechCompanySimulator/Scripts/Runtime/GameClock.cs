using System;

namespace TechCompanySimulator
{
    public sealed class GameClock
    {
        private static readonly int[] Multipliers = { 1, 2, 4, 6 };
        private double accumulatedSeconds;

        public DateTime CurrentDate { get; private set; }
        public int SpeedIndex { get; private set; }
        public bool IsPaused { get; private set; }
        public int SpeedMultiplier { get { return Multipliers[Math.Max(0, Math.Min(SpeedIndex, 3))]; } }

        public GameClock(int startYear)
        {
            int year = Math.Max(GameRules.MinimumStartYear, Math.Min(GameRules.MaximumStartYear, startYear));
            CurrentDate = new DateTime(year, 1, 1);
        }

        public void Restore(long ticks, int speedIndex, bool paused)
        {
            try { CurrentDate = new DateTime(ticks); }
            catch (ArgumentOutOfRangeException) { CurrentDate = new DateTime(2026, 1, 1); }
            SpeedIndex = Math.Max(0, Math.Min(speedIndex, 3));
            IsPaused = paused;
            accumulatedSeconds = 0;
        }

        public void SetSpeedIndex(int index)
        {
            SpeedIndex = Math.Max(0, Math.Min(index, 3));
            IsPaused = false;
        }

        public void TogglePause() { IsPaused = !IsPaused; }

        public void Advance(double realSeconds)
        {
            if (IsPaused || realSeconds <= 0) return;
            accumulatedSeconds += realSeconds * SpeedMultiplier;
            while (accumulatedSeconds >= GameRules.RealSecondsPerGameDayAtOneSpeed)
            {
                accumulatedSeconds -= GameRules.RealSecondsPerGameDayAtOneSpeed;
                CurrentDate = CurrentDate.AddDays(1);
            }
        }
    }
}