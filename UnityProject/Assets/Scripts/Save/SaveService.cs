using System;
using System.IO;
using System.Text;
using UnityEngine;
using MMO.Creator.World;
using MMO.Creator.Simulation;

namespace MMO.Creator.Save
{
    public static class SaveService
    {
        private const string SaveFileName = "world-save.json";
        private static string SavePath => Path.Combine(Application.persistentDataPath, SaveFileName);

        public static void Save(WorldGrid world, int seed, SimulationClock clock)
        {
            if (clock == null) throw new ArgumentNullException(nameof(clock));
            var data = WorldSaveData.Capture(world, seed, clock.ElapsedGameMinutes);
            data.Validate();
            string json = JsonUtility.ToJson(data, true);
            string tempPath = SavePath + ".tmp";
            string backupPath = SavePath + ".bak";
            Directory.CreateDirectory(Application.persistentDataPath);
            File.WriteAllText(tempPath, json, new UTF8Encoding(false));
            if (File.Exists(SavePath))
            {
                if (File.Exists(backupPath)) File.Delete(backupPath);
                File.Replace(tempPath, SavePath, backupPath);
            }
            else File.Move(tempPath, SavePath);
        }

        public static WorldSaveData Load()
        {
            if (!File.Exists(SavePath)) throw new FileNotFoundException("No saved world exists.", SavePath);
            var data = JsonUtility.FromJson<WorldSaveData>(File.ReadAllText(SavePath, Encoding.UTF8));
            if (data == null) throw new InvalidDataException("Save file is empty or malformed.");
            data.Validate();
            return data;
        }
    }
}