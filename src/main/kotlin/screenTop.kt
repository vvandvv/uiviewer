import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.ddmlib.IDevice
import ui.theme.Theme

private val BgToolbar = Color(0xFFF5F5F7)
private val BgSearchGroup = Color(0xFFEAEAF0)
private val TextPrimary = Color(0xFF1D1D1F)
private val TextSecondary = Color(0xFF86868B)
private val Divider = Color(0xFFD2D2D7)
private val IconDefault = Color(0xFF3C3C43)
private val IconDisabled = Color(0xFFC7C7CC)
private val Accent = Color(0xFF007AFF)
private val RecordRed = Color(0xFFFF3B30)
private val BgAction = Color(0xFFFFFFFF)

@Composable
fun appBar(
    devices: List<IDevice>,
    selectedDeviceSerial: String?,
    onDeviceSelected: (String?) -> Unit,
    onDevicesRefreshed: () -> Unit,
    searchKeyword: String,
    searchResultsCount: Int,
    searchIndex: Int,
    onSearchKeywordChanged: (String) -> Unit,
    onSearchPrev: () -> Unit,
    onSearchNext: () -> Unit,
    onSearchClear: () -> Unit,
    btnDumpOnClick: () -> Unit,
    btnCaptureOnClick: () -> Unit,
    btnAutoCaptureToggle: () -> Unit,
    isAutoCapturing: Boolean,
    isAutoStopping: Boolean,
    btnSaveOnClick: () -> Unit,
    btnLoadOnClick: () -> Unit,
    btnClearOnClick: () -> Unit,
    btnThemeOnClick: () -> Unit,
    theme: Theme
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "UIViewer",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = TextPrimary
                )

                VerticalDivider()

                DeviceSelector(
                    devices = devices,
                    selectedSerial = selectedDeviceSerial,
                    onDeviceSelected = onDeviceSelected,
                    onRefresh = onDevicesRefreshed
                )

                VerticalDivider()

                SearchBar(
                    keyword = searchKeyword,
                    resultCount = searchResultsCount,
                    currentIndex = searchIndex,
                    onKeywordChanged = onSearchKeywordChanged,
                    onPrev = onSearchPrev,
                    onNext = onSearchNext,
                    onClear = onSearchClear
                )
            }
        },
        navigationIcon = {
            IconPill(
                onClick = btnThemeOnClick,
                bg = BgAction,
                size = 30.dp
            ) {
                Icon(
                    painter = painterResource(theme.changeStyleIcon),
                    contentDescription = null,
                    tint = IconDefault,
                    modifier = Modifier.size(16.dp)
                )
            }
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(end = 10.dp)
            ) {
                IconPill(onClick = btnDumpOnClick, bg = BgAction, size = 30.dp) { dumpIcon() }
                IconPill(
                    onClick = btnCaptureOnClick,
                    onLongClick = btnAutoCaptureToggle,
                    enabled = !isAutoStopping,
                    bg = when {
                        isAutoStopping -> Color(0xFFFFE8E8)
                        isAutoCapturing -> Color(0xFFFFF0F0)
                        else -> BgAction
                    },
                    size = 30.dp
                ) {
                    CaptureCenterIcon(isAutoCapturing, isAutoStopping)
                }
                IconPill(onClick = btnSaveOnClick, bg = BgAction, size = 30.dp) { saveIcon() }
                IconPill(onClick = btnLoadOnClick, bg = BgAction, size = 30.dp) { loadIcon() }
                IconPill(onClick = btnClearOnClick, bg = BgAction, size = 30.dp) { clearIcon() }
            }
        },
        elevation = 0.dp,
        backgroundColor = BgToolbar,
        modifier = Modifier.height(40.dp)
    )
}

