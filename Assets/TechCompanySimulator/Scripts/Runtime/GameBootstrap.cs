using UnityEngine;

namespace TechCompanySimulator
{
    public sealed class GameBootstrap : MonoBehaviour
    {
        private static GameBootstrap instance;
        private GameScenario scenario = new GameScenario();
        private CompanyData company = new CompanyData();
        private GameClock clock;
        private bool gameStarted;
        private string companyNameInput = "New Technology";
        private string notice = "";
        private float noticeUntil;
        private int selectedYear = 2026;
        private int selectedDifficulty = 1;
        private int selectedCapital = 2;

        [RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.AfterSceneLoad)]
        private static void CreateBootstrap()
        {
            if (instance == null) new GameObject("TechCompanySimulator").AddComponent<GameBootstrap>();
        }

        private void Awake()
        {
            if (instance != null && instance != this) { Destroy(gameObject); return; }
            instance = this;
            DontDestroyOnLoad(gameObject);
            CreateWorld();
        }

        private void Update()
        {
            if (gameStarted && clock != null) clock.Advance(Time.unscaledDeltaTime);
        }

        private void CreateWorld()
        {
            Camera camera = Camera.main;
            if (camera == null)
            {
                GameObject cameraObject = new GameObject("Isometric Camera");
                camera = cameraObject.AddComponent<Camera>();
                cameraObject.tag = "MainCamera";
            }
            camera.orthographic = true;
            camera.orthographicSize = 13f;
            camera.transform.position = new Vector3(19f, 20f, -19f);
            camera.transform.LookAt(Vector3.zero);
            camera.clearFlags = CameraClearFlags.SolidColor;
            camera.backgroundColor = new Color(0.13f, 0.18f, 0.23f);

            RenderSettings.ambientLight = new Color(0.62f, 0.65f, 0.7f);
            GameObject sunObject = new GameObject("Sun");
            Light sun = sunObject.AddComponent<Light>();
            sun.type = LightType.Directional;
            sun.intensity = 1.15f;
            sunObject.transform.rotation = Quaternion.Euler(50f, -30f, 0f);

            Material grass = MakeMaterial(new Color(0.28f, 0.39f, 0.31f));
            Material road = MakeMaterial(new Color(0.20f, 0.22f, 0.24f));
            Material concrete = MakeMaterial(new Color(0.55f, 0.61f, 0.68f));
            Material glass = MakeMaterial(new Color(0.22f, 0.55f, 0.72f));
            Material orange = MakeMaterial(new Color(0.85f, 0.58f, 0.22f));

            Block("Ground", new Vector3(0, -0.55f, 0), new Vector3(32, 1, 32), grass);
            Block("Main avenue", new Vector3(0, -0.02f, 0), new Vector3(3.2f, 0.08f, 32), road);
            Block("Cross street", new Vector3(0, 0, 0), new Vector3(32, 0.08f, 2.2f), road);
            Building("Office building", new Vector3(-5, 1.6f, -5), new Vector3(5, 3.2f, 4), concrete);
            Building("Research center", new Vector3(5, 1.1f, -6), new Vector3(4, 2.2f, 4), glass);
            Building("Factory", new Vector3(-6, 1.2f, 6), new Vector3(6, 2.4f, 5), concrete);
            Building("Warehouse", new Vector3(6, 0.9f, 6), new Vector3(5, 1.8f, 5), orange);
        }

        private Material MakeMaterial(Color color)
        {
            Shader shader = Shader.Find("Universal Render Pipeline/Lit");
            if (shader == null) shader = Shader.Find("Standard");
            Material material = new Material(shader);
            material.color = color;
            return material;
        }

        private void Block(string objectName, Vector3 position, Vector3 scale, Material material)
        {
            GameObject block = GameObject.CreatePrimitive(PrimitiveType.Cube);
            block.name = objectName;
            block.transform.position = position;
            block.transform.localScale = scale;
            block.GetComponent<Renderer>().sharedMaterial = material;
        }

