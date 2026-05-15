package com.example.gramawastetracker.data.model

enum class WasteType {
    DRY, WET
}

data class WasteGuideItem(
    val title: String,
    val description: String,
    val examples: List<String>,
    val wasteType: WasteType
)