@Composable
private fun IconPill(
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    bg: Color = BgAction,
    size: androidx.compose.ui.unit.Dp = 30.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .background(bg, RoundedCornerShape(6.dp))
            .then(
                if (onLongClick != null && enabled) {
                    Modifier.pointerInput(onClick, onLongClick) {
                        detectTapGestures(
                            onTap = { onClick() },
                            onLongPress = { onLongClick() }
                        )
                    }
                } else if (enabled) {
                    Modifier.clickable(
                        onClick = onClick,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun VerticalDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(18.dp)
            .background(Divider)
    )
}

@Composable
private fun DeviceSelector(
    devices: List<IDevice>,
    selectedSerial: String?,
    onDeviceSelected: (String?) -> Unit,
    onRefresh: () -> Unit
) {
    val currentIndex = devices.indexOfFirst { it.serialNumber == selectedSerial }.let {
        if (it < 0) {
            if (devices.isNotEmpty()) {
                onDeviceSelected(devices[0].serialNumber)
                0
            } else -1
        } else it
    }

    val hasMultiple = devices.size > 1
    val canPrev = hasMultiple && currentIndex > 0
    val canNext = hasMultiple && currentIndex < devices.size - 1
    val currentDevice = if (currentIndex >= 0 && currentIndex < devices.size) devices[currentIndex] else null

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Box(modifier = Modifier.size(26.dp).clickable(enabled = canPrev, interactionSource = remember { MutableInteractionSource() }, indication = null) { if (canPrev) onDeviceSelected(devices[currentIndex - 1].serialNumber) }, contentAlignment = Alignment.Center) {
            ChevronLeft(if (canPrev) IconDefault else IconDisabled)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy((-3).dp),
            modifier = Modifier.width(160.dp)
        ) {
            Text(
                text = currentDevice?.serialNumber ?: "No device",
                fontSize = 13.sp,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium,
                lineHeight = 14.sp
            )
            val model = currentDevice?.let { d ->
                try { d.getProperty("ro.product.model") } catch (_: Exception) { null }
            }
            if (!model.isNullOrBlank()) {
                Text(
                    text = model,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 12.sp
                )
            }
        }

        Box(modifier = Modifier.size(26.dp).clickable(enabled = canNext, interactionSource = remember { MutableInteractionSource() }, indication = null) { if (canNext) onDeviceSelected(devices[currentIndex + 1].serialNumber) }, contentAlignment = Alignment.Center) {
            ChevronRight(if (canNext) IconDefault else IconDisabled)
        }

        Box(modifier = Modifier.size(26.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onRefresh() }, contentAlignment = Alignment.Center) {
            RefreshIcon(IconDefault)
        }
    }
}

@Composable
private fun SearchBar(
    keyword: String,
    resultCount: Int,
    currentIndex: Int,
    onKeywordChanged: (String) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClear: () -> Unit
) {
    val hasResult = resultCount > 0
    val canNavigate = hasResult && keyword.isNotEmpty()

    Box(
        modifier = Modifier
            .height(28.dp)
            .background(BgSearchGroup, RoundedCornerShape(6.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            modifier = Modifier.fillMaxHeight().padding(start = 4.dp, end = 4.dp)
        ) {
            Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                SearchIcon(IconDefault)
            }

            BasicTextField(
                value = keyword,
                onValueChange = onKeywordChanged,
                modifier = Modifier.width(140.dp).fillMaxHeight(),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 12.sp,
                    color = TextPrimary
                ),
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (keyword.isEmpty()) {
                            Text("class/id", fontSize = 12.sp, color = TextSecondary)
                        }
                        inner()
                    }
                }
            )

            Text(
                text = if (hasResult) "${currentIndex + 1}/$resultCount" else "",
                color = Accent,
                fontSize = 10.sp,
                modifier = Modifier.width(28.dp)
            )

            Box(modifier = Modifier.size(20.dp).clickable(enabled = canNavigate, interactionSource = remember { MutableInteractionSource() }, indication = null) { if (canNavigate) onPrev() }, contentAlignment = Alignment.Center) {
                ChevronUp(if (canNavigate) IconDefault else IconDisabled)
            }

            Box(modifier = Modifier.size(20.dp).clickable(enabled = canNavigate, interactionSource = remember { MutableInteractionSource() }, indication = null) { if (canNavigate) onNext() }, contentAlignment = Alignment.Center) {
                ChevronDown(if (canNavigate) IconDefault else IconDisabled)
            }

            if (keyword.isNotEmpty()) {
                Box(modifier = Modifier.size(18.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onKeywordChanged(""); onClear() }, contentAlignment = Alignment.Center) {
                    CloseSmall(IconDefault)
                }
            }
        }
    }
}

