import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.toPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.android.ddmlib.IDevice
import com.detc.uiviewer.DebugBridge
import com.detc.uiviewer.UiAutomatorHelper
import com.detc.uiviewer.UiAutomatorModel
import com.detc.uiviewer.tree.BasicTreeNode
import ui.theme.ThemeWrapper
import ui.tree.NodeModel
import ui.tree.toNodeModel
import java.awt.image.BufferedImage
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import java.util.prefs.Preferences
import kotlin.concurrent.thread

private val LAST_DEVICE_PREFS: Preferences = Preferences.userRoot()
private const val KEY_LAST_DEVICE = "last_device_serial"

private object CapPaths {
    val EXE_DIR: File by lazy {
        val cs = CapPaths::class.java.protectionDomain.codeSource
        if (cs != null) {
            val loc = cs.location.toString()
            val path = if (loc.startsWith("jar:")) {
                loc.removePrefix("jar:").substringBefore("!")
            } else {
                loc
            }
            try {
                val dir = File(java.net.URL(path).toURI())
                if (dir.isFile) dir.parentFile ?: File(".")
                else if (dir.exists()) dir
                else File(".")
            } catch (e: Exception) {
                File(".")
            }
        } else File(".")
    }
    val UICAP_DIR: File by lazy { File(EXE_DIR, "uicap").also { it.mkdirs() } }
}

private fun nextIndex(prefix: String): Int {
    val dir = CapPaths.UICAP_DIR
    val files = dir.listFiles { f -> f.name.startsWith(prefix) && f.name.endsWith(".png") } ?: return 0
    return files.size
}

private fun saveCapture(prefix: String, image: BufferedImage, xmlSrc: File): String {
    val dir = CapPaths.UICAP_DIR
    val idx = nextIndex(prefix)
    val base = String.format("%s_%03d", prefix, idx)
    val pngFile = File(dir, "$base.png")
    val xmlFile = File(dir, "$base.xml")
    java.io.FileOutputStream(pngFile).use { fos ->
        javax.imageio.ImageIO.write(image, "png", fos)
    }
    xmlSrc.copyTo(xmlFile, overwrite = true)
    return base
}

private fun saveCurrent(image: BufferedImage, xmlSrc: File): Boolean {
    val dir = CapPaths.UICAP_DIR
    val pngFile = File(dir, "current.png")
    val xmlFile = File(dir, "current.xml")
    val baos = java.io.ByteArrayOutputStream()
    javax.imageio.ImageIO.write(image, "png", baos)
    val newPngBytes = baos.toByteArray()
    val newXml = xmlSrc.readText()
    if (pngFile.exists() && xmlFile.exists()) {
        val oldPng = pngFile.readBytes()
        val oldXml = xmlFile.readText()
        if (oldPng.contentEquals(newPngBytes) && oldXml == newXml) return false
    }
    java.io.FileOutputStream(pngFile).use { it.write(newPngBytes) }
    xmlFile.writeText(newXml)
    return true
}

