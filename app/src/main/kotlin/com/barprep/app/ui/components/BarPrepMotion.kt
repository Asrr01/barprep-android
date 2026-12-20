package com.barprep.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.barprep.app.ui.theme.LocalBarPrepPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

// 1. TOGGLE SMASH
@Composable
fun SmashToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalBarPrepPalette.current
    val haptic = LocalHapticFeedback.current
    val scaleX = remember { Animatable(1f) }
    val scaleY = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium),
        label = "toggleThumb",
    )

    Box(
        modifier = modifier
            .size(width = 52.dp, height = 30.dp)
            .graphicsLayer {
                this.scaleX = scaleX.value
                this.scaleY = scaleY.value
            }
            .clip(CircleShape)
            .background(if (checked) palette.sageMoss else palette.canvas)
            .border(1.dp, if (checked) palette.softEucalyptus else palette.elevatedBorder, CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                scope.launch {
                    scaleX.snapTo(1.22f)
                    scaleY.snapTo(0.80f)
                    scaleX.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow))
                }
                scope.launch {
                    scaleY.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow))
                }
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(if (checked) palette.warmOatCream else palette.secondaryText),
        )
    }
}

// 2. TAB PILL GLIDE
@Composable
fun <T> GlidingTabBar(
    items: List<T>,
    selectedItem: T,
    onSelect: (T) -> Unit,
    labelOf: (T) -> String,
    iconOf: @Composable (T, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalBarPrepPalette.current
    val selectedIndex = items.indexOf(selectedItem).coerceAtLeast(0)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(999.dp))
            .border(1.dp, palette.glassBorder, RoundedCornerShape(999.dp)),
        shape = RoundedCornerShape(999.dp),
        color = palette.glassChrome,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
        ) {
            val tabWidth = maxWidth / items.size.coerceAtLeast(1)
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                label = "tabGlide",
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .height(48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.sageMoss.copy(alpha = 0.42f))
                    .border(1.dp, palette.softEucalyptus.copy(alpha = 0.35f), RoundedCornerShape(999.dp)),
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                items.forEach { item ->
                    val selected = item == selectedItem
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onSelect(item) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        iconOf(item, selected)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = labelOf(item),
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) palette.primaryText else palette.secondaryText,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

// 3. SKELETON HANDOFF
@Composable
fun SkeletonHandoff(
    key: Any?,
    fastMode: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (fastMode) {
        Box(modifier = modifier) { content() }
        return
    }
    val palette = LocalBarPrepPalette.current
    var showSkeleton by remember(key) { mutableStateOf(true) }

    LaunchedEffect(key) {
        showSkeleton = true
        delay(170L)
        showSkeleton = false
    }

    val shimmer = rememberInfiniteTransition(label = "shimmer")
    val alpha by shimmer.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "shimmerAlpha",
    )

    AnimatedContent(
        targetState = showSkeleton,
        modifier = modifier,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
        label = "skeletonHandoff",
    ) { loading ->
        if (loading) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(3) { idx ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (idx == 0) 0.72f else 1f)
                            .height(if (idx == 0) 28.dp else 72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.elevated.copy(alpha = alpha)),
                    )
                }
            }
        } else {
            content()
        }
    }
}

// 4. BUTTON TO PROGRESS
enum class ButtonMorphState { IDLE, LOADING, DONE }