// ====== Capture icon with center red dot / stop bars ======

@Composable
private fun CaptureCenterIcon(isAutoCapturing: Boolean, isAutoStopping: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "blink")
    val blinkAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blinkAlpha"
    )

    Canvas(modifier = Modifier.size(18.dp)) {
        val sw = 1.6f * density
        val pad = 2.5f * density
        val cx = size.width / 2f
        val cy = size.height / 2f
        val innerR = size.width * 0.18f

        drawRoundRect(IconDefault, Offset(pad, pad), Size(size.width - pad * 2, size.height - pad * 2), CornerRadius(3f * density), style = Stroke(sw))

        when {
            isAutoStopping -> {
                val barW = 2.2f * density
                val barH = 7.5f * density
                drawRoundRect(RecordRed, Offset(cx - barW - 0.5f * density, cy - barH / 2f), Size(barW, barH), CornerRadius(0.6f * density))
                drawRoundRect(RecordRed, Offset(cx + 0.5f * density, cy - barH / 2f), Size(barW, barH), CornerRadius(0.6f * density))
            }
            isAutoCapturing -> {
                drawCircle(RecordRed, innerR * 1.1f, Offset(cx, cy), alpha = blinkAlpha)
            }
            else -> {
                drawCircle(IconDefault, innerR * 0.75f, Offset(cx, cy))
            }
        }
    }
}

// ====== Canvas icon helpers ======

private val SR = androidx.compose.ui.graphics.StrokeCap.Round

@Composable
private fun ChevronUp(tint: Color) = Canvas(modifier = Modifier.size(10.dp)) {
    val sw = 1.7f * density
    drawLine(tint, Offset(1.5f * density, size.height * 0.6f), Offset(size.width / 2f, size.height * 0.32f), sw, SR)
    drawLine(tint, Offset(size.width / 2f, size.height * 0.32f), Offset(size.width - 1.5f * density, size.height * 0.6f), sw, SR)
}

@Composable
private fun ChevronDown(tint: Color) = Canvas(modifier = Modifier.size(10.dp)) {
    val sw = 1.7f * density
    drawLine(tint, Offset(1.5f * density, size.height * 0.4f), Offset(size.width / 2f, size.height * 0.68f), sw, SR)
    drawLine(tint, Offset(size.width / 2f, size.height * 0.68f), Offset(size.width - 1.5f * density, size.height * 0.4f), sw, SR)
}

@Composable
private fun ChevronLeft(tint: Color) = Canvas(modifier = Modifier.size(10.dp)) {
    val sw = 1.7f * density
    drawLine(tint, Offset(size.width * 0.6f, 1.5f * density), Offset(size.width * 0.32f, size.height / 2f), sw, SR)
    drawLine(tint, Offset(size.width * 0.32f, size.height / 2f), Offset(size.width * 0.6f, size.height - 1.5f * density), sw, SR)
}

@Composable
private fun ChevronRight(tint: Color) = Canvas(modifier = Modifier.size(10.dp)) {
    val sw = 1.7f * density
    drawLine(tint, Offset(size.width * 0.4f, 1.5f * density), Offset(size.width * 0.68f, size.height / 2f), sw, SR)
    drawLine(tint, Offset(size.width * 0.68f, size.height / 2f), Offset(size.width * 0.4f, size.height - 1.5f * density), sw, SR)
}

@Composable
private fun CloseSmall(tint: Color) = Canvas(modifier = Modifier.size(10.dp)) {
    val sw = 1.7f * density
    drawLine(tint, Offset(1.5f * density, 1.5f * density), Offset(size.width - 1.5f * density, size.height - 1.5f * density), sw, SR)
    drawLine(tint, Offset(size.width - 1.5f * density, 1.5f * density), Offset(1.5f * density, size.height - 1.5f * density), sw, SR)
}

