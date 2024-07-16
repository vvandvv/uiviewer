package ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.awt.Color

class ThemeWrapper(theme: Theme = DarkTheme()) : Theme {
    private var isDark: Boolean = true
    private var currentTheme by mutableStateOf(theme)
    override val treeBackground: Color
        get() = currentTheme.hoverBackground
    override val mainBackground: Color
        get() = currentTheme.mainBackground
    override val hoverBackground: Color
        get() = currentTheme.hoverBackground
    override val downloadIcon: String
        get() = currentTheme.downloadIcon
    override val uploadIcon: String
        get() = currentTheme.uploadIcon
    override val cloudIcon: String
        get() = currentTheme.cloudIcon
    override val changeStyleIcon: String
        get() = currentTheme.changeStyleIcon
    override val bodyBackground: String
        get() = currentTheme.bodyBackground
    fun toggleMode() {
        if (isDark) {
            currentTheme = LightTheme();
            isDark = false;
        } else {
            currentTheme = DarkTheme();
            isDark = true;
        }
    }
}