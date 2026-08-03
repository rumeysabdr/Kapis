package com.rumeysa.kapis.core.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryVisual(val icon: ImageVector, val backgroundColor: Color)

fun getCategoryVisual(category: String): CategoryVisual {
    val lower = category.lowercase()
    return when {
        lower.contains("kahve") || lower.contains("cafe") -> CategoryVisual(Icons.Default.LocalCafe, Color(0xFFD4A574))
        lower.contains("müzik") || lower.contains("konser") || lower.contains("bar") -> CategoryVisual(Icons.Default.MusicNote, Color(0xFF6B4FA0))
        lower.contains("yemek") || lower.contains("restoran") -> CategoryVisual(Icons.Default.Restaurant, Color(0xFFE07856))
        lower.contains("doğa") || lower.contains("park") || lower.contains("açık") -> CategoryVisual(Icons.Default.Park, Color(0xFF5B9C6E))
        lower.contains("festival") || lower.contains("etkinlik") -> CategoryVisual(Icons.Default.Celebration, Color(0xFFE0567A))
        else -> CategoryVisual(Icons.Default.LocalCafe, Color(0xFF8A8A8A))
    }
}