@Composable
private fun SearchIcon(tint: Color) = Canvas(modifier = Modifier.size(12.dp)) {
    val sw = 1.6f * density
    val r = size.width * 0.32f
    val cx = size.width * 0.42f
    val cy = size.height * 0.42f
    drawCircle(tint, r, Offset(cx, cy), style = Stroke(sw))
    drawLine(tint, Offset(cx + r * 0.7f, cy + r * 0.7f), Offset(size.width - 1.5f * density, size.height - 1.5f * density), sw, SR)
}

@Composable
private fun RefreshIcon(tint: Color) = Canvas(modifier = Modifier.size(14.dp)) {
    val sw = 1.8f * density
    val cx = size.width / 2f
    val cy = size.height / 2f
    val len = size.width * 0.28f
    drawLine(tint, Offset(cx - len, cy), Offset(cx + len, cy), sw, SR)
    drawLine(tint, Offset(cx - len, cy), Offset(cx - len + 2.5f * density, cy - 2f * density), sw, SR)
    drawLine(tint, Offset(cx - len, cy), Offset(cx - len + 2.5f * density, cy + 2f * density), sw, SR)
    drawLine(tint, Offset(cx + len, cy), Offset(cx + len - 2.5f * density, cy - 2f * density), sw, SR)
    drawLine(tint, Offset(cx + len, cy), Offset(cx + len - 2.5f * density, cy + 2f * density), sw, SR)
}

@Composable
private fun dumpIcon() = Canvas(modifier = Modifier.size(15.dp)) {
    val sw = 1.7f * density
    val cx = size.width / 2f
    val cy = size.height / 2f
    val w = size.width * 0.6f
    drawLine(IconDefault, Offset(cx, cy - w * 0.35f), Offset(cx, cy + w * 0.25f), sw, SR)
    drawLine(IconDefault, Offset(cx - w * 0.25f, cy + w * 0.05f), Offset(cx, cy + w * 0.25f), sw, SR)
    drawLine(IconDefault, Offset(cx + w * 0.25f, cy + w * 0.05f), Offset(cx, cy + w * 0.25f), sw, SR)
    drawLine(IconDefault, Offset(cx - w / 2f, cy - w * 0.45f), Offset(cx + w / 2f, cy - w * 0.45f), sw, SR)
}

@Composable
private fun saveIcon() = Canvas(modifier = Modifier.size(15.dp)) {
    val sw = 1.7f * density
    val cx = size.width / 2f
    val cy = size.height / 2f
    val w = size.width * 0.6f
    drawLine(IconDefault, Offset(cx, cy + w * 0.3f), Offset(cx, cy - w * 0.2f), sw, SR)
    drawLine(IconDefault, Offset(cx - w * 0.25f, cy - w * 0.05f), Offset(cx, cy - w * 0.2f), sw, SR)
    drawLine(IconDefault, Offset(cx + w * 0.25f, cy - w * 0.05f), Offset(cx, cy - w * 0.2f), sw, SR)
    drawLine(IconDefault, Offset(cx - w / 2f, cy + w * 0.4f), Offset(cx + w / 2f, cy + w * 0.4f), sw, SR)
}

@Composable
private fun loadIcon() = Canvas(modifier = Modifier.size(15.dp)) {
    val sw = 1.7f * density
    val cx = size.width / 2f
    val cy = size.height / 2f
    val w = size.width * 0.6f
    drawLine(IconDefault, Offset(cx, cy - w * 0.25f), Offset(cx, cy + w * 0.3f), sw, SR)
    drawLine(IconDefault, Offset(cx - w * 0.25f, cy + w * 0.1f), Offset(cx, cy + w * 0.3f), sw, SR)
    drawLine(IconDefault, Offset(cx + w * 0.25f, cy + w * 0.1f), Offset(cx, cy + w * 0.3f), sw, SR)
    drawLine(IconDefault, Offset(cx - w / 2f, cy - w * 0.4f), Offset(cx + w / 2f, cy - w * 0.4f), sw, SR)
}

@Composable
private fun clearIcon() = Canvas(modifier = Modifier.size(14.dp)) {
    val sw = 1.8f * density
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.width * 0.28f
    drawLine(IconDefault, Offset(cx - r, cy - r), Offset(cx + r, cy + r), sw, SR)
    drawLine(IconDefault, Offset(cx + r, cy - r), Offset(cx - r, cy + r), sw, SR)
}