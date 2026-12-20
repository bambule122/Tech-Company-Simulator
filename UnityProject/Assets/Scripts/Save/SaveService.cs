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
            if (world == null) throw new ArgumentNullException(nameof(world));
            if (clock == null) throw new ArgumentNullException(nameof(clock));
            var data = WorldSaveData.Capture(world, seed, clock.ElapsedGameMinutes);
            data.Validate();
            string json = JsonUtility.ToJson(data, true);
            string tempPath = SavePath + ".tmp";
            string backupPath = SavePath + ".bak";
            Directory.CreateDirectory(Application.persistentDataPath);
            File.WriteAllText(tempPath, json, new UTF8Encoding(false));

            bool movedOriginal = false;
            try
            {
                if (File.Exists(SavePath))
                {
                    if (File.Exists(backupPath)) File.Delete(backupPath);
                    File.Move(SavePath, backupPath);
                    movedOriginal = true;
                }
                File.Move(tempPath, SavePath);
            }
            catch
            {
                if (movedOriginal && !File.Exists(SavePath) && File.Exists(backupPath))
                    File.Move(backupPath, SavePath);
                throw;
            }
            finally
            {
                if (File.Exists(tempPath)) File.Delete(tempPath);
            }
        }

        public static WorldSaveData Load()
        {
            if (!File.Exists(SavePath)) throw new FileNotFoundException("No saved world exists.", SavePath);
            var data = JsonUtility.FromJson<WorldSaveData>(File.ReadAllText(SavePath, Encoding.UTF8));
            if (data == null) throw new InvalidDataException("Save file is empty or malformed.");
            data.Validate();
            return data;
        }

        public static void LoadInto(WorldGrid world, SimulationClock clock)
        {
            if (world == null) throw new ArgumentNullException(nameof(world));
            if (clock == null) throw new ArgumentNullException(nameof(clock));
            var data = Load();
            world.ApplySave(data);
            clock.RestoreTime(data.elapsedGameMinutes);
        }
    }
}