        private void Building(string objectName, Vector3 position, Vector3 scale, Material material)
        {
            Block(objectName, position, scale, material);
            Block(objectName + " roof", position + new Vector3(0, scale.y * 0.52f, 0),
                new Vector3(scale.x + 0.2f, 0.18f, scale.z + 0.2f),
                MakeMaterial(new Color(0.17f, 0.20f, 0.24f)));
        }

        private void OnGUI()
        {
            GUI.skin.label.fontSize = 15;
            GUI.skin.button.fontSize = 14;
            if (!gameStarted) DrawMainMenu(); else DrawGameInterface();
            if (!string.IsNullOrEmpty(notice) && Time.unscaledTime < noticeUntil)
                GUI.Box(new Rect(Screen.width - 390, Screen.height - 75, 370, 48), notice);
        }

        private void DrawMainMenu()
        {
            float width = Mathf.Min(620, Screen.width - 32);
            float height = Mathf.Min(650, Screen.height - 32);
            GUILayout.BeginArea(new Rect((Screen.width - width) / 2, (Screen.height - height) / 2, width, height), GUI.skin.box);
            GUILayout.Space(18);
            GUILayout.Label("TECH COMPANY SIMULATOR", TitleStyle());
            GUILayout.Label("Версия 0.1 — Фундамент игры", CenterStyle());
            GUILayout.Space(24);
            GUILayout.Label("Название компании");
            companyNameInput = GUILayout.TextField(companyNameInput, 32, GUILayout.Height(30));
            GUILayout.Space(12);
            GUILayout.Label("Год начала: " + selectedYear);
            selectedYear = Mathf.RoundToInt(GUILayout.HorizontalSlider(selectedYear, 1990, 2026));
            GUILayout.BeginHorizontal();
            int[] years = { 1990, 2000, 2010, 2020, 2026 };
            for (int i = 0; i < years.Length; i++)
                if (GUILayout.Button(years[i].ToString())) selectedYear = years[i];
            GUILayout.EndHorizontal();
            GUILayout.Space(12);
            string[] difficulties = { "Казуальная", "Нормальная", "Экстремальная" };
            if (GUILayout.Button("Сложность: " + difficulties[selectedDifficulty] + "  ▾", GUILayout.Height(32)))
                selectedDifficulty = (selectedDifficulty + 1) % difficulties.Length;
            string[] capitals = { "0", "100 000", "1 000 000", "5 000 000", "Песочница" };
            if (GUILayout.Button("Стартовый капитал: " + capitals[selectedCapital] + "  ▾", GUILayout.Height(32)))
                selectedCapital = (selectedCapital + 1) % capitals.Length;
            if (selectedCapital == 4)
                GUILayout.Label("Песочница: практически неограниченные средства. Дополнительные настройки появятся позже.");
            GUILayout.Space(18);
            if (GUILayout.Button("НАЧАТЬ НОВУЮ ИГРУ", GUILayout.Height(44))) StartNewGame();
            if (GUILayout.Button("ЗАГРУЗИТЬ СОХРАНЕНИЕ", GUILayout.Height(36))) LoadGame();
            GUILayout.FlexibleSpace();
            GUILayout.Label("Windows PC • Unity 6.7 LTS • Изометрическая симуляция", CenterStyle());
            GUILayout.EndArea();
        }

        private GUIStyle TitleStyle()
        {
            GUIStyle style = new GUIStyle(GUI.skin.label);
            style.fontSize = 25; style.fontStyle = FontStyle.Bold; style.alignment = TextAnchor.MiddleCenter;
            return style;
        }

        private GUIStyle CenterStyle()
        {
            GUIStyle style = new GUIStyle(GUI.skin.label);
            style.fontSize = 12; style.alignment = TextAnchor.MiddleCenter;
            return style;
        }