@Composable
@Preview
fun app() {
    var isLoading by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("Load UI to memory...") }
    val theme = remember { mutableStateOf(ThemeWrapper()) }
    val defaultPainter = painterResource("drawable/view_bg.png")
    var backgroundPainter by remember { mutableStateOf(defaultPainter) }
    var model by remember { mutableStateOf<UiAutomatorModel?>(null) }
    var currentScreenshotImage by remember { mutableStateOf<BufferedImage?>(null) }
    var currentXmlFile by remember { mutableStateOf<File?>(null) }
    var rootNodeModels by remember { mutableStateOf<List<NodeModel>>(emptyList()) }
    var selectedJavaNode by remember { mutableStateOf<BasicTreeNode?>(null) }
    var hoverJavaNode by remember { mutableStateOf<BasicTreeNode?>(null) }
    var screenshotHoverNode by remember { mutableStateOf<BasicTreeNode?>(null) }
    var hierarchyHoverNode by remember { mutableStateOf<BasicTreeNode?>(null) }
    val selectionBack = remember { ArrayDeque<BasicTreeNode?>() }
    val selectionForward = remember { ArrayDeque<BasicTreeNode?>() }
    var canBack by remember { mutableStateOf(false) }
    var canForward by remember { mutableStateOf(false) }

    fun setSelectedNode(node: BasicTreeNode?) {
        if (selectedJavaNode !== node) {
            selectionBack.addLast(selectedJavaNode)
            if (selectionBack.size > 100) selectionBack.removeFirst()
            selectedJavaNode = node
            selectionForward.clear()
            canBack = selectionBack.isNotEmpty()
            canForward = false
        }
    }

    fun backSelection() {
        if (selectionBack.isNotEmpty()) {
            selectionForward.addLast(selectedJavaNode)
            selectedJavaNode = selectionBack.removeLast()
            canBack = selectionBack.isNotEmpty()
            canForward = true
        }
    }

    fun forwardSelection() {
        if (selectionForward.isNotEmpty()) {
            selectionBack.addLast(selectedJavaNode)
            selectedJavaNode = selectionForward.removeLast()
            canBack = true
            canForward = selectionForward.isNotEmpty()
        }
    }

    fun clearSelectionHistories() {
        selectionBack.clear()
        selectionForward.clear()
        canBack = false
        canForward = false
    }

    var deviceList by remember { mutableStateOf<List<IDevice>>(emptyList()) }
    var selectedDeviceSerial by remember {
        mutableStateOf(LAST_DEVICE_PREFS.get(KEY_LAST_DEVICE, null))
    }

    var searchKeyword by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<BasicTreeNode>>(emptyList()) }
    var searchIndex by remember { mutableStateOf(0) }

    var lastClickX by remember { mutableIntStateOf(-1) }
    var lastClickY by remember { mutableIntStateOf(-1) }
    var clickChain by remember { mutableStateOf<List<BasicTreeNode>>(emptyList()) }

    var isAutoCapturing by remember { mutableStateOf(false) }
    var isAutoStopping by remember { mutableStateOf(false) }
    val autoCaptureRunning = AtomicBoolean(false)
    var isLoadDialogOpen by remember { mutableStateOf(false) }

    fun refreshDevices() {
        deviceList = DebugBridge.getDevices()
        if (deviceList.isNotEmpty() && selectedDeviceSerial !in deviceList.map { it.serialNumber }) {
            selectedDeviceSerial = deviceList[0].serialNumber
        }
    }

    fun applyResult(result: UiAutomatorHelper.UiAutomatorResult) {
        backgroundPainter = result.screenshot.toPainter()
        currentScreenshotImage = result.screenshot
        currentXmlFile = result.uiHierarchy
        model = result.model
        val root = result.model.xmlRootNode
        rootNodeModels = listOf(root.toNodeModel())
        clearSelectionHistories()
        selectedJavaNode = null
        hoverJavaNode = null
        screenshotHoverNode = null
        hierarchyHoverNode = null
        searchResults = emptyList()
        searchIndex = 0
    }

    val dumpLock = Any()

    fun doDump() {
        val serial = selectedDeviceSerial
        val device = deviceList.firstOrNull { it.serialNumber == serial }
        if (device == null) {
            notice = "No device selected"
            return
        }
        isLoading = true
        thread(start = true) {
            try {
                val result = synchronized(dumpLock) { UiAutomatorHelper.takeSnapshot(device, null) }
                if (result != null) {
                    applyResult(result)
                    notice = "UI loaded to view only (memory)"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                notice = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun doManualCapture() {
        val serial = selectedDeviceSerial
        val device = deviceList.firstOrNull { it.serialNumber == serial }
        if (device == null) {
            notice = "No device selected"
            return
        }
        isLoading = true
        thread(start = true) {
            try {
                val result = synchronized(dumpLock) { UiAutomatorHelper.takeSnapshot(device, null) }
                if (result != null) {
                    applyResult(result)
                    val saved = saveCapture("mancap", result.screenshot, result.uiHierarchy)
                    notice = "Manual captured: $saved"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                notice = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun doAutoCaptureToggle() {
        if (isAutoCapturing) {
            isAutoStopping = true
            autoCaptureRunning.set(false)
            notice = "Stopping auto capture..."
            return
        }
        val serial = selectedDeviceSerial
        val device = deviceList.firstOrNull { it.serialNumber == serial }
        if (device == null) {
            notice = "No device selected"
            return
        }
        isAutoCapturing = true
        isAutoStopping = false
        autoCaptureRunning.set(true)
        notice = "Auto capture started — watching for changes..."
        thread(start = true) {
            var lastXml: String? = null
            var stableSince = 0L
            val pollInterval = 4500L
            val stableThreshold = 3000L
            while (autoCaptureRunning.get()) {
                try {
                    synchronized(dumpLock) {
                        val result = UiAutomatorHelper.takeSnapshot(device, null)
                        if (result != null) {
                            val xmlText = result.uiHierarchy.readText()
                            val changed = xmlText != lastXml
                            if (changed) {
                                lastXml = xmlText
                                stableSince = System.currentTimeMillis()
                            }
                            if (System.currentTimeMillis() - stableSince > stableThreshold && changed) {
                                saveCapture("autocap", result.screenshot, result.uiHierarchy)
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                var slept = 0L
                while (slept < pollInterval && autoCaptureRunning.get()) {
                    Thread.sleep(200)
                    slept += 200
                }
            }
            isAutoCapturing = false
            isAutoStopping = false
            notice = "Auto capture stopped"
        }
    }

    fun doClear() {
        model = null
        rootNodeModels = emptyList()
        clearSelectionHistories()
        selectedJavaNode = null
        hoverJavaNode = null
        screenshotHoverNode = null
        hierarchyHoverNode = null
        backgroundPainter = defaultPainter
        currentScreenshotImage = null
        currentXmlFile = null
        searchResults = emptyList()
        searchKeyword = ""
        searchIndex = 0
        notice = ""
    }

    fun doSearch(kw: String) {
        searchKeyword = kw
        if (kw.isBlank() || model == null) {
            searchResults = emptyList()
            searchIndex = 0
            return
        }
        val fields = setOf("class", "resource-id")
        searchResults = model!!.searchNodes(kw.trim(), fields)
        searchIndex = 0
        if (searchResults.isNotEmpty()) {
            setSelectedNode(searchResults[0])
        }
    }

    fun doSearchPrev() {
        if (searchResults.isEmpty()) return
        searchIndex = if (searchIndex <= 0) searchResults.size - 1 else searchIndex - 1
        setSelectedNode(searchResults[searchIndex])
    }

    fun doSearchNext() {
        if (searchResults.isEmpty()) return
        searchIndex = if (searchIndex >= searchResults.size - 1) 0 else searchIndex + 1
        setSelectedNode(searchResults[searchIndex])
    }

    fun doSearchClear() {
        searchResults = emptyList()
        searchIndex = 0
    }

    fun doLoadLocal() {
        if (isLoadDialogOpen) return
        isLoadDialogOpen = true
        thread(start = true) {
            val result = showLoadDialog(initialDir = CapPaths.UICAP_DIR)
            isLoadDialogOpen = false
            if (result == null) return@thread
            isLoading = true
            try {
                val newModel = UiAutomatorModel(result.xmlFile)
                val image = javax.imageio.ImageIO.read(result.screenshotFile)
                backgroundPainter = image.toPainter()
                currentScreenshotImage = image
                currentXmlFile = result.xmlFile
                model = newModel
                rootNodeModels = listOf(newModel.xmlRootNode.toNodeModel())
                clearSelectionHistories()
                selectedJavaNode = null
                hoverJavaNode = null
                screenshotHoverNode = null
                hierarchyHoverNode = null
                searchResults = emptyList()
                searchKeyword = ""
                notice = "Loaded local files: ${result.xmlFile.name}"
            } catch (e: Exception) {
                e.printStackTrace()
                notice = "Error loading local files: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun doSaveCurrent() {
        val xmlFile = currentXmlFile
        val screenshot = currentScreenshotImage
        if (xmlFile == null || screenshot == null) {
            notice = "Nothing to save"
            return
        }
        val saved = saveCurrent(screenshot, xmlFile)
        notice = if (saved) "Saved to uicap/current.*" else "Unchanged, skipped"
    }

    LaunchedEffect(Unit) { refreshDevices() }

    LaunchedEffect(selectedDeviceSerial) {
        LAST_DEVICE_PREFS.put(KEY_LAST_DEVICE, selectedDeviceSerial ?: "")
    }

    Scaffold(
        topBar = {
            appBar(
                devices = deviceList,
                selectedDeviceSerial = selectedDeviceSerial,
                onDeviceSelected = { serial -> selectedDeviceSerial = serial },
                onDevicesRefreshed = { refreshDevices() },
                searchKeyword = searchKeyword,
                searchResultsCount = searchResults.size,
                searchIndex = searchIndex,
                onSearchKeywordChanged = { kw -> doSearch(kw) },
                onSearchPrev = { doSearchPrev() },
                onSearchNext = { doSearchNext() },
                onSearchClear = { doSearchClear() },
                btnDumpOnClick = { doDump() },
                btnCaptureOnClick = { doManualCapture() },
                btnAutoCaptureToggle = { doAutoCaptureToggle() },
                isAutoCapturing = isAutoCapturing,
                isAutoStopping = isAutoStopping,
                btnSaveOnClick = { doSaveCurrent() },
                btnLoadOnClick = { doLoadLocal() },
                btnClearOnClick = { doClear() },
                btnThemeOnClick = { theme.value.toggleMode() },
                theme = theme.value
            )
        },
        content = {
            appBody(
                backgroundPainter = backgroundPainter,
                screenshotImage = currentScreenshotImage,
                model = model,
                rootNodeModels = rootNodeModels,
                selectedJavaNode = selectedJavaNode,
                hoverJavaNode = hoverJavaNode,
                screenshotHoverNode = screenshotHoverNode,
                canBack = canBack,
                canForward = canForward,
                onScreenshotHover = {
                    screenshotHoverNode = it
                    hoverJavaNode = it ?: hierarchyHoverNode
                },
                onHierarchyHover = {
                    hierarchyHoverNode = it
                    hoverJavaNode = screenshotHoverNode ?: it
                },
                onNodeClick = { foundNode, origX, origY ->
                    val m = model
                    if (m != null) {
                        val chain = m.getAllNodesAtPoint(origX, origY)
                        if (chain.isNotEmpty()) {
                            val group = chain.sameBoundsGroup()
                            val sameSpot = (origX == lastClickX && origY == lastClickY)
                            if (sameSpot && selectedJavaNode != null && selectedJavaNode in group && group.size > 1) {
                                val curIdx = group.indexOf(selectedJavaNode)
                                val nextIdx = (curIdx + 1) % group.size
                                val next = group[nextIdx]
                                setSelectedNode(next)
                                m.setSelectedNode(next)
                            } else {
                                val initial = group.first()
                                setSelectedNode(initial)
                                m.setSelectedNode(initial)
                            }
                            lastClickX = origX
                            lastClickY = origY
                            clickChain = chain
                        } else {
                            setSelectedNode(foundNode)
                            m.setSelectedNode(foundNode)
                        }
                    } else {
                        setSelectedNode(foundNode)
                    }
                },
                onTreeNodeSelected = { nodeModel ->
                    setSelectedNode(nodeModel?.javaNode)
                },
                onBack = { backSelection() },
                onForward = { forwardSelection() }
            )
            loaderDialog(
                showSelf = isLoading,
                notice = notice,
                onDismiss = { isLoading = false }
            )
        }
    )
}

fun main() = application {
    LocalLogger.init("code.log")
    DebugBridge.init()
    val windowState = rememberWindowState(size = DpSize(1280.dp, 720.dp))
    Window(
        state = windowState,
        onCloseRequest = {
            LocalLogger.close()
            DebugBridge.terminate()
            exitApplication()
        },
        title = "UIViewer"
    ) {
        app()
    }
}