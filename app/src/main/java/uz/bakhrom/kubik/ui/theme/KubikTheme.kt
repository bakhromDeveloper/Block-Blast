package uz.bakhrom.kubik.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/** O'yin o'z ranglaridan foydalanadi — tizim (dynamic) ranglari va kun/tun rejimiga bog'liq emas. */
private val ColorScheme = darkColorScheme()

@Composable
fun KubikTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColorScheme, content = content)
}