@Composable
fun MorphProgressButton(
    text: String,
    doneText: String = "Done",
    containerColor: Color,
    contentColor: Color,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    fastMode: Boolean = false,
) {
    var morphState by remember { mutableStateOf(ButtonMorphState.IDLE) }
    val scope = rememberCoroutineScope()

    val corner by animateDpAsState(
        targetValue = if (morphState == ButtonMorphState.LOADING) 999.dp else 16.dp,
        animationSpec = spring(dampingRatio = 0.7f),
        label = "btnCorner",
    )

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(corner))
            .background(containerColor)
            .clickable(enabled = morphState == ButtonMorphState.IDLE) {
                if (fastMode) {
                    onAction()
                } else {
                    scope.launch {
                        morphState = ButtonMorphState.LOADING
                        delay(260L)
                        morphState = ButtonMorphState.DONE
                        delay(200L)
                        onAction()
                        morphState = ButtonMorphState.IDLE
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = morphState,
            transitionSpec = {
                (fadeIn(tween(150)) + scaleIn(initialScale = 0.85f)) togetherWith
                    (fadeOut(tween(120)) + scaleOut(targetScale = 0.85f))
            },
            label = "btnMorph",
        ) { state ->
            when (state) {
                ButtonMorphState.IDLE -> Text(
                    text = text,
                    color = contentColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
                ButtonMorphState.LOADING -> CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = contentColor,
                    strokeWidth = 2.5.dp,
                )
                ButtonMorphState.DONE -> Text(
                    text = doneText,
                    color = contentColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

// 5. ORIGIN AWARE MENU
@Composable
fun OriginAwareMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    items: List<Pair<String, () -> Unit>>,
) {
    val palette = LocalBarPrepPalette.current
    if (expanded) {
        Popup(
            alignment = Alignment.TopEnd,
            onDismissRequest = onDismiss,
        ) {
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(
                    initialScale = 0.25f,
                    transformOrigin = TransformOrigin(1f, 0f),
                    animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium),
                ) + fadeIn(tween(140)),
                exit = scaleOut(
                    targetScale = 0.25f,
                    transformOrigin = TransformOrigin(1f, 0f),
                ) + fadeOut(tween(100)),
            ) {
                Surface(
                    modifier = Modifier
                        .padding(top = 42.dp, end = 6.dp)
                        .shadow(14.dp, RoundedCornerShape(16.dp))
                        .border(1.dp, palette.glassBorder, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.elevated,
                ) {
                    Column(modifier = Modifier.width(172.dp).padding(vertical = 6.dp)) {
                        items.forEach { (label, action) ->
                            Text(
                                text = label,
                                color = palette.primaryText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onDismiss()
                                        action()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

// 6. SEARCH EXPAND
@Composable
fun ExpandableSearchPill(
    expanded: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalBarPrepPalette.current
    val focusManager = LocalFocusManager.current
    val pillWidth by animateDpAsState(
        targetValue = if (expanded) 248.dp else 44.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "searchExpand",
    )

    Row(
        modifier = modifier
            .height(44.dp)
            .width(pillWidth)
            .clip(CircleShape)
            .background(palette.glassChrome)
            .border(1.dp, palette.glassBorder, CircleShape)
            .padding(horizontal = if (expanded) 12.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (expanded) Arrangement.SpaceBetween else Arrangement.Center,
    ) {
        if (expanded) {
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                textStyle = TextStyle(color = palette.primaryText, fontSize = 14.sp),
                cursorBrush = SolidColor(palette.goldenCrema),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text("Search drinks, books...", color = palette.captionText, fontSize = 14.sp)
                    }
                    inner()
                },
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable {
                        onQueryChange("")
                        focusManager.clearFocus()
                        onToggleExpand()
                    },
                contentAlignment = Alignment.Center,
            ) {
                CloseIcon(tint = palette.secondaryText, size = 14.dp)
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onToggleExpand),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    drawCircle(
                        color = palette.primaryText,
                        radius = size.minDimension * 0.34f,
                        center = Offset(size.width * 0.42f, size.height * 0.42f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()),
                    )
                    drawLine(
                        color = palette.primaryText,
                        start = Offset(size.width * 0.66f, size.height * 0.66f),
                        end = Offset(size.width * 0.90f, size.height * 0.90f),
                        strokeWidth = 2.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    )
                }
            }
        }
    }
}

// 7. VELOCITY TILT
@Composable
fun rememberScrollVelocityTilt(listState: LazyListState): Float {
    var lastOffset by remember { mutableIntStateOf(0) }
    var lastIndex by remember { mutableIntStateOf(0) }
    val rawTilt by remember {
        derivedStateOf {
            val curIdx = listState.firstVisibleItemIndex
            val curOff = listState.firstVisibleItemScrollOffset
            val delta = ((curIdx - lastIndex) * 400 + (curOff - lastOffset)).coerceIn(-120, 120)
            lastIndex = curIdx
            lastOffset = curOff
            if (!listState.isScrollInProgress) 0f else (delta / 30f).coerceIn(-3.5f, 3.5f)
        }
    }
    val animatedTilt by animateFloatAsState(
        targetValue = rawTilt,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "velocityTilt",
    )
    return animatedTilt
}

fun Modifier.velocityTilt(tiltDegrees: Float): Modifier = this.graphicsLayer {
    rotationX = tiltDegrees
    cameraDistance = 14f * density
}

// 8. DARK MODE WIPE (INK-LIKE)
@Composable
fun InkWipeThemeOverlay(
    wipeColor: Color?,
    origin: Offset,
    onWipeComplete: () -> Unit,
) {
    if (wipeColor == null) return
    val radiusFraction = remember(wipeColor) { Animatable(0f) }

    LaunchedEffect(wipeColor) {
        radiusFraction.snapTo(0f)
        radiusFraction.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        onWipeComplete()
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val maxRadius = hypot(size.width, size.height)
        drawCircle(
            color = wipeColor.copy(alpha = (1f - radiusFraction.value * 0.65f).coerceIn(0f, 1f)),
            radius = maxRadius * radiusFraction.value,
            center = origin,
        )
    }
}

// 9. NUMBER ODOMETER
@Composable
fun OdometerText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        text.forEachIndexed { idx, ch ->
            AnimatedContent(
                targetState = ch,
                transitionSpec = {
                    (slideInVertically(tween(200)) { it / 2 } + fadeIn(tween(150))) togetherWith
                        (slideOutVertically(tween(160)) { -it / 2 } + fadeOut(tween(120)))
                },
                label = "odometer-$idx",
            ) { digit ->
                Text(text = digit.toString(), style = style, color = color)
            }
        }
    }
}

// 10. DRAG LIFT
fun Modifier.dragLift(): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "dragLiftScale",
    )
    val elevation by animateDpAsState(
        targetValue = if (pressed) 14.dp else 2.dp,
        animationSpec = tween(150),
        label = "dragLiftElev",
    )
    this
        .shadow(elevation, RoundedCornerShape(20.dp))
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}

// 11. SWIPE ACTIONS
@Composable
fun SwipeActionCard(
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    leftLabel: String = "Discard",
    rightLabel: String = "Remake",
    leftColor: Color,
    rightColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    val animatedOffset by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "swipeOffset",
    )
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
    ) {
        Row(
            modifier = Modifier
                .matchParentSize()
                .background(if (animatedOffset < 0f) leftColor else rightColor)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = rightLabel,
                color = Color(0xFFEFEADF),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            )
            Text(
                text = leftLabel,
                color = Color(0xFFEFEADF),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            )
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (offsetX < -160f) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSwipeLeft()
                            } else if (offsetX > 160f) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSwipeRight()
                            }
                            offsetX = 0f
                        },
                        onDragCancel = { offsetX = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            offsetX = (offsetX + dragAmount).coerceIn(-240f, 240f)
                        },
                    )
                },
        ) {
            content()
        }
    }
}

// 12. CAROUSEL DEPTH
fun Modifier.carouselDepth(pageOffset: Float): Modifier = this.graphicsLayer {
    val absOff = abs(pageOffset).coerceIn(0f, 1f)
    val scale = 1f - (absOff * 0.12f)
    scaleX = scale
    scaleY = scale
    alpha = 1f - (absOff * 0.32f)
    rotationY = (pageOffset * -10f).coerceIn(-12f, 12f)
    cameraDistance = 12f * density
}
