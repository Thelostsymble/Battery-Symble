package com.example.data.model

data class AppPowerStats(
    val packageName: String,
    val appName: String,
    val foregroundTimeMs: Long,
    val estimatedPowerMah: Double,
    val percentageOfTotal: Float,
    val category: String, // e.g. "Gaming", "Social", "Entertainment", "System", "Utility"
    val iconName: String // name of the icon to map to a standard Material Icon
) {
    val formattedTime: String
        get() {
            val totalSeconds = foregroundTimeMs / 1000
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            return when {
                hours > 0 -> "${hours}h ${minutes}m"
                minutes > 0 -> "${minutes}m"
                else -> "${totalSeconds % 60}s"
            }
        }
}
