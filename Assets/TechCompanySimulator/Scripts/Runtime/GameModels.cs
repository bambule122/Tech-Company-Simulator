using System;

namespace TechCompanySimulator
{
    public enum GameDifficulty { Casual, Normal, Extreme }
    public enum StartingCapital { Zero, OneHundredThousand, OneMillion, FiveMillion, Sandbox }

    [Serializable] public sealed class GameScenario
    {
        public int startYear = 2026;
        public GameDifficulty difficulty = GameDifficulty.Normal;
        public StartingCapital startingCapital = StartingCapital.OneMillion;
        public bool sandboxMode;
    }

    [Serializable] public sealed class CompanyData
    {
        public string companyName = "New Technology";
        public long money = 1000000;
        public string logoPath = "";
        public int reputation = 50;
    }

    [Serializable] public sealed class GameSaveData
    {
        public int saveFormatVersion = 1;
        public bool gameStarted;
        public GameScenario scenario = new GameScenario();
        public CompanyData company = new CompanyData();
        public long currentDateTicks;
        public int speedIndex;
    }

    public static class GameRules
    {
        public const int MinimumStartYear = 1990;
        public const int MaximumStartYear = 2026;
        public const int SaveFormatVersion = 1;
        public const double RealSecondsPerGameDayAtOneSpeed = 60.0;

        public static long GetStartingMoney(StartingCapital capital)
        {
            switch (capital)
            {
                case StartingCapital.Zero: return 0;
                case StartingCapital.OneHundredThousand: return 100000;
                case StartingCapital.OneMillion: return 1000000;
                case StartingCapital.FiveMillion: return 5000000;
                case StartingCapital.Sandbox: return 999999999999L;
                default: return 1000000;
            }
        }

        public static string DifficultyName(GameDifficulty difficulty)
        {
            switch (difficulty)
            {
                case GameDifficulty.Casual: return "Казуальная";
                case GameDifficulty.Extreme: return "Экстремальная";
                default: return "Нормальная";
            }
        }
    }
}