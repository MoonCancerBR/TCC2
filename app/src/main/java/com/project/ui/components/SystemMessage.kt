package com.project.ui.components

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext

enum class SystemMessageType(
    val icon: String,
    val defaultTitle: String
) {
    Success(icon = "✓", defaultTitle = "Operação concluída"),
    Warning(icon = "!", defaultTitle = "Atenção"),
    Error(icon = "×", defaultTitle = "Não foi possível concluir")
}

class SystemMessageHost internal constructor(
    private val context: Context,
    private val primaryColor: Int,
    private val errorColor: Int,
    private val surfaceColor: Int,
    private val onSurfaceColor: Int
) {
    fun success(message: String, title: String = SystemMessageType.Success.defaultTitle) {
        show(SystemMessageType.Success, title, message)
    }

    fun warning(message: String, title: String = SystemMessageType.Warning.defaultTitle) {
        show(SystemMessageType.Warning, title, message)
    }

    fun error(message: String, title: String = SystemMessageType.Error.defaultTitle) {
        show(SystemMessageType.Error, title, message, Toast.LENGTH_LONG)
    }

    fun show(
        type: SystemMessageType,
        title: String = type.defaultTitle,
        message: String,
        duration: Int = Toast.LENGTH_SHORT
    ) {
        showSystemMessage(
            context = context,
            type = type,
            title = title,
            message = message,
            duration = duration,
            primaryColor = primaryColor,
            errorColor = errorColor,
            surfaceColor = surfaceColor,
            onSurfaceColor = onSurfaceColor
        )
    }
}

@Composable
fun rememberSystemMessageHost(): SystemMessageHost {
    val context = LocalContext.current.applicationContext
    val primaryColor = MaterialTheme.colorScheme.primary.toArgb()
    val errorColor = MaterialTheme.colorScheme.error.toArgb()
    val surfaceColor = MaterialTheme.colorScheme.surface.toArgb()
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface.toArgb()

    return remember(context, primaryColor, errorColor, surfaceColor, onSurfaceColor) {
        SystemMessageHost(
            context = context,
            primaryColor = primaryColor,
            errorColor = errorColor,
            surfaceColor = surfaceColor,
            onSurfaceColor = onSurfaceColor
        )
    }
}

fun showSystemMessage(
    context: Context,
    type: SystemMessageType,
    title: String = type.defaultTitle,
    message: String,
    duration: Int = Toast.LENGTH_SHORT,
    primaryColor: Int = Color(0xFF6650A4).toArgb(),
    errorColor: Int = Color(0xFFBA1A1A).toArgb(),
    surfaceColor: Int = Color.White.toArgb(),
    onSurfaceColor: Int = Color(0xFF1C1B1F).toArgb()
) {
    val accentColor = when (type) {
        SystemMessageType.Success -> primaryColor
        SystemMessageType.Warning -> primaryColor
        SystemMessageType.Error -> errorColor
    }

    val radius = 16f * context.resources.displayMetrics.density
    val horizontalPadding = (16 * context.resources.displayMetrics.density).toInt()
    val verticalPadding = (12 * context.resources.displayMetrics.density).toInt()

    val container = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding)
        background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(surfaceColor)
            setStroke((1 * context.resources.displayMetrics.density).toInt(), accentColor)
        }
        elevation = 8f * context.resources.displayMetrics.density
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val iconView = TextView(context).apply {
        text = type.icon
        textSize = 18f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(accentColor)
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(accentColor.withAlpha(0x1F))
        }
        layoutParams = LinearLayout.LayoutParams(
            (32 * context.resources.displayMetrics.density).toInt(),
            (32 * context.resources.displayMetrics.density).toInt()
        ).apply {
            marginEnd = (12 * context.resources.displayMetrics.density).toInt()
        }
    }

    val textContainer = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
    }

    val titleView = TextView(context).apply {
        text = title
        textSize = 14f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(onSurfaceColor)
    }

    val messageView = TextView(context).apply {
        text = message
        textSize = 13f
        setTextColor(onSurfaceColor.withAlpha(0xCC))
        maxLines = 2
    }

    textContainer.addView(titleView)
    textContainer.addView(messageView)
    container.addView(iconView)
    container.addView(textContainer)

    Toast(context).apply {
        this.duration = duration
        setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, 0, (72 * context.resources.displayMetrics.density).toInt())
        view = container
        show()
    }
}

private fun Int.withAlpha(alpha: Int): Int {
    return (this and 0x00FFFFFF) or (alpha shl 24)
}
