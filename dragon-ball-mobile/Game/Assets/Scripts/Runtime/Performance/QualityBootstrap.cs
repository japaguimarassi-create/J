using UnityEngine;

namespace FracturedDestiny
{
    public static class QualityBootstrap
    {
        public enum DeviceTier
        {
            Low,
            Balanced,
            High
        }

        public static DeviceTier CurrentTier { get; private set; }

        public static void Apply()
        {
            var ramMb = SystemInfo.systemMemorySize;
            var gpuMemoryMb = SystemInfo.graphicsMemorySize;
            var isLow = ramMb < 4500 || (gpuMemoryMb > 0 && gpuMemoryMb < 900);
            var isHigh = ramMb >= 8000 && gpuMemoryMb >= 3000;

            CurrentTier = isLow
                ? DeviceTier.Low
                : isHigh ? DeviceTier.High : DeviceTier.Balanced;

            QualitySettings.vSyncCount = 0;
            QualitySettings.shadows = CurrentTier == DeviceTier.Low
                ? ShadowQuality.Disable
                : CurrentTier == DeviceTier.Balanced ? ShadowQuality.HardOnly : ShadowQuality.All;
            QualitySettings.shadowResolution = CurrentTier == DeviceTier.High
                ? ShadowResolution.Medium
                : ShadowResolution.Low;
            QualitySettings.shadowDistance = CurrentTier == DeviceTier.High
                ? 45f
                : CurrentTier == DeviceTier.Balanced ? 24f : 0f;
            QualitySettings.pixelLightCount = CurrentTier == DeviceTier.High ? 2 : 1;
            QualitySettings.lodBias = CurrentTier == DeviceTier.High
                ? 1.5f
                : CurrentTier == DeviceTier.Balanced ? 1f : 0.55f;
            QualitySettings.maximumLODLevel = CurrentTier == DeviceTier.Low ? 1 : 0;
            Application.targetFrameRate = CurrentTier == DeviceTier.Low ? 30 : 60;

            Debug.Log(
                "Fractured Destiny device tier: " + CurrentTier +
                " | RAM MB: " + ramMb +
                " | GPU memory MB: " + gpuMemoryMb);
        }
    }
}
