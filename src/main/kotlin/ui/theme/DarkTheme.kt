package ui.theme

import java.awt.Color
import javax.swing.ImageIcon

class DarkTheme : Theme {
    override val treeBackground = Color(0xBB86CC)
    override val mainBackground = Color(0x000000)
    override val hoverBackground = Color(0x000000)
    override val downloadIcon = "drawable/dark/ic_download.png"
    override val uploadIcon = "drawable/dark/ic_upload.png"
    override val cloudIcon = "drawable/dark/ic_cloud.png"
    override val changeStyleIcon = "drawable/dark/ic_change_style.png"
    override val bodyBackground = "drawable/dark/main_bg.png"
}