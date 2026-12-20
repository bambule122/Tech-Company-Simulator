#if UNITY_EDITOR
using System.IO;
using UnityEditor;
using UnityEditor.Build.Reporting;
using UnityEngine;

namespace MMO.Creator.Editor
{
    public static class AndroidBuild
    {
        public static void Build()
        {
            EditorUserBuildSettings.SwitchActiveBuildTarget(BuildTargetGroup.Android, BuildTarget.Android);
            PlayerSettings.productName = "MMO Creator: World Simulator";
            PlayerSettings.applicationIdentifier = "com.mmocreator.worldsimulator";
            PlayerSettings.bundleVersion = "0.1.0";
            PlayerSettings.Android.minSdkVersion = Android最低Sdk();
            PlayerSettings.SetScriptingBackend(BuildTargetGroup.Android, ScriptingImplementation.IL2CPP);
            PlayerSettings.Android.targetArchitectures = AndroidArchitecture.ARM64;
            string output = System.Environment.GetEnvironmentVariable("APK_OUTPUT") ?? "Build/MMO_Creator_World_Simulator.apk";
            Directory.CreateDirectory(Path.GetDirectoryName(output));
            var options = new BuildPlayerOptions
            {
                scenes = new string[0],
                locationPathName = output,
                target = BuildTarget.Android,
                options = BuildOptions.None
            };
            BuildReport report = BuildPipeline.BuildPlayer(options);
            if (report.summary.result != BuildResult.Succeeded)
                throw new System.Exception($"Android build failed: {report.summary.result}, errors: {report.summary.totalErrors}");
            Debug.Log($"APK created: {output} ({report.summary.totalSize} bytes)");
        }

        private static Android最低Sdk Android最低Sdk() => Android最低Sdk.AndroidApiLevel26;
    }
}
#endif