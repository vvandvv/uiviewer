package ui.theme

import java.awt.Color
import javax.swing.ImageIcon

class LightTheme : Theme {
    override val treeBackground = Color(0xBB86CC)
    override val mainBackground = Color(0x000000)
    override val hoverBackground = Color(0x000000)
    override val downloadIcon = "drawable/light/ic_download.png"
    override val uploadIcon = "drawable/light/ic_upload.png"
    override val cloudIcon = "drawable/light/ic_cloud.png"
    override val changeStyleIcon = "drawable/light/ic_change_style.png"
    override val bodyBackground = "drawable/light/main_bg.png"
}