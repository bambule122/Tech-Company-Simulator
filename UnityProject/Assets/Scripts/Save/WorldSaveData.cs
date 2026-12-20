using System;
using MMO.Creator.World;

namespace MMO.Creator.Save
{
    [Serializable]
    public sealed class WorldSaveData
    {
        public int schemaVersion = 1;
        public int width;
        public int height;
        public int seed;
        public long elapsedGameMinutes;
        public int[] terrain;
        public float[] elevation;

        public static WorldSaveData Capture(WorldGrid world, int seed, long elapsedMinutes)
        {
            if (world == null || world.Cells == null) throw new ArgumentNullException(nameof(world));
            var data = new WorldSaveData { width = world.Width, height = world.Height, seed = seed, elapsedGameMinutes = elapsedMinutes };
            int count = checked(data.width * data.height);
            data.terrain = new int[count];
            data.elevation = new float[count];
            for (int y = 0; y < data.height; y++)
            for (int x = 0; x < data.width; x++)
            {
                int index = y * data.width + x;
                data.terrain[index] = (int)world.Cells[x, y].Terrain;
                data.elevation[index] = world.Cells[x, y].Elevation;
            }
            return data;
        }

        public void Validate()
        {
            if (schemaVersion != 1) throw new InvalidOperationException($"Unsupported save schema: {schemaVersion}");
            if (width < 8 || height < 8 || width > 2048 || height > 2048) throw new InvalidOperationException("Invalid world dimensions.");
            int count = checked(width * height);
            if (terrain == null || elevation == null || terrain.Length != count || elevation.Length != count)
                throw new InvalidOperationException("Save data arrays do not match world dimensions.");
            if (elapsedGameMinutes < 0) throw new InvalidOperationException("Game time cannot be negative.");
            foreach (int value in terrain)
                if (!Enum.IsDefined(typeof(TerrainKind), value)) throw new InvalidOperationException("Save contains an unknown terrain type.");
            foreach (float value in elevation)
                if (float.IsNaN(value) || float.IsInfinity(value) || value < 0f || value > 1f)
                    throw new InvalidOperationException("Save contains invalid elevation data.");
        }
    }
}