        private void StartNewGame()
        {
            scenario = new GameScenario();
            scenario.startYear = Mathf.Clamp(selectedYear, 1990, 2026);
            scenario.difficulty = (GameDifficulty)selectedDifficulty;
            scenario.startingCapital = (StartingCapital)selectedCapital;
            scenario.sandboxMode = scenario.startingCapital == StartingCapital.Sandbox;
            company = new CompanyData();
            company.companyName = string.IsNullOrWhiteSpace(companyNameInput) ? "New Technology" : companyNameInput.Trim();
            company.money = GameRules.GetStartingMoney(scenario.startingCapital);
            clock = new GameClock(scenario.startYear);
            gameStarted = true;
            ShowNotice("Компания создана. Добро пожаловать!");
        }

        private void DrawGameInterface()
        {
            GUILayout.BeginArea(new Rect(16, 16, 390, 235), GUI.skin.box);
            GUILayout.Label(company.companyName, TitleStyle());
            GUILayout.Label("Баланс: " + company.money.ToString("N0") + " $");
            GUILayout.Label("Репутация: " + company.reputation + " / 100");
            GUILayout.Label("Дата: " + clock.CurrentDate.ToString("dd.MM.yyyy"));
            GUILayout.Label("Сложность: " + GameRules.DifficultyName(scenario.difficulty));
            GUILayout.Space(8);
            GUILayout.BeginHorizontal();
            if (GUILayout.Button(clock.IsPaused ? "▶ Продолжить" : "Ⅱ Пауза")) clock.TogglePause();
            int[] speeds = { 1, 2, 4, 6 };
            for (int i = 0; i < speeds.Length; i++)
                if (GUILayout.Button("x" + speeds[i], GUILayout.Width(48))) clock.SetSpeedIndex(i);
            GUILayout.EndHorizontal();
            GUILayout.EndArea();

            GUILayout.BeginArea(new Rect(16, Screen.height - 92, 420, 76), GUI.skin.box);
            GUILayout.Label("Городской участок компании • Изометрический обзор");
            GUILayout.BeginHorizontal();
            if (GUILayout.Button("Сохранить", GUILayout.Height(32))) SaveGame();
            if (GUILayout.Button("Главное меню", GUILayout.Height(32))) ReturnToMenu();
            GUILayout.EndHorizontal();
            GUILayout.EndArea();

            GUILayout.BeginArea(new Rect(Screen.width - 270, 16, 250, 94), GUI.skin.box);
            GUILayout.Label("Симуляция 0.1");
            GUILayout.Label(clock.IsPaused ? "Время остановлено" : "Скорость: x" + clock.SpeedMultiplier);
            GUILayout.Label("Следующий этап: управление компанией");
            GUILayout.EndArea();
        }

        private GameSaveData BuildSave()
        {
            return new GameSaveData {
                gameStarted = gameStarted, scenario = scenario, company = company,
                currentDateTicks = clock.CurrentDate.Ticks, speedIndex = clock.SpeedIndex
            };
        }

        private void SaveGame()
        {
            string error;
            if (SaveSystem.Save(BuildSave(), out error)) ShowNotice("Игра сохранена.");
            else ShowNotice("Ошибка сохранения: " + error);
        }

        private void LoadGame()
        {
            GameSaveData data; string error;
            if (!SaveSystem.TryLoad(out data, out error)) { ShowNotice(error); return; }
            scenario = data.scenario; company = data.company;
            selectedYear = scenario.startYear;
            selectedDifficulty = (int)scenario.difficulty;
            selectedCapital = (int)scenario.startingCapital;
            companyNameInput = company.companyName;
            clock = new GameClock(scenario.startYear);
            clock.Restore(data.currentDateTicks, data.speedIndex, false);
            gameStarted = data.gameStarted;
            if (gameStarted) ShowNotice("Сохранение загружено.");
        }

        private void ReturnToMenu() { SaveGame(); gameStarted = false; }

        private void ShowNotice(string message)
        {
            notice = message;
            noticeUntil = Time.unscaledTime + 4f;
        }
    }
}