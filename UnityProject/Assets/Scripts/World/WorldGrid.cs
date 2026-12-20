using System;
using UnityEngine;

namespace MMO.Creator.World
{
    public enum TerrainKind { DeepWater, Water, Sand, Grass, Forest, Rock, Snow }

    [Serializable]
    public sealed class WorldCell
    {
        public TerrainKind Terrain;
        public float Elevation;
        public bool IsDiscovered;
        public WorldCell(TerrainKind terrain, float elevation) { Terrain = terrain; Elevation = elevation; }
    }

    public sealed class WorldGrid : MonoBehaviour
    {
        [SerializeField, Min(8)] private int width = 64;
        [SerializeField, Min(8)] private int height = 64;
        [SerializeField, Min(0.5f)] private float cellSize = 1f;
        [SerializeField] private int generationSeed = 1939;
        private WorldCell[,] cells;
        private Transform generatedRoot;

        public int Width => width;
        public int Height => height;
        public WorldCell[,] Cells => cells;

        private void Awake()
        {
            Generate(generationSeed);
            RenderWorld();
        }

        public void Generate(int seed)
        {
            generationSeed = seed;
            var random = new System.Random(seed);
            cells = new WorldCell[width, height];
            float offsetX = (float)random.NextDouble() * 1000f;
            float offsetY = (float)random.NextDouble() * 1000f;
            for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
            {
                float broad = Mathf.PerlinNoise((x + offsetX) * 0.035f, (y + offsetY) * 0.035f);
                float detail = Mathf.PerlinNoise((x + offsetX) * 0.11f, (y + offsetY) * 0.11f);
                float elevation = broad * 0.82f + detail * 0.18f;
                TerrainKind terrain = elevation < 0.28f ? TerrainKind.DeepWater :
                    elevation < 0.36f ? TerrainKind.Water : elevation < 0.41f ? TerrainKind.Sand :
                    elevation > 0.82f ? TerrainKind.Snow : elevation > 0.70f ? TerrainKind.Rock :
                    detail > 0.63f ? TerrainKind.Forest : TerrainKind.Grass;
                cells[x, y] = new WorldCell(terrain, elevation);
            }
        }

        public bool TrySetTerrain(int x, int y, TerrainKind terrain)
        {
            if (!IsValid(x, y)) return false;
            cells[x, y].Terrain = terrain;
            RenderCell(x, y);
            return true;
        }

        public bool IsValid(int x, int y) => cells != null && x >= 0 && y >= 0 && x < width && y < height;

        public Vector3 CellToWorld(int x, int y) => new Vector3((x - width * 0.5f) * cellSize, 0f, (y - height * 0.5f) * cellSize);

        private void RenderWorld()
        {
            if (generatedRoot != null) Destroy(generatedRoot.gameObject);
            generatedRoot = new GameObject("Generated Terrain").transform;
            generatedRoot.SetParent(transform, false);
            for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++) RenderCell(x, y);
        }

        private void RenderCell(int x, int y)
        {
            if (generatedRoot == null || !IsValid(x, y)) return;
            var name = $"Cell_{x}_{y}";
            var existing = generatedRoot.Find(name);
            if (existing != null) Destroy(existing.gameObject);
            var tile = GameObject.CreatePrimitive(PrimitiveType.Cube);
            tile.name = name;
            tile.transform.SetParent(generatedRoot, false);
            tile.transform.localPosition = CellToWorld(x, y) + Vector3.down * 0.12f;
            tile.transform.localScale = new Vector3(cellSize * 0.98f, 0.2f + cells[x, y].Elevation * 0.18f, cellSize * 0.98f);
            var renderer = tile.GetComponent<Renderer>();
            renderer.sharedMaterial = new Material(Shader.Find("Universal Render Pipeline/Lit") ?? Shader.Find("Standard"));
            renderer.sharedMaterial.color = TerrainColor(cells[x, y].Terrain);
            var collider = tile.GetComponent<BoxCollider>();
            if (collider != null) collider.size = Vector3.one;
        }

        private static Color TerrainColor(TerrainKind kind)
        {
            switch (kind)
            {
                case TerrainKind.DeepWater: return new Color(0.025f, 0.10f, 0.25f);
                case TerrainKind.Water: return new Color(0.08f, 0.32f, 0.58f);
                case TerrainKind.Sand: return new Color(0.76f, 0.68f, 0.43f);
                case TerrainKind.Forest: return new Color(0.08f, 0.29f, 0.15f);
                case TerrainKind.Rock: return new Color(0.38f, 0.39f, 0.40f);
                case TerrainKind.Snow: return new Color(0.85f, 0.90f, 0.94f);
                default: return new Color(0.22f, 0.48f, 0.22f);
            }
        }
    }
}