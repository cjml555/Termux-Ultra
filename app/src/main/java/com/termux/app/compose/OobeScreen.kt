package com.termux.app.compose

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.termux.R
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.ChevronBackward
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.window.WindowDialog

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon as MaterialIcon
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlinx.coroutines.delay

/** OOBE 权限项的稳定标识：Activity 按这些 key 上报真实状态，UI 按同样的 key 取值渲染。 */
object OobePermissionIds {
    const val NETWORK = "network"
    const val FILE_STORAGE = "file_storage"
    const val WAKE_LOCK = "wake_lock"
    const val VIBRATE = "vibrate"
}

/** 权限项的展示定义：文案属于 UI，granted 由 [permissionStates] 决定，不在此写死。 */
private data class PermissionEntry(val id: String, val title: String, val desc: String)

@Composable
private fun permissionEntries(): List<PermissionEntry> = listOf(
    PermissionEntry(
        OobePermissionIds.NETWORK,
        stringResource(R.string.oobe2_perm_network_title),
        stringResource(R.string.oobe2_perm_network_desc)
    ),
    PermissionEntry(
        OobePermissionIds.FILE_STORAGE,
        stringResource(R.string.oobe2_perm_storage_title),
        stringResource(R.string.oobe2_perm_storage_desc)
    ),
    PermissionEntry(
        OobePermissionIds.WAKE_LOCK,
        stringResource(R.string.oobe2_perm_wake_title),
        stringResource(R.string.oobe2_perm_wake_desc)
    ),
    PermissionEntry(
        OobePermissionIds.VIBRATE,
        stringResource(R.string.oobe2_perm_vibrate_title),
        stringResource(R.string.oobe2_perm_vibrate_desc)
    )
)

