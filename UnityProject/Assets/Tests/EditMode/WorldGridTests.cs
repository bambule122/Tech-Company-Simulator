using NUnit.Framework;
using UnityEngine;
using MMO.Creator.World;
using MMO.Creator.Save;
using MMO.Creator.Content;
using MMO.Creator.Simulation;

namespace MMO.Creator.Tests
{
    public sealed class WorldGridTests
    {
        [Test]
        public void SameSeedProducesSameTerrainAndElevation()
        {
            var firstObject = new GameObject("world-a");
            var secondObject = new GameObject("world-b");
            try
            {
                var first = firstObject.AddComponent<WorldGrid>();
                var second = secondObject.AddComponent<WorldGrid>();
                first.Generate(4219);
                second.Generate(4219);
                Assert.AreEqual(first.Width, second.Width);
                Assert.AreEqual(first.Height, second.Height);
                for (int x = 0; x < first.Width; x++)
                for (int y = 0; y < first.Height; y++)
                {
                    Assert.AreEqual(first.Cells[x, y].Terrain, second.Cells[x, y].Terrain);
                    Assert.AreEqual(first.Cells[x, y].Elevation, second.Cells[x, y].Elevation, 0.000001f);
                }
            }
            finally
            {
                Object.DestroyImmediate(firstObject);
                Object.DestroyImmediate(secondObject);
            }
        }

        [Test]
        public void TerrainEditingRejectsOutOfBoundsCoordinates()
        {
            var root = new GameObject("world-edit-test");
            try
            {
                var world = root.AddComponent<WorldGrid>();
                world.Generate(7);
                Assert.IsFalse(world.TrySetTerrain(-1, 0, TerrainKind.Grass));
                Assert.IsFalse(world.TrySetTerrain(world.Width, 0, TerrainKind.Grass));
                Assert.IsTrue(world.TrySetTerrain(0, 0, TerrainKind.Snow));
                Assert.AreEqual(TerrainKind.Snow, world.Cells[0, 0].Terrain);
            }
            finally { Object.DestroyImmediate(root); }
        }

        [Test]
        public void SaveValidationRejectsDimensionMismatch()
        {
            var data = new WorldSaveData
            {
                schemaVersion = 1, width = 8, height = 8, seed = 3,
                elapsedGameMinutes = 0, terrain = new int[63], elevation = new float[64]
            };
            Assert.Throws<System.InvalidOperationException>(() => data.Validate());
        }

        [Test]
        public void ContentDatabaseRejectsDuplicateIdentifiers()
        {
            var database = ScriptableObject.CreateInstance<ContentDatabase>();
            try
            {
                Assert.IsTrue(database.TryAdd(new ContentRecord { id = "iron_sword", displayName = "Iron Sword", level = 1 }));
                Assert.IsFalse(database.TryAdd(new ContentRecord { id = "IRON_SWORD", displayName = "Duplicate", level = 1 }));
                Assert.AreEqual(1, database.Records.Count);
            }
            finally { Object.DestroyImmediate(database); }
        }

        [Test]
        public void SimulationClockAccumulatesFractionalMinutes()
        {
            var root = new GameObject("clock-test");
            try
            {
                var clock = root.AddComponent<SimulationClock>();
                clock.AdvanceRealSeconds(0.25f);
                clock.AdvanceRealSeconds(0.25f);
                clock.AdvanceRealSeconds(0.25f);
                Assert.AreEqual(0L, clock.ElapsedGameMinutes);
                clock.AdvanceRealSeconds(0.25f);
                Assert.AreEqual(1L, clock.ElapsedGameMinutes);
            }
            finally { Object.DestroyImmediate(root); }
        }

        [Test]
        public void SimulationClockHonorsSpeedAndPause()
        {
            var root = new GameObject("clock-speed-test");
            try
            {
                var clock = root.AddComponent<SimulationClock>();
                Assert.IsTrue(clock.SetSpeed(2f));
                clock.AdvanceRealSeconds(0.5f);
                Assert.AreEqual(1L, clock.ElapsedGameMinutes);
                clock.SetPaused(true);
                clock.AdvanceRealSeconds(5f);
                Assert.AreEqual(1L, clock.ElapsedGameMinutes);
                Assert.IsFalse(clock.SetSpeed(3f));
            }
            finally { Object.DestroyImmediate(root); }
        }
    }
}