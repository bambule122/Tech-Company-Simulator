using System;
using System.IO;
using UnityEngine;

namespace TechCompanySimulator
{
    public static class SaveSystem
    {
        private const string SaveFileName = "tech-company-simulator-save.json";
        public static string SavePath { get { return Path.Combine(Application.persistentDataPath, SaveFileName); } }

        public static bool Save(GameSaveData data, out string error)
        {
            error = "";
            if (data == null) { error = "Нет данных для сохранения."; return false; }
            try
            {
                data.saveFormatVersion = GameRules.SaveFormatVersion;
                string temp = SavePath + ".tmp";
                File.WriteAllText(temp, JsonUtility.ToJson(data, true));
                if (File.Exists(SavePath))
                {
                    File.Copy(SavePath, SavePath + ".bak", true);
                    File.Delete(SavePath);
                }
                File.Move(temp, SavePath);
                return true;
            }
            catch (Exception ex) { error = ex.Message; return false; }
        }

        public static bool TryLoad(out GameSaveData data, out string error)
        {
            data = null;
            error = "";
            try
            {
                if (!File.Exists(SavePath)) { error = "Сохранение не найдено."; return false; }
                GameSaveData loaded = JsonUtility.FromJson<GameSaveData>(File.ReadAllText(SavePath));
                if (loaded == null || loaded.scenario == null || loaded.company == null)
                { error = "Файл сохранения повреждён или имеет неизвестный формат."; return false; }
                if (loaded.saveFormatVersion > GameRules.SaveFormatVersion)
                { error = "Сохранение создано более новой версией игры."; return false; }
                data = loaded;
                return true;
            }
            catch (Exception ex) { error = "Не удалось загрузить сохранение: " + ex.Message; return false; }
        }
    }
}