@Composable
fun OobeScreen(
    isUpgrade: Boolean,
    currentPage: Int,
    onPageChange: (Int) -> Unit,
    eulaAgreed: Boolean,
    onEulaAgreeChange: (Boolean) -> Unit,
    eulaLastModified: String,
    eulaLastStored: String,
    permissionStatus: String,
    isPermissionGranted: Boolean,
    permissionStates: Map<String, Boolean>,
    isPermissionLoading: Boolean,
    permissionLoadFailed: Boolean,
    isBootstrapping: Boolean,
    isDownloading: Boolean,
    isInstalling: Boolean,
    bootstrapComplete: Boolean,
    bootstrapError: String?,
    releaseNotes: String?,
    currentVersionName: String,
    installMode: String,
    localZipName: String?,
    localZipState: String?,
    downloadPageUrl: String,
    untrustedSourcePromptActive: Boolean,
    onInstallModeChange: (String) -> Unit,
    onPickLocalBootstrap: () -> Unit,
    onStartLocalBootstrap: () -> Unit,
    onConfirmUntrustedSource: () -> Unit,
    onDismissUntrustedSource: () -> Unit,
    onOpenBootstrapDownloadPage: () -> Unit,
    onGrantAllPermissions: () -> Unit,
    onStartBootstrap: () -> Unit,
    onRetryBootstrap: () -> Unit,
    onExitApp: () -> Unit,
    onCompleteStart: () -> Unit,   // 启动 MainActivity (动画开始前调用)
    onCompleteFinish: () -> Unit   // finish OOBE Activity (动画结束后调用)
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollBehavior = MiuixScrollBehavior()
    val density = LocalDensity.current
    val darkTheme = isSystemInDarkTheme()
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    // 跳过逻辑
    val shouldSkipEula = isUpgrade && eulaLastModified == eulaLastStored && eulaLastStored.isNotEmpty()
    val shouldSkipPermissionsAndInstall = isUpgrade

    // 计算实际页面索引（考虑跳过）
    val actualPage = remember(currentPage, isUpgrade, shouldSkipEula, shouldSkipPermissionsAndInstall) {
        currentPage
    }

    // Circular reveal state (Welcome -> EULA transition)
    var isCircularRevealing by remember { mutableStateOf(false) }
    var revealRadius by remember { mutableStateOf(0f) }
    var revealAlpha by remember { mutableStateOf(1f) }
    var revealCenter by remember { mutableStateOf(Offset.Zero) }
    var revealTargetPage by remember { mutableStateOf<Int?>(null) }

    // REAL button center captured via onGloballyPositioned (not hardcoded!)
    var welcomeBtnCenter by remember { mutableStateOf(Offset.Zero) }
    var completeBtnCenter by remember { mutableStateOf(Offset.Zero) }

    val coroutineScope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    // maxRevealRadius large enough so that scaleXY = r/maxHalf covers entire screen
    // Button center is near bottom; need radius >= center.y to cover top of screen
    val maxRevealRadius = with(density) {
        maxOf(
            configuration.screenWidthDp.dp.toPx(),
            configuration.screenHeightDp.dp.toPx()
        ) * 3.0f
    }

    // Trigger circular reveal transition from Welcome to next page
    fun triggerCircularReveal(btnCenter: Offset, targetPage: Int) {
        if (isCircularRevealing) return
        revealCenter = btnCenter
        revealRadius = 0f
        revealTargetPage = targetPage
        isCircularRevealing = true
        coroutineScope.launch {
            try {
                // 用 Animatable 而不是手写 for + delay：逐帧交给 compose 帧时钟，
                // 不受 delay 抖动影响，缓动曲线能精确走完（原来 60 次 delay 会顿）。
                Animatable(0f).animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 720, easing = AppMotion.Push),
                ) {
                    revealRadius = maxRevealRadius * value
                }
                revealRadius = maxRevealRadius
                // Animation complete — Layer 2 (clip circle at full size) covers entire screen.
                // Now switch Layer 1 to target, then cleanup Layer 2 (which is already invisible on target page)
                onPageChange(targetPage)
                delay(80)
            } finally {
                // 协程被取消（页面销毁 / 重复触发）时也要把揭示状态收干净，
                // 否则 isCircularRevealing 会卡在 true，按钮再也点不动
                isCircularRevealing = false
                revealTargetPage = null
                revealRadius = 0f
            }
        }
    }

    // Complete 按钮 → MainActivity：普通 Activity 切换（无动画）
    fun triggerCompleteReveal(btnCenter: Offset) {
        onCompleteStart()
        onCompleteFinish()
    }

    // 导航到下一页
    fun goNext() {
        val next: Int = if (!isUpgrade) {
            // 全新安装: 0→1→2→3→4→5
            (currentPage + 1).coerceAtMost(5)
        } else {
            // 升级用户:
            //   欢迎 → EULA(如需要) 或 版本日志
            //   EULA → 版本日志
            //   权限(跳过) / 安装(跳过) → 版本日志
            //   版本日志 → 完成
            when (currentPage) {
                0 -> if (shouldSkipEula) 4 else 1
                1 -> 4  // EULA 之后直接到版本日志
                2 -> 4  // 权限页(跳过) → 版本日志
                3 -> 4  // 安装页(跳过) → 版本日志
                4 -> 5  // 版本日志 → 完成
                else -> 5
            }
        }
        onPageChange(next)
    }

    fun goBack() {
        val prev: Int = if (!isUpgrade) {
            (currentPage - 1).coerceAtLeast(0)
        } else {
            when (currentPage) {
                1 -> 0            // EULA → 欢迎
                2 -> if (shouldSkipEula) 0 else 1
                3 -> if (shouldSkipEula) 0 else 1
                4 -> if (shouldSkipEula) 0 else 1  // 版本日志 → EULA 或欢迎
                5 -> 4            // 完成 → 版本日志
                else -> 0
            }
        }
        onPageChange(prev)
    }

    BackHandler {
        if (currentPage > 0) {
            goBack()
        }
    }

    // 第一页和最后一页使用渐变背景
    val useGradient = currentPage == 0 || currentPage == 5

    // 首尾两页用动态变色背景（与关于页同一套渐变场），中间页保持素底
    val oobeTime = rememberAboutAnimationTime(running = useGradient)

    Box(
        modifier = Modifier.fillMaxSize().background(MiuixTheme.colorScheme.surface)
    ) {
        if (useGradient) {
            AboutGradientBackground(
                animationTime = oobeTime,
                dark = darkTheme,
                modifier = Modifier.fillMaxSize(),
            )
        }
        // Circular Reveal Transition Box
        Box(modifier = Modifier.fillMaxSize()) {
            // Layer 1: Current page — Welcome 独立，中间页(1-5)用 AnimatedContent 做 slide+fade
            Box(modifier = Modifier.fillMaxSize()) {
                if (currentPage == 0) {
                    // Welcome 页：独立显示，Circular Reveal 接管切出动画
                    OobeWelcomePage(
                        isUpgrade = isUpgrade,
                        animationTime = oobeTime,
                        onNext = { _ ->
                            val nextP = if (!isUpgrade) 1 else if (shouldSkipEula) 4 else 1
                            if (currentPage == 0 && !isCircularRevealing) {
                                if (welcomeBtnCenter != Offset.Zero) {
                                    triggerCircularReveal(welcomeBtnCenter, nextP)
                                } else {
                                    goNext()
                                }
                            } else {
                                goNext()
                            }
                        },
                        darkTheme = darkTheme,
                        onButtonPositioned = { centerPx ->
                            welcomeBtnCenter = centerPx
                        }
                    )
                } else {
                    // 中间页 + Complete 页：HyperCeiler 风格 slide+fade 切换
                    androidx.compose.animation.AnimatedContent(
                        targetState = currentPage,
                        label = "oobeMiddlePages",
                        transitionSpec = {
                            if (targetState == 5 || initialState == 5) {
                                // 完成页不参与横向序列：它是终点、没有"下一屏"，推屏只剩旧页滑走，
                                // 方向感断裂；这里退回淡入淡出，让完成页自己的错峰入场当主角。
                                fadeIn(
                                    animationSpec = tween(durationMillis = 320, easing = AppMotion.SoftOut)
                                ) togetherWith fadeOut(
                                    animationSpec = tween(durationMillis = 220)
                                )
                            } else {
                                // 方向：前进 = 新页从右推入、旧页往左让；后退反之。
                                // 时长比主页切页略长（360ms），一页一页读，别抢节奏。
                                val direction = if (targetState > initialState) 1 else -1
                                (
                                    slideInHorizontally(
                                        animationSpec = tween(durationMillis = 360, easing = AppMotion.Push)
                                    ) { fullWidth -> fullWidth * direction } +
                                    fadeIn(
                                        animationSpec = tween(durationMillis = 260, delayMillis = 80, easing = AppMotion.SoftOut)
                                    )
                                ) togetherWith (
                                    slideOutHorizontally(
                                        animationSpec = tween(durationMillis = 320, easing = AppMotion.Push)
                                    ) { fullWidth -> -fullWidth * direction / 5 } +
                                    fadeOut(
                                        animationSpec = tween(durationMillis = 200, easing = FastOutLinearInEasing)
                                    )
                                )
                            }
                        }
                    ) { page ->
                        when (page) {
                            1 -> OobeEulaPage(
                                eulaAgreed = eulaAgreed,
                                onEulaAgreeChange = onEulaAgreeChange,
                                onBack = { goBack() },
                                onNext = { goNext() },
                                eulaLastModified = eulaLastModified,
                                darkTheme = darkTheme
                            )
                            2 -> OobePermissionPage(
                                permissionStatus = permissionStatus,
                                isPermissionGranted = isPermissionGranted,
                                permissionStates = permissionStates,
                                isPermissionLoading = isPermissionLoading,
                                permissionLoadFailed = permissionLoadFailed,
                                onGrantAllPermissions = onGrantAllPermissions,
                                onBack = { goBack() },
                                onNext = { goNext() }
                            )
                            3 -> OobeInstallPage(
                                isBootstrapping = isBootstrapping,
                                isDownloading = isDownloading,
                                isInstalling = isInstalling,
                                bootstrapComplete = bootstrapComplete,
                                bootstrapError = bootstrapError,
                                installMode = installMode,
                                localZipName = localZipName,
                                localZipState = localZipState,
                                downloadPageUrl = downloadPageUrl,
                                untrustedSourcePromptActive = untrustedSourcePromptActive,
                                onInstallModeChange = onInstallModeChange,
                                onPickLocalBootstrap = onPickLocalBootstrap,
                                onStartLocalBootstrap = onStartLocalBootstrap,
                                onConfirmUntrustedSource = onConfirmUntrustedSource,
                                onDismissUntrustedSource = onDismissUntrustedSource,
                                onOpenBootstrapDownloadPage = onOpenBootstrapDownloadPage,
                                onStartBootstrap = onStartBootstrap,
                                onRetryBootstrap = onRetryBootstrap,
                                onExitApp = onExitApp,
                                onNext = { goNext() },
                                onBack = { goBack() }
                            )
                            4 -> OobeReleaseNotesPage(
                                releaseNotes = releaseNotes,
                                currentVersionName = currentVersionName,
                                onNext = { goNext() },
                                onBack = { goBack() }
                            )
                            5 -> OobeCompletePage(
                                animationTime = oobeTime,
                                onComplete = {
                                    onCompleteStart()
                                    onCompleteFinish()
                                },
                                darkTheme = darkTheme,
                                onButtonPositioned = { centerPx ->
                                    completeBtnCenter = centerPx
                                }
                            )
                        }
                    }
                }
            }

            // Layer 2: Circular Reveal — fillMaxSize + 动态 DynamicCircleShape clip
            // 目标页保持正常屏幕尺寸，只在圆形区域内可见
            if (isCircularRevealing && revealTargetPage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(DynamicCircleShape(revealCenter, revealRadius.coerceAtLeast(0f)))
                ) {
                    // Target page fills the clipped box — 正常屏幕尺寸！
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (revealTargetPage) {
                            1 -> OobeEulaPage(
                                eulaAgreed = eulaAgreed,
                                onEulaAgreeChange = onEulaAgreeChange,
                                onBack = { goBack() },
                                onNext = { goNext() },
                                eulaLastModified = eulaLastModified,
                                darkTheme = darkTheme
                            )
                            4 -> OobeReleaseNotesPage(
                                releaseNotes = releaseNotes,
                                currentVersionName = currentVersionName,
                                onNext = { goNext() },
                                onBack = { goBack() }
                            )
                        }
                    }
                }
            }
        }
    }
}


// ==================== 第一页: 欢迎 ====================

@Composable
private fun OobeWelcomePage(
    isUpgrade: Boolean,
    onNext: (Offset) -> Unit,
    darkTheme: Boolean,
    animationTime: State<Float>,
    onButtonPositioned: (Offset) -> Unit = {}
) {
    val headerFg = if (darkTheme) Color.White else MiuixTheme.colorScheme.onSurfaceVariantSummary
    // Logo 蒙版：单色 `>_` 图形（透明底、只有描线），渐变灌进形状
    val logoMask = rememberGradientLogoMask(R.drawable.ic_foreground_mono)


    // ========== 入场编排 ==========
    // 原编排是 HyperCeiler 的 Folme 三段 tween：440ms 冲到 0.95、再 700ms 补到位，
    // 文字 100dp/1700ms 一路往上怼 —— 起步太急、收尾又拖，观感"傻快"。改成：
    // Logo 一段 spring（轻微过冲后咬合）、文字只走 28dp 并错峰、按钮最后浮起。
    var animStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animStarted = true }

    // LOGO：从略小处弹性浮到原位。spring 的回弹比两段 tween 连贯，不用手写状态机
    val logoScale by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0.78f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 170f),
        label = "logoScale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 520, delayMillis = 80, easing = AppMotion.SoftOut),
        label = "logoAlpha"
    )

    // TEXT：位移从 100dp 收到 28dp，时长从 1700ms 收到 900ms
    val textOffsetY by animateFloatAsState(
        targetValue = if (animStarted) 0f else 28f,
        animationSpec = tween(durationMillis = 900, delayMillis = 220, easing = AppMotion.SoftOut),
        label = "textOffset"
    )
    val textAlpha by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 780, delayMillis = 220, easing = LinearOutSlowInEasing),
        label = "textAlpha"
    )

    // BUTTON：等 Logo 那口气沉下来再浮起，不再和文字抢同一段时间
    val btnScale by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0.92f,
        animationSpec = tween(durationMillis = 520, delayMillis = 980, easing = AppMotion.Push),
        label = "btnScale"
    )
    val btnAlpha by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 520, delayMillis = 980, easing = LinearOutSlowInEasing),
        label = "btnAlpha"
    )
    val upgradeAlpha by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 560, delayMillis = 900),
        label = "upgradeAlpha"
    )

    // Real button center captured via onGloballyPositioned (for circular reveal transition)
    

    Box(modifier = Modifier.fillMaxSize()) {
        // Header - vertically centered
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().align(Alignment.Center)
        ) {
            // Logo 特效：渐变灌进图形 + 呼吸辉光（与关于页同一套）；
            // 缩放 / 淡入仍由上面那套 HyperCeiler 编排驱动
            Box(
                modifier = Modifier.size(170.dp).graphicsLayer {
                    scaleX = logoScale; scaleY = logoScale; alpha = logoAlpha
                },
                contentAlignment = Alignment.Center
            ) {
                if (logoMask != null) {
                    AboutGradientLogo(
                        logo = logoMask,
                        animationTime = animationTime,
                        dark = darkTheme,
                        logoSize = 132.dp
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_terminal),
                        contentDescription = "Logo",
                        modifier = Modifier.size(60.dp),
                        tint = headerFg
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 文字特效：文字当蒙版灌渐变 + 扫光；入场位移/淡入沿用 HyperCeiler 参数
            GradientWordmark(
                text = "Termux Ultra",
                animationTime = animationTime,
                dark = darkTheme,
                fontSize = 36,
                modifier = Modifier.graphicsLayer {
                    translationY = textOffsetY
                    alpha = textAlpha
                }
            )

            if (isUpgrade) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.upgrade_complete),
                    style = TextStyle(fontSize = KiType.title, color = headerFg.copy(alpha = 0.7f)),
                    modifier = Modifier.graphicsLayer {
                        alpha = upgradeAlpha
                    }
                )
            }
        }

        // Bottom button - triggers circular reveal transition
        Box(
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(bottom = 120.dp)
                .size(64.dp)
                .onGloballyPositioned { coords ->
                    val topLeft = coords.positionInRoot()
                    val size = coords.size
                    val center = Offset(
                        x = topLeft.x + size.width / 2f,
                        y = topLeft.y + size.height / 2f
                    )
                    onButtonPositioned(center)
                }
                .graphicsLayer { scaleX = btnScale; scaleY = btnScale; alpha = btnAlpha }
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(Color.White.copy(alpha = if (darkTheme) 0.2f else 0.9f))
                .clickable { onNext(Offset.Zero) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_right),
                contentDescription = "Next",
                tint = if (darkTheme) Color.White else Color.Black,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

// ==================== 第二页: 许可条款 ====================

@Composable
private fun OobeEulaPage(
    eulaAgreed: Boolean,
    onEulaAgreeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    eulaLastModified: String,
    darkTheme: Boolean,
    transparentBackground: Boolean = false
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (transparentBackground) Color.Transparent else MiuixTheme.colorScheme.surface)
            .padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 16.dp,
                start = 24.dp,
                end = 24.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp
            )
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = MiuixIcons.Glass.ChevronBackward,
                    contentDescription = stringResource(R.string.provision_back),
                    tint = MiuixTheme.colorScheme.onSurface
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 0.dp, bottom = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.oobe_terms),
                contentDescription = null,
                modifier = Modifier.size(70.dp)
            )
        }

        Text(
            text = stringResource(R.string.license_agreement),
            style = TextStyle(
                fontSize = KiType.metric,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface
            ),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.oobe2_license_intro),
            style = TextStyle(
                fontSize = KiType.body,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            ),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        MaterialIcon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.oobe2_license_notice),
                            style = TextStyle(
                                fontSize = KiType.body,
                                color = MiuixTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.oobe2_license_title),
                style = TextStyle(
                    fontSize = KiType.heading,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onSurface
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.oobe2_license_last_modified, eulaLastModified),
                style = TextStyle(
                    fontSize = KiType.label,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            EulaContent()

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "GNU General Public License v3.0",
                style = TextStyle(
                    fontSize = KiType.heading,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onSurface
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            Gpl3Summary()
        }

        Column {
            CheckboxPreference(
                title = stringResource(R.string.i_agree_license),
                checked = eulaAgreed,
                onCheckedChange = { onEulaAgreeChange(it) }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onNext() },
                    enabled = eulaAgreed,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(color = MiuixTheme.colorScheme.primary)
                ) {
                    Text(
                        text = stringResource(R.string.critical_force_enable_action_continue),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}



@Composable
private fun EulaContent() {
    val lines = listOf(
        false to stringResource(R.string.oobe2_eula_preamble),
        false to "",
        true to stringResource(R.string.oobe2_eula_sec1),
        false to stringResource(R.string.oobe2_eula_s1_body),
        false to "",
        true to stringResource(R.string.oobe2_eula_sec2),
        false to "",
        false to stringResource(R.string.oobe2_eula_c1),
        false to "",
        false to stringResource(R.string.oobe2_eula_c2),
        false to "",
        false to stringResource(R.string.oobe2_eula_c3),
        false to "",
        false to stringResource(R.string.oobe2_eula_c4),
        false to "",
        false to stringResource(R.string.oobe2_eula_c5),
        false to "",
        false to stringResource(R.string.oobe2_eula_c6),
        false to "",
        false to stringResource(R.string.oobe2_eula_c7),
        false to "",
        false to stringResource(R.string.oobe2_eula_c8),
        false to "",
        false to stringResource(R.string.oobe2_eula_c9),
        false to "",
        false to stringResource(R.string.oobe2_eula_c10),
        false to "",
        false to stringResource(R.string.oobe2_eula_c11),
        false to "",
        false to stringResource(R.string.oobe2_eula_c12),
        false to "",
        false to stringResource(R.string.oobe2_eula_c13),
        false to "",
        false to stringResource(R.string.oobe2_eula_c14),
        false to "",
        false to stringResource(R.string.oobe2_eula_c15),
        false to "",
        false to stringResource(R.string.oobe2_eula_c16),
        false to "",
        true to stringResource(R.string.oobe2_eula_sec3),
        false to stringResource(R.string.oobe2_eula_lic1),
        false to stringResource(R.string.oobe2_eula_lic2),
        false to stringResource(R.string.oobe2_eula_lic3),
        false to "",
        true to stringResource(R.string.oobe2_eula_sec4),
        false to stringResource(R.string.oobe2_eula_s4_body),
        false to "",
        true to stringResource(R.string.oobe2_eula_sec5),
        false to stringResource(R.string.oobe2_eula_s5_body)
    )
    
    Column {
        for ((isHeading, line) in lines) {
            if (line.isEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
            } else if (isHeading) {
                Text(
                    text = line,
                    style = TextStyle(
                        fontSize = KiType.body,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            } else {
                Text(
                    text = line,
                    style = TextStyle(
                        fontSize = KiType.label,
                        color = MiuixTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun Gpl3Summary() {
    val lines = listOf(
        stringResource(R.string.oobe2_gpl_heading),
        "",
        stringResource(R.string.oobe2_gpl_b1),
        stringResource(R.string.oobe2_gpl_b2),
        stringResource(R.string.oobe2_gpl_b3),
        stringResource(R.string.oobe2_gpl_b4),
        stringResource(R.string.oobe2_gpl_b5),
        stringResource(R.string.oobe2_gpl_b6),
        "",
        stringResource(R.string.oobe2_gpl_full_text)
    )
    
    Column {
        for (line in lines) {
            if (line.isEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
            } else if (line.startsWith("•")) {
                Row(
                    modifier = Modifier.padding(bottom = 2.dp)
                ) {
                    Text(
                        text = line.take(2),
                        style = TextStyle(
                            fontSize = KiType.label,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    )
                    Text(
                        text = line.drop(2),
                        style = TextStyle(
                            fontSize = KiType.label,
                            color = MiuixTheme.colorScheme.onSurface
                        )
                    )
                }
            } else {
                Text(
                    text = line,
                    style = TextStyle(
                        fontSize = KiType.label,
                        color = MiuixTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

// ==================== 第三页: 权限 ====================

@Composable
private fun OobePermissionPage(
    permissionStatus: String,
    isPermissionGranted: Boolean,
    permissionStates: Map<String, Boolean>,
    isPermissionLoading: Boolean,
    permissionLoadFailed: Boolean,
    onGrantAllPermissions: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    transparentBackground: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (transparentBackground) Color.Transparent else MiuixTheme.colorScheme.surface)
            .padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 16.dp,
                start = 24.dp,
                end = 24.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp
            )
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = MiuixIcons.Glass.ChevronBackward,
                    contentDescription = stringResource(R.string.provision_back),
                    tint = MiuixTheme.colorScheme.onSurface
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 0.dp, bottom = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.oobe_service_state),
                contentDescription = null,
                modifier = Modifier.size(70.dp)
            )
        }

        Text(
            text = stringResource(R.string.file_info_permissions),
            style = TextStyle(
                fontSize = KiType.metric,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface
            ),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.oobe2_perm_page_desc),
            style = TextStyle(
                fontSize = KiType.body,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            ),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))

        // 权限项列表只在状态加载成功后渲染；加载中/失败/空结果都不显示任何勾选，
        // 避免把「还没查到」画成「已授权」。
        val items: List<PermissionEntry> =
            if (!isPermissionLoading && !permissionLoadFailed && permissionStates.isNotEmpty()) permissionEntries()
            else emptyList()

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            when {
                isPermissionLoading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(size = 40.dp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.oobe2_perm_reading),
                            style = TextStyle(fontSize = KiType.body, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        )
                    }
                }
                permissionLoadFailed -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        MaterialIcon(
                            imageVector = Icons.Default.Error,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.error,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.oobe2_perm_read_failed),
                            style = TextStyle(fontSize = KiType.body, fontWeight = FontWeight.Medium, color = MiuixTheme.colorScheme.error)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.oobe2_perm_regrant),
                            style = TextStyle(fontSize = KiType.label, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        )
                    }
                }
                items.isEmpty() -> {
                    Text(
                        text = stringResource(R.string.oobe2_perm_none),
                        style = TextStyle(fontSize = KiType.body, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        items.forEachIndexed { index, entry ->
                            if (index > 0) Spacer(modifier = Modifier.height(12.dp))
                            PermissionItemCard(
                                title = entry.title,
                                desc = entry.desc,
                                // 缺失 key 一律按未授权渲染，不默认打勾。
                                granted = permissionStates[entry.id] == true,
                                icon = {
                                    MaterialIcon(
                                        imageVector = if (entry.id == OobePermissionIds.NETWORK) Icons.Default.Wifi
                                        else Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MiuixTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // 加载中/失败时不展示「x/y」进度，避免与「暂无勾选」的卡片区自相矛盾。
        if (!isPermissionLoading && !permissionLoadFailed) {
            Text(
                text = permissionStatus,
                style = TextStyle(
                    fontSize = KiType.label,
                    color = if (isPermissionGranted) MiuixTheme.colorScheme.primary
                    else MiuixTheme.colorScheme.onSurfaceVariantSummary
                ),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { onGrantAllPermissions() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    color = MiuixTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = stringResource(R.string.oobe2_perm_grant_all),
                    color = MiuixTheme.colorScheme.onSurface
                )
            }
            Button(
                onClick = { onNext() },
                enabled = isPermissionGranted && !isPermissionLoading && !permissionLoadFailed,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(color = MiuixTheme.colorScheme.primary)
            ) {
                Text(
                    text = stringResource(R.string.critical_force_enable_action_continue),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun PermissionItemCard(
    title: String,
    desc: String,
    granted: Boolean,
    icon: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontSize = KiType.body,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = desc,
                    style = TextStyle(
                        fontSize = KiType.label,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            MaterialIcon(
                imageVector = if (granted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (granted) MiuixTheme.colorScheme.primary 
                       else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}



@Composable
private fun PermissionItem(name: String, desc: String) {
    Column(
        modifier = Modifier.padding(vertical = 6.dp)
    ) {
        Text(
            text = name,
            style = TextStyle(
                fontSize = KiType.body,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface
            )
        )
        Text(
            text = desc,
            style = TextStyle(
                fontSize = KiType.label,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        )
    }
}

// ==================== 第四页: 安装 ====================

@Composable
private fun OobeInstallPage(
    isBootstrapping: Boolean,
    isDownloading: Boolean,
    isInstalling: Boolean,
    bootstrapComplete: Boolean,
    bootstrapError: String?,
    installMode: String,
    localZipName: String?,
    localZipState: String?,
    downloadPageUrl: String,
    untrustedSourcePromptActive: Boolean,
    onInstallModeChange: (String) -> Unit,
    onPickLocalBootstrap: () -> Unit,
    onStartLocalBootstrap: () -> Unit,
    onConfirmUntrustedSource: () -> Unit,
    onDismissUntrustedSource: () -> Unit,
    onOpenBootstrapDownloadPage: () -> Unit,
    onStartBootstrap: () -> Unit,
    onRetryBootstrap: () -> Unit,
    onExitApp: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    transparentBackground: Boolean = false
) {
    val context = LocalContext.current
    val isOnline = installMode != "local"
    // 安装进行中禁止切换方式/重新选包，避免两套状态互相污染。
    val installRunning = isBootstrapping || isDownloading || isInstalling
    // 非官方来源包的二次确认弹窗（由 Activity 的 untrustedSourcePrompt 状态驱动）。
    var showUntrustedDialog by remember { mutableStateOf(false) }
    LaunchedEffect(untrustedSourcePromptActive) {
        if (untrustedSourcePromptActive) showUntrustedDialog = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (transparentBackground) Color.Transparent else MiuixTheme.colorScheme.surface)
            .padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 16.dp,
                start = 24.dp,
                end = 24.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp
            )
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = MiuixIcons.Glass.ChevronBackward,
                    contentDescription = stringResource(R.string.provision_back),
                    tint = MiuixTheme.colorScheme.onSurface
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 0.dp, bottom = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.oobe_basic_settings),
                contentDescription = null,
                modifier = Modifier.size(70.dp)
            )
        }

        Text(
            text = stringResource(R.string.action_styling_install),
            style = TextStyle(
                fontSize = KiType.metric,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface
            ),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.oobe2_install_desc),
            style = TextStyle(
                fontSize = KiType.body,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            ),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        // 方式选择器：运行中锁定，避免安装中途切换导致状态错乱。
        InstallModeSelector(
            isOnline = isOnline,
            enabled = !installRunning,
            onSelectOnline = { onInstallModeChange("online") },
            onSelectLocal = { onInstallModeChange("local") }
        )

        // 下载页链接常驻可见：在线安装超时的用户可据此手动取包，再走「从本地安装」。
        Spacer(modifier = Modifier.height(12.dp))
        DownloadPageHint(
            url = downloadPageUrl,
            onOpen = onOpenBootstrapDownloadPage
        )

        // 主体可滚动：方式选择器、下载页提示、本地包选择器在小屏或大字体下会超出
        // 剩余高度，此前这里没有任何滚动能力，「从本地安装」的入口会被裁掉且无从访问。
        // 滚动挂在 Box 上而非内层：Box 会以无限高度约束测量，contentAlignment 的居中
        // 因此不会产生偏移，短内容观感与原先完全一致，超长时本容器接管滚动。
        // 底部主按钮留在滚动区外，始终常驻可见。
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            when {
                // 失败态排在最前：bootstrapError 是唯一可信的终态信号，
                // 任何残留的进行中/完成标记都不该盖掉失败原因与重试入口。
                bootstrapError != null -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier.size(72.dp).clip(androidx.compose.foundation.shape.CircleShape).background(MiuixTheme.colorScheme.error),
                            contentAlignment = Alignment.Center
                        ) {
                            MaterialIcon(imageVector = Icons.Default.Error, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(text = stringResource(R.string.install_failed), style = TextStyle(fontSize = KiType.readout, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.error))
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // bootstrapError 是完整堆栈 markdown，截断以免撑爆页面；关键信息在前几行。
                                Text(text = bootstrapError, style = TextStyle(fontSize = KiType.label, color = MiuixTheme.colorScheme.onSurface),
                                    maxLines = 6, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = stringResource(R.string.oobe2_install_reasons), style = TextStyle(fontSize = KiType.label, color = MiuixTheme.colorScheme.onSurfaceVariantSummary))
                                // 在线安装失败（尤其超时）的引导：给出下载页，改用本地安装绕过网络。
                                if (isOnline) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(verticalAlignment = Alignment.Top) {
                                        MaterialIcon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = MiuixTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.oobe2_install_timeout_hint),
                                            style = TextStyle(fontSize = KiType.label, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                isDownloading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator(size = 56.dp)
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = stringResource(R.string.oobe2_install_downloading),
                            style = TextStyle(fontSize = KiType.heading, fontWeight = FontWeight.Medium, color = MiuixTheme.colorScheme.onSurface)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.oobe2_install_downloading_hint),
                            style = TextStyle(fontSize = KiType.label, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        )
                    }
                }
                isInstalling -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator(size = 56.dp)
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = stringResource(R.string.oobe2_install_installing),
                            style = TextStyle(fontSize = KiType.heading, fontWeight = FontWeight.Medium, color = MiuixTheme.colorScheme.onSurface)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.oobe2_install_unzipping),
                            style = TextStyle(fontSize = KiType.label, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        )
                    }
                }
                isBootstrapping -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator(size = 56.dp)
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = stringResource(R.string.oobe2_install_configuring),
                            style = TextStyle(fontSize = KiType.heading, fontWeight = FontWeight.Medium, color = MiuixTheme.colorScheme.onSurface)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.oobe2_install_configuring_hint),
                            style = TextStyle(fontSize = KiType.label, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        )
                    }
                }
                bootstrapComplete -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier.size(72.dp).clip(androidx.compose.foundation.shape.CircleShape).background(MiuixTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            MaterialIcon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(text = stringResource(R.string.oobe2_install_done_title), style = TextStyle(fontSize = KiType.readout, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = stringResource(R.string.oobe2_install_done_desc), style = TextStyle(fontSize = KiType.body, color = MiuixTheme.colorScheme.onSurfaceVariantSummary))
                    }
                }
                else -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.size(72.dp).clip(androidx.compose.foundation.shape.CircleShape).background(MiuixTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(size = 36.dp)
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = if (isOnline) stringResource(R.string.oobe2_install_prepare_title) else stringResource(R.string.oobe2_install_prepare_local_title),
                            style = TextStyle(fontSize = KiType.readout, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isOnline) stringResource(R.string.oobe2_install_prepare_desc)
                                   else stringResource(R.string.oobe2_install_prepare_local_desc),
                            style = TextStyle(fontSize = KiType.body, color = MiuixTheme.colorScheme.onSurfaceVariantSummary),
                            textAlign = TextAlign.Center
                        )
                        if (!isOnline) {
                            Spacer(modifier = Modifier.height(20.dp))
                            LocalBootstrapPicker(
                                fileName = localZipName,
                                stateText = localZipState,
                                enabled = !installRunning,
                                onPick = onPickLocalBootstrap
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        when {
            // 失败态优先，保证任何情况下都提供「重试 / 退出」出口。
            bootstrapError != null -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { onExitApp() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(color = MiuixTheme.colorScheme.error)) {
                        Text(text = stringResource(R.string.oobe2_install_exit), fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Button(onClick = { onRetryBootstrap() }, modifier = Modifier.weight(1f)) {
                        Text(text = stringResource(R.string.bootstrap_error_try_again), fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
            bootstrapComplete -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { onNext() }, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(color = MiuixTheme.colorScheme.primary)) {
                        Text(text = stringResource(R.string.critical_force_enable_action_continue), fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
            isBootstrapping -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(color = MiuixTheme.colorScheme.primary)) {
                        Text(text = stringResource(R.string.oobe2_install_configuring_short), fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.6f))
                    }
                }
            }
            else -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // 本地方式：文件未就绪时禁用，避免用户点了没有字节可装的空路径。
                    val canStart = if (isOnline) true else (localZipName != null && localZipState?.startsWith(stringResource(R.string.oobe2_install_read_failed)) != true)
                    Button(
                        onClick = { if (isOnline) onStartBootstrap() else onStartLocalBootstrap() },
                        enabled = canStart,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(color = MiuixTheme.colorScheme.primary)
                    ) {
                        Text(
                            text = if (isOnline) stringResource(R.string.oobe2_install_start_online) else stringResource(R.string.oobe2_install_start_local),
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    // 非官方来源 bootstrap 的二次确认：只有用户明确认可来源可信，才继续安装。
    WindowDialog(
        show = showUntrustedDialog,
        onDismissRequest = {
            showUntrustedDialog = false
            onDismissUntrustedSource()
        },
        title = stringResource(R.string.oobe2_install_confirm_title),
        summary = stringResource(R.string.oobe2_install_confirm_body),
        content = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                TextButton(
                    text = stringResource(R.string.oobe2_install_cancel),
                    onClick = {
                        showUntrustedDialog = false
                        onDismissUntrustedSource()
                    },
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    text = stringResource(R.string.oobe2_install_continue),
                    onClick = {
                        showUntrustedDialog = false
                        onConfirmUntrustedSource()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColorsPrimary()
                )
            }
        }
    )
}

/** 安装方式选择器：在线安装 / 从本地安装。 */
@Composable
private fun InstallModeSelector(
    isOnline: Boolean,
    enabled: Boolean,
    onSelectOnline: () -> Unit,
    onSelectLocal: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InstallModeOption(
            title = stringResource(R.string.oobe2_install_online),
            desc = stringResource(R.string.oobe2_install_online_desc),
            selected = isOnline,
            enabled = enabled,
            onClick = onSelectOnline,
            modifier = Modifier.weight(1f)
        )
        InstallModeOption(
            title = stringResource(R.string.oobe2_install_local),
            desc = stringResource(R.string.oobe2_install_local_desc),
            selected = !isOnline,
            enabled = enabled,
            onClick = onSelectLocal,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * 单个方式卡片。Miuix 的 Card 不支持描边参数，选中态改用「左侧图标 + 主色文字 +
 * 底部状态点」三重标记，配合浅色底强调，保证浅色主题下仍可清晰区分。
 */
@Composable
private fun InstallModeOption(
    title: String,
    desc: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MiuixTheme.colorScheme.primary
    Card(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(enabled = enabled) { onClick() },
        colors = CardDefaults.defaultColors(
            color = if (selected) accent.copy(alpha = 0.10f)
                    else MiuixTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MaterialIcon(
                imageVector = if (selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) accent else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = TextStyle(
                    fontSize = KiType.body,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) accent else MiuixTheme.colorScheme.onSurface
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = desc,
                style = TextStyle(fontSize = KiType.label, color = MiuixTheme.colorScheme.onSurfaceVariantSummary),
                textAlign = TextAlign.Center
            )
        }
    }
}

/** bootstrap 下载页常驻提示：展示完整 URL 并提供「打开下载页」按钮。 */
@Composable
private fun DownloadPageHint(url: String, onOpen: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MaterialIcon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.oobe2_bootstrap_page_title),
                    style = TextStyle(fontSize = KiType.label, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.oobe2_bootstrap_page_desc),
                style = TextStyle(fontSize = KiType.label, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = url,
                style = TextStyle(fontSize = KiType.eyebrow, color = MiuixTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { onOpen() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(color = MiuixTheme.colorScheme.surfaceVariant)
            ) {
                Text(text = stringResource(R.string.oobe2_bootstrap_open_page), color = MiuixTheme.colorScheme.onSurface)
            }
        }
    }
}

/** 本地 bootstrap 选择器：展示已选文件名与校验/读取状态，并提供选择按钮。 */
@Composable
private fun LocalBootstrapPicker(
    fileName: String?,
    stateText: String?,
    enabled: Boolean,
    onPick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MaterialIcon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fileName ?: stringResource(R.string.oobe2_no_file_selected),
                        style = TextStyle(
                            fontSize = KiType.body,
                            fontWeight = FontWeight.Medium,
                            color = if (fileName != null) MiuixTheme.colorScheme.onSurface
                                    else MiuixTheme.colorScheme.onSurfaceVariantSummary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!stateText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stateText,
                            style = TextStyle(fontSize = KiType.label, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = { onPick() },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(color = MiuixTheme.colorScheme.surfaceVariant)
        ) {
            Text(text = if (fileName == null) stringResource(R.string.oobe2_select_local_file) else stringResource(R.string.oobe2_reselect), color = MiuixTheme.colorScheme.onSurface)
        }
    }
}



// ==================== 第五页: 版本更新日志 ====================

@Composable
private fun OobeReleaseNotesPage(
    releaseNotes: String?,
    currentVersionName: String,
    onNext: () -> Unit,
    onBack: () -> Unit,
    transparentBackground: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (transparentBackground) Color.Transparent else MiuixTheme.colorScheme.surface)
            .padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 16.dp,
                start = 24.dp,
                end = 24.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp
            )
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = MiuixIcons.Glass.ChevronBackward,
                    contentDescription = stringResource(R.string.provision_back),
                    tint = MiuixTheme.colorScheme.onSurface
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 0.dp, bottom = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.oobe_terms),
                contentDescription = null,
                modifier = Modifier.size(70.dp)
            )
        }

        Text(
            text = stringResource(R.string.oobe2_changelog_title),
            style = TextStyle(
                fontSize = KiType.metric,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface
            ),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Termux Ultra $currentVersionName",
            style = TextStyle(
                fontSize = KiType.body,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            ),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            if (releaseNotes != null && releaseNotes.isNotBlank()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        MarkdownContent(text = releaseNotes)
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        MaterialIcon(imageVector = Icons.Default.Info, contentDescription = null, tint = MiuixTheme.colorScheme.onSurfaceVariantSummary, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = stringResource(R.string.oobe2_changelog_empty), style = TextStyle(fontSize = KiType.body, color = MiuixTheme.colorScheme.onSurfaceVariantSummary))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = { onNext() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(color = MiuixTheme.colorScheme.primary)) {
                Text(text = stringResource(R.string.critical_force_enable_action_continue), fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}




// ==================== 第六页: 完成 ====================

@Composable
private fun OobeCompletePage(
    onComplete: () -> Unit,
    darkTheme: Boolean,
    animationTime: State<Float>,
    onButtonPositioned: (Offset) -> Unit = {}
) {
    val headerFg = if (darkTheme) Color.White else MiuixTheme.colorScheme.onSurfaceVariantSummary
    // 与欢迎页同一套 Logo 蒙版（渐变灌进 `>_` 图形）
    val logoMask = rememberGradientLogoMask(R.drawable.ic_foreground_mono)

    // 入场编排：Logo 弹性浮起 → 字标 → 说明 → 按钮，四级错峰，
    // 原来这一页是直接"啪"地出现，切过来太生硬
    val enterLogo = rememberHeroEnter(0)
    val enterTitle = rememberHeroEnter(110)
    val enterCaption = rememberHeroEnter(220)
    val enterButton = rememberHeroEnter(320)

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header — 真正垂直居中
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().align(Alignment.Center)
        ) {
            if (logoMask != null) {
                AboutGradientLogo(
                    logo = logoMask,
                    animationTime = animationTime,
                    dark = darkTheme,
                    logoSize = 132.dp,
                    modifier = Modifier.graphicsLayer {
                        val p = enterLogo.value
                        scaleX = 0.86f + 0.14f * p
                        scaleY = 0.86f + 0.14f * p
                        alpha = p
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            GradientWordmark(
                text = "Termux Ultra",
                animationTime = animationTime,
                dark = darkTheme,
                fontSize = 36,
                modifier = Modifier.heroEnter(enterTitle)
            )

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = stringResource(R.string.oobe2_install_done_title),
                style = TextStyle(
                    fontSize = KiType.heading,
                    fontWeight = FontWeight.Medium,
                    color = headerFg.copy(alpha = 0.85f)
                ),
                modifier = Modifier.heroEnter(enterCaption)
            )
        }

        // 完成按钮 — 底部居中
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 120.dp)
                .fillMaxWidth()
                .padding(horizontal = 40.dp)
                .height(56.dp)
                .graphicsLayer {
                    val p = enterButton.value
                    alpha = p
                    translationY = (1f - p) * 12.dp.toPx()
                }
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = if (darkTheme) 0.15f else 0.9f))
                .clickable { onComplete() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.overview_done),
                style = TextStyle(
                    fontSize = KiType.title,
                    fontWeight = FontWeight.Bold,
                    color = if (darkTheme) Color.White else Color.Black
                )
            )
        }
    }
}

// ==================== 动态圆形揭示 Shape ====================
// 用于 Circular Reveal 动画，圆心和半径都可以动态改变
private class DynamicCircleShape(
    private val center: Offset,  // px - 相对于 Box 左上角
    private val radius: Float    // px
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val r = radius.coerceAtLeast(0f)
        val path = androidx.compose.ui.graphics.Path()
        val rect = androidx.compose.ui.geometry.Rect(
            left = center.x - r,
            top = center.y - r,
            right = center.x + r,
            bottom = center.y + r
        )
        path.addOval(rect)
        return Outline.Generic(path)
    }
}



