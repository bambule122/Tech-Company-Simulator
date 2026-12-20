using System;
using System.Collections.Generic;
using MMO.Creator.Save;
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
        private readonly Dictionary<TerrainKind, Material> materials = new Dictionary<TerrainKind, Material>();

        public int Width => width;
        public int Height => height;
        public WorldCell[,] Cells => cells;
        public int GenerationSeed => generationSeed;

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

        public void ApplySave(WorldSaveData data)
        {
            if (data == null) throw new ArgumentNullException(nameof(data));
            data.Validate();
            width = data.width;
            height = data.height;
            generationSeed = data.seed;
            cells = new WorldCell[width, height];
            for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
            {
                int index = y * width + x;
                cells[x, y] = new WorldCell((TerrainKind)data.terrain[index], data.elevation[index]);
            }
            RenderWorld();
        }

        public bool TrySetTerrain(int x, int y, TerrainKind terrain)
        {
            if (!IsValid(x, y) || !Enum.IsDefined(typeof(TerrainKind), terrain)) return false;
            cells[x, y].Terrain = terrain;
            RenderWorld();
            return true;
        }

        public bool IsValid(int x, int y) => cells != null && x >= 0 && y >= 0 && x < width && y < height;
        public Vector3 CellToWorld(int x, int y) => new Vector3((x - width * 0.5f) * cellSize, 0f, (y - height * 0.5f) * cellSize);

        private void RenderWorld()
        {
            if (cells == null) return;
            if (generatedRoot != null)
            {
                if (Application.isPlaying) Destroy(generatedRoot.gameObject);
                else DestroyImmediate(generatedRoot.gameObject);
            }
            generatedRoot = new GameObject("Generated Terrain").transform;
            generatedRoot.SetParent(transform, false);

            foreach (TerrainKind kind in Enum.GetValues(typeof(TerrainKind)))
            {
                var vertices = new List<Vector3>();
                var triangles = new List<int>();
                var uvs = new List<Vector2>();
                for (int x = 0; x < width; x++)
                for (int y = 0; y < height; y++)
                {
                    if (cells[x, y].Terrain != kind) continue;
                    float elevation = cells[x, y].Elevation * 0.35f;
                    Vector3 center = CellToWorld(x, y) + Vector3.up * elevation;
                    float half = cellSize * 0.49f;
                    int start = vertices.Count;
                    vertices.Add(center + new Vector3(-half, 0, -half));
                    vertices.Add(center + new Vector3(-half, 0, half));
                    vertices.Add(center + new Vector3(half, 0, half));
                    vertices.Add(center + new Vector3(half, 0, -half));
                    triangles.Add(start); triangles.Add(start + 1); triangles.Add(start + 2);
                    triangles.Add(start); triangles.Add(start + 2); triangles.Add(start + 3);
                    uvs.Add(new Vector2(0, 0)); uvs.Add(new Vector2(0, 1));
                    uvs.Add(new Vector2(1, 1)); uvs.Add(new Vector2(1, 0));
                }
                if (vertices.Count == 0) continue;
                var mesh = new Mesh { name = kind + " terrain mesh", indexFormat = vertices.Count > 65535 ? UnityEngine.Rendering.IndexFormat.UInt32 : UnityEngine.Rendering.IndexFormat.UInt16 };
                mesh.SetVertices(vertices);
                mesh.SetTriangles(triangles, 0);
                mesh.SetUVs(0, uvs);
                mesh.RecalculateNormals();
                mesh.RecalculateBounds();
                var terrainObject = new GameObject(kind + " terrain");
                terrainObject.transform.SetParent(generatedRoot, false);
                terrainObject.AddComponent<MeshFilter>().sharedMesh = mesh;
                terrainObject.AddComponent<MeshRenderer>().sharedMaterial = GetMaterial(kind);
            }
        }

        private Material GetMaterial(TerrainKind kind)
        {
            if (materials.TryGetValue(kind, out Material cached) && cached != null) return cached;
            Shader shader = Shader.Find("Universal Render Pipeline/Lit");
            if (shader == null) throw new InvalidOperationException("URP/Lit shader is missing. Verify the Universal Render Pipeline package.");
            var material = new Material(shader) { name = kind + " material", color = TerrainColor(kind) };
            materials[kind] = material;
            return material;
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

        private void OnDestroy()
        {
            foreach (var material in materials.Values)
            {
                if (material == null) continue;
                if (Application.isPlaying) Destroy(material);
                else DestroyImmediate(material);
            }
        }
    }
}