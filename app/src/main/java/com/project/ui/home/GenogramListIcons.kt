package com.project.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SocialDistance
import androidx.compose.material.icons.filled.SyncDisabled
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.Normalizer
import java.util.Locale

fun unionStatusIcon(status: String): ImageVector {
    return when (status.normalizedGenogramListIconKey()) {
        "ativo" -> Icons.Default.Favorite
        "separado" -> Icons.Default.SyncDisabled
        "divorciado" -> Icons.Default.HeartBroken
        else -> Icons.Default.Person
    }
}

fun filiationNatureIcon(nature: String): ImageVector {
    return when (nature.normalizedGenogramListIconKey()) {
        "biologico" -> Icons.Default.FamilyRestroom
        "adotivo" -> Icons.Default.VolunteerActivism
        "criacao" -> Icons.Default.Home
        else -> Icons.Default.Person
    }
}

fun emotionalBondScopeIcon(scope: String): ImageVector {
    return when (scope.normalizedGenogramListIconKey()) {
        "muitoproximo" -> Icons.Default.Favorite
        "proximo" -> Icons.Default.FavoriteBorder
        "distante" -> Icons.Default.SocialDistance
        "conflituoso" -> Icons.Default.Warning
        "rompido" -> Icons.Default.HeartBroken
        else -> Icons.Default.Person
    }
}

private fun String.normalizedGenogramListIconKey(): String {
    val withoutAccents = Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")

    return withoutAccents
        .lowercase(Locale.ROOT)
        .filter { it.isLetterOrDigit() }
}
