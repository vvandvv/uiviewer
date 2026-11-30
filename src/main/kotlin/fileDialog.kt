import java.io.File
import javax.imageio.ImageIO
import javax.swing.JFileChooser
import javax.swing.filechooser.FileFilter
import javax.swing.filechooser.FileNameExtensionFilter

data class LoadResult(val xmlFile: File, val screenshotFile: File)

fun showLoadDialog(initialDir: File? = null): LoadResult? {
    val chooser = JFileChooser()
    if (initialDir != null && initialDir.exists()) chooser.currentDirectory = initialDir
    chooser.dialogTitle = "Select UI hierarchy XML file"
    chooser.fileFilter = FileNameExtensionFilter("UI Automator dump (*.uix, *.xml)", "uix", "xml")
    val result = chooser.showOpenDialog(null)
    if (result != JFileChooser.APPROVE_OPTION) return null
    val xmlFile = chooser.selectedFile

    val pngChooser = JFileChooser()
    if (initialDir != null && initialDir.exists()) pngChooser.currentDirectory = initialDir
    pngChooser.dialogTitle = "Select screenshot PNG file"
    pngChooser.fileFilter = FileNameExtensionFilter("PNG image (*.png)", "png")
    val result2 = pngChooser.showOpenDialog(null)
    if (result2 != JFileChooser.APPROVE_OPTION) return null
    val pngFile = pngChooser.selectedFile

    return LoadResult(xmlFile, pngFile)
}

data class SaveResult(val xmlSaved: Boolean, val pngSaved: Boolean, val directory: File)

fun showSaveDialog(
    xmlSource: File,
    screenshot: java.awt.image.BufferedImage
): SaveResult {
    val chooser = JFileChooser()
    chooser.fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
    chooser.dialogTitle = "Select a folder to save XML and screenshot"
    val result = chooser.showOpenDialog(null)
    if (result != JFileChooser.APPROVE_OPTION) {
        return SaveResult(false, false, File(""))
    }

    val dir = chooser.selectedFile
    val timestamp = System.currentTimeMillis()
    val xmlDest = File(dir, "uiautomator_$timestamp.uix")
    val pngDest = File(dir, "screenshot_$timestamp.png")

    var xmlOk = false
    var pngOk = false
    try {
        xmlSource.copyTo(xmlDest, overwrite = true)
        xmlOk = true
    } catch (_: Exception) {}

    try {
        ImageIO.write(screenshot, "png", pngDest)
        pngOk = true
    } catch (_: Exception) {}

    return SaveResult(xmlOk, pngOk, dir)
}