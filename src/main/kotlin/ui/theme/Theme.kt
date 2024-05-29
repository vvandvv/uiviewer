package ui.theme

import java.awt.Color
import javax.swing.ImageIcon

interface Theme {
    val treeBackground: Color
    val mainBackground: Color
    val hoverBackground: Color
    val downloadIcon: String
    val uploadIcon: String
    val cloudIcon: String
    val changeStyleIcon: String
    val bodyBackground: String
}