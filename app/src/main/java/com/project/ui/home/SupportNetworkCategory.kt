package com.project.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Church
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.Normalizer
import java.util.Locale

data class SupportNetworkCategoryStyle(
    val background: Color,
    val border: Color,
    val icon: SupportNetworkIcon
)

enum class SupportNetworkIcon { FAMILY, WORK, RELIGIOUS, COMMUNITY, HEALTH, OTHER }

fun supportNetworkCategoryStyle(category: String): SupportNetworkCategoryStyle {
    val icon = when (category.normalizedCategoryKey()) {
        "familia" -> SupportNetworkIcon.FAMILY
        "trabalho" -> SupportNetworkIcon.WORK
        "religioso" -> SupportNetworkIcon.RELIGIOUS
        "comunidade" -> SupportNetworkIcon.COMMUNITY
        "saude" -> SupportNetworkIcon.HEALTH
        else -> SupportNetworkIcon.OTHER
    }
    return SupportNetworkCategoryStyle(Color.White, Color.Black, icon)
}

fun SupportNetworkIcon.imageVector(): ImageVector = when (this) {
    SupportNetworkIcon.FAMILY -> Icons.Default.FamilyRestroom
    SupportNetworkIcon.WORK -> Icons.Default.Work
    SupportNetworkIcon.RELIGIOUS -> Icons.Default.Church
    SupportNetworkIcon.COMMUNITY -> Icons.Default.Groups
    SupportNetworkIcon.HEALTH -> Icons.Default.LocalHospital
    SupportNetworkIcon.OTHER -> Icons.Default.Person
}

private fun String.normalizedCategoryKey(): String = Normalizer.normalize(this, Normalizer.Form.NFD)
    .replace("\\p{Mn}+".toRegex(), "")
    .lowercase(Locale.ROOT)
    .filter(Char::isLetterOrDigit)

@Composable
fun SupportNetworkCategoryIcon(category: String, modifier: Modifier = Modifier, tint: Color = Color.Black) {
    Icon(
        imageVector = supportNetworkCategoryStyle(category).icon.imageVector(),
        contentDescription = category.ifBlank { null },
        modifier = modifier,
        tint = tint
    )
}

