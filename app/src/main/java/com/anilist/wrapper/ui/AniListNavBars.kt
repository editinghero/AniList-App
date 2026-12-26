package com.anilist.wrapper.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.anilist.wrapper.R
import com.anilist.wrapper.ui.theme.AniListInkLight
import com.anilist.wrapper.ui.theme.AniListSoftTextDark
import com.anilist.wrapper.ui.theme.AniListSoftTextLight
import com.anilist.wrapper.ui.theme.AniListWhite
import com.anilist.wrapper.ui.theme.GlassActionBgDark
import com.anilist.wrapper.ui.theme.GlassActionBgLight
import com.anilist.wrapper.ui.theme.GlassActivePillDark
import com.anilist.wrapper.ui.theme.GlassActivePillLight
import com.anilist.wrapper.ui.theme.GlassBorderDark
import com.anilist.wrapper.ui.theme.GlassBorderLight
import com.anilist.wrapper.ui.theme.SoraFontFamily
import com.anilist.wrapper.web.AniListHaptics
import com.anilist.wrapper.web.AniTab
import com.anilist.wrapper.web.BlurPillRect

@Composable
fun FloatingAniListTopBar(
    isDark: Boolean,
    accentColor: Color,
    glassColor: Color,
    isLandingPage: Boolean,
    swapForumNotification: Boolean,
    unreadNotifications: Int,
    avatarUrl: String,
    onBrandClick: () -> Unit,
    onForumOrNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSignInClick: () -> Unit,
    onPillBoundsChanged: (BlurPillRect) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current

    val glassFill by animateColorAsState(
        targetValue = glassColor,
        animationSpec = tween(durationMillis = 220),
        label = "top_glass_fill",
    )
    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(durationMillis = 220),
        label = "top_accent",
    )
    val glassBorder = if (isDark) GlassBorderDark else GlassBorderLight
    val actionFill = if (isDark) GlassActionBgDark else GlassActionBgLight
    val primaryText = if (isDark) AniListWhite else AniListInkLight
    val badgeBorderColor = MaterialTheme.colorScheme.surface
    val unreadDotColor = if (isDark) Color(0xFFFF4D61) else Color(0xFFD93044)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 430.dp)
                .onGloballyPositioned { coords ->
                    val bounds = coords.boundsInWindow()
                    if (bounds.top >= 0f && bounds.width > 0f && bounds.height > 0f) {
                        with(density) {
                            onPillBoundsChanged(
                                BlurPillRect(
                                    leftDp = kotlin.math.round(bounds.left.toDp().value),
                                    topDp = kotlin.math.round(bounds.top.toDp().value),
                                    widthDp = kotlin.math.round(bounds.width.toDp().value),
                                    heightDp = kotlin.math.round(bounds.height.toDp().value),
                                    visible = true,
                                ),
                            )
                        }
                    }
                }
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.28f),
                    spotColor = Color.Black.copy(alpha = 0.36f),
                )
                .clip(CircleShape)
                .background(glassFill)
                .border(width = 0.75.dp, color = glassBorder, shape = CircleShape)
                .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                .testTag("floating_top_navbar"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val brandInteraction = remember { MutableInteractionSource() }
            val brandPressed by brandInteraction.collectIsPressedAsState()
            val brandScale by animateFloatAsState(
                targetValue = if (brandPressed) 0.94f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "brand_scale",
            )

            Box(
                modifier = Modifier
                    .scale(brandScale)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(
                        interactionSource = brandInteraction,
                        indication = ripple(color = primaryText),
                        onClick = {
                            AniListHaptics.play(context, "nav", view)
                            onBrandClick()
                        },
                    )
                    .heightIn(min = 38.dp)
                    .padding(horizontal = 4.dp)
                    .testTag("top_brand_logo"),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = primaryText,
                                fontWeight = FontWeight.Bold,
                            ),
                        ) {
                            append(stringResource(R.string.brand_ani))
                        }
                        withStyle(
                            SpanStyle(
                                color = animatedAccent,
                                fontWeight = FontWeight.Bold,
                            ),
                        ) {
                            append(stringResource(R.string.brand_list))
                        }
                    },
                    fontFamily = SoraFontFamily,
                    fontSize = 18.sp,
                    letterSpacing = (-0.5).sp,
                    maxLines = 1,
                )
            }

            if (isLandingPage) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (!swapForumNotification) {
                        GlassCircleActionButton(
                            contentDescription = stringResource(R.string.cd_forum),
                            fillColor = actionFill,
                            borderColor = glassBorder,
                            rippleColor = primaryText,
                            onClick = {
                                AniListHaptics.play(context, "nav", view)
                                onForumOrNotificationClick()
                            },
                            tag = "top_forum_button",
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Forum,
                                contentDescription = stringResource(R.string.cd_forum),
                                tint = primaryText.copy(alpha = 0.88f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    val signInInteraction = remember { MutableInteractionSource() }
                    val signInPressed by signInInteraction.collectIsPressedAsState()
                    val signInScale by animateFloatAsState(
                        targetValue = if (signInPressed) 0.92f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "signin_scale",
                    )

                    Row(
                        modifier = Modifier
                            .scale(signInScale)
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(actionFill)
                            .border(0.75.dp, glassBorder, CircleShape)
                            .clickable(
                                interactionSource = signInInteraction,
                                indication = ripple(color = animatedAccent),
                                onClick = {
                                    AniListHaptics.play(context, "nav", view)
                                    onSignInClick()
                                },
                            )
                            .padding(horizontal = 12.dp)
                            .testTag("top_signin_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Login,
                            contentDescription = stringResource(R.string.action_sign_in),
                            tint = animatedAccent,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_sign_in),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                            color = primaryText,
                            maxLines = 1,
                        )
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    val topSwapDesc = stringResource(
                        if (swapForumNotification) R.string.cd_notifications else R.string.cd_forum,
                    )
                    val topSwapTag = if (swapForumNotification) "top_notification_button" else "top_forum_button"
                    Box(contentAlignment = Alignment.TopEnd) {
                        GlassCircleActionButton(
                            contentDescription = topSwapDesc,
                            fillColor = actionFill,
                            borderColor = glassBorder,
                            rippleColor = primaryText,
                            onClick = {
                                AniListHaptics.play(context, "nav", view)
                                onForumOrNotificationClick()
                            },
                            tag = topSwapTag,
                        ) {
                            Icon(
                                imageVector = if (swapForumNotification) {
                                    Icons.Outlined.Notifications
                                } else {
                                    Icons.Outlined.Forum
                                },
                                contentDescription = topSwapDesc,
                                tint = primaryText.copy(alpha = 0.88f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        if (swapForumNotification && unreadNotifications > 0) {
                            Box(
                                modifier = Modifier
                                    .offset(x = (-4).dp, y = 4.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(unreadDotColor)
                                    .border(1.5.dp, badgeBorderColor, CircleShape)
                                    .testTag("top_notification_unread_dot"),
                            )
                        }
                    }

                    GlassCircleActionButton(
                        contentDescription = stringResource(R.string.cd_profile),
                        fillColor = actionFill,
                        borderColor = glassBorder,
                        rippleColor = primaryText,
                        onClick = {
                            AniListHaptics.play(context, "nav", view)
                            onProfileClick()
                        },
                        tag = "top_profile_button",
                    ) {
                        if (avatarUrl.isNotBlank()) {
                            AsyncImage(
                                model = avatarUrl,
                                contentDescription = stringResource(R.string.cd_profile),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = stringResource(R.string.cd_profile),
                                tint = primaryText.copy(alpha = 0.88f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    GlassCircleActionButton(
                        contentDescription = stringResource(R.string.cd_settings),
                        fillColor = actionFill,
                        borderColor = glassBorder,
                        rippleColor = primaryText,
                        onClick = {
                            AniListHaptics.play(context, "nav", view)
                            onSettingsClick()
                        },
                        tag = "top_settings_button",
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = primaryText.copy(alpha = 0.88f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassCircleActionButton(
    contentDescription: String,
    fillColor: Color,
    borderColor: Color,
    rippleColor: Color,
    onClick: () -> Unit,
    tag: String,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "circle_btn_scale",
    )

    Box(
        modifier = Modifier
            .size(40.dp)
            .scale(scale)
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(bounded = true, color = rippleColor),
                onClickLabel = contentDescription,
                onClick = onClick,
            )
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(fillColor)
                .border(0.75.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

private data class NavTabSpec(
    val tab: AniTab,
    val labelRes: Int,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val testTag: String,
)

@Composable
fun FloatingAniListBottomBar(
    isDark: Boolean,
    accentColor: Color,
    glassColor: Color,
    swapForumNotification: Boolean,
    activeTab: AniTab?,
    unreadNotifications: Int,
    onSelectTab: (AniTab) -> Unit,
    onPillBoundsChanged: (BlurPillRect) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current

    val tabs = remember(swapForumNotification) {
        listOf(
            NavTabSpec(
                tab = AniTab.HOME,
                labelRes = R.string.nav_home,
                activeIcon = Icons.Rounded.Home,
                inactiveIcon = Icons.Outlined.Home,
                testTag = "nav_home",
            ),
            NavTabSpec(
                tab = AniTab.ANIME,
                labelRes = R.string.nav_anime,
                activeIcon = Icons.Rounded.LiveTv,
                inactiveIcon = Icons.Outlined.LiveTv,
                testTag = "nav_anime",
            ),
            NavTabSpec(
                tab = AniTab.MANGA,
                labelRes = R.string.nav_manga,
                activeIcon = Icons.Rounded.MenuBook,
                inactiveIcon = Icons.Outlined.MenuBook,
                testTag = "nav_manga",
            ),
            NavTabSpec(
                tab = AniTab.SEARCH,
                labelRes = R.string.nav_search,
                activeIcon = Icons.Rounded.Search,
                inactiveIcon = Icons.Outlined.Search,
                testTag = "nav_search",
            ),
            if (swapForumNotification) {
                NavTabSpec(
                    tab = AniTab.FORUM,
                    labelRes = R.string.nav_forum,
                    activeIcon = Icons.Rounded.Forum,
                    inactiveIcon = Icons.Outlined.Forum,
                    testTag = "nav_forum",
                )
            } else {
                NavTabSpec(
                    tab = AniTab.NOTIFICATION,
                    labelRes = R.string.nav_notification,
                    activeIcon = Icons.Rounded.Notifications,
                    inactiveIcon = Icons.Outlined.Notifications,
                    testTag = "nav_notification",
                )
            },
        )
    }

    val glassFill by animateColorAsState(
        targetValue = glassColor,
        animationSpec = tween(durationMillis = 220),
        label = "bottom_glass_fill",
    )
    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(durationMillis = 220),
        label = "bottom_accent",
    )
    val glassBorder = if (isDark) GlassBorderDark else GlassBorderLight
    val activePillFill = if (isDark) GlassActivePillDark else GlassActivePillLight
    val inactiveTint = if (isDark) AniListSoftTextDark else AniListSoftTextLight
    val activeLabelTint = if (isDark) AniListWhite else AniListInkLight
    val badgeBorderColor = MaterialTheme.colorScheme.surface
    val unreadDotColor = if (isDark) Color(0xFFFF4D61) else Color(0xFFD93044)

    // Sliding selection pill. Positions are in tab units: 0f = first tab.
    val selectedIndex = tabs.indexOfFirst { it.tab == activeTab }
    // dragPosition changes on every touch event, so composition must not read it
    // directly. Only the draw phase does; composition sees the derived values.
    var dragPosition by remember { mutableStateOf<Float?>(null) }
    var releasedFrom by remember { mutableStateOf<Float?>(null) }
    val latestSelectedIndex by rememberUpdatedState(selectedIndex)
    val isDragging by remember { derivedStateOf { dragPosition != null } }
    val highlightedIndex by remember {
        derivedStateOf { dragPosition?.roundToInt() ?: latestSelectedIndex }
    }

    val pillPosition = remember { Animatable(selectedIndex.coerceAtLeast(0).toFloat()) }
    var pillHidden by remember { mutableStateOf(selectedIndex < 0) }
    LaunchedEffect(selectedIndex, isDragging) {
        // While held, the pill follows the finger with no animation.
        if (isDragging) return@LaunchedEffect
        releasedFrom?.let {
            pillPosition.snapTo(it)
            pillHidden = false
            releasedFrom = null
        }
        if (selectedIndex < 0) {
            pillHidden = true
        } else if (pillHidden) {
            pillPosition.snapTo(selectedIndex.toFloat())
            pillHidden = false
        } else {
            pillPosition.animateTo(
                targetValue = selectedIndex.toFloat(),
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }
    val pillAlpha by animateFloatAsState(
        targetValue = if (highlightedIndex >= 0) 1f else 0f,
        animationSpec = tween(durationMillis = 150),
        label = "nav_pill_alpha",
    )
    val pillLift by animateFloatAsState(
        targetValue = if (isDragging) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "nav_pill_lift",
    )

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val latestOnSelectTab by rememberUpdatedState(onSelectTab)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .onGloballyPositioned { coords ->
                    val bounds = coords.boundsInWindow()
                    if (bounds.top >= 0f && bounds.width > 0f && bounds.height > 0f) {
                        with(density) {
                            onPillBoundsChanged(
                                BlurPillRect(
                                    leftDp = kotlin.math.round(bounds.left.toDp().value),
                                    topDp = kotlin.math.round(bounds.top.toDp().value),
                                    widthDp = kotlin.math.round(bounds.width.toDp().value),
                                    heightDp = kotlin.math.round(bounds.height.toDp().value),
                                    visible = true,
                                ),
                            )
                        }
                    }
                }
                .shadow(
                    elevation = 12.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.28f),
                    spotColor = Color.Black.copy(alpha = 0.40f),
                )
                .clip(CircleShape)
                .background(glassFill)
                .border(width = 0.75.dp, color = glassBorder, shape = CircleShape)
                .padding(horizontal = 5.dp, vertical = 5.dp)
                .testTag("floating_bottom_navbar")
                .pointerInput(tabs, isRtl) {
                    val gap = 2.dp.toPx()
                    fun positionAt(x: Float): Float {
                        val itemWidth = (size.width - gap * (tabs.size - 1)) / tabs.size
                        val logicalX = if (isRtl) size.width - x else x
                        return ((logicalX - itemWidth / 2f) / (itemWidth + gap))
                            .coerceIn(0f, tabs.lastIndex.toFloat())
                    }
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            val index = dragPosition?.roundToInt()
                            if (index != null && index != latestSelectedIndex) {
                                latestOnSelectTab(tabs[index].tab)
                            }
                            releasedFrom = dragPosition
                            dragPosition = null
                        },
                        onDragCancel = {
                            releasedFrom = dragPosition
                            dragPosition = null
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val next = positionAt(change.position.x)
                            val previousIndex = dragPosition?.roundToInt() ?: latestSelectedIndex
                            if (next.roundToInt() != previousIndex) {
                                AniListHaptics.play(context, "tick", view)
                            }
                            dragPosition = next
                        },
                    )
                }
                .drawBehind {
                    if (pillAlpha == 0f) return@drawBehind
                    val gap = 2.dp.toPx()
                    val itemWidth = (size.width - gap * (tabs.size - 1)) / tabs.size
                    // Stretch slightly while moving, grow slightly while held.
                    val stretch = itemWidth * (abs(pillPosition.velocity) * 0.02f).coerceAtMost(0.22f)
                    val grow = 3.dp.toPx() * pillLift
                    val width = itemWidth + stretch + grow * 2
                    val height = size.height + grow * 2
                    val position = dragPosition ?: releasedFrom ?: pillPosition.value
                    val start = position * (itemWidth + gap)
                    val left = if (isRtl) size.width - start - itemWidth else start
                    drawRoundRect(
                        color = activePillFill,
                        topLeft = Offset(left - (stretch / 2) - grow, -grow),
                        size = Size(width, height),
                        cornerRadius = CornerRadius(height / 2),
                        alpha = pillAlpha,
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            tabs.forEachIndexed { index, spec ->
                val isSelected = highlightedIndex == index
                val badgeCount = if (spec.tab == AniTab.NOTIFICATION) unreadNotifications else 0
                FloatingBottomNavItem(
                    spec = spec,
                    selected = isSelected,
                    accentColor = animatedAccent,
                    inactiveTint = inactiveTint,
                    activeLabelTint = activeLabelTint,
                    badgeBorderColor = badgeBorderColor,
                    unreadDotColor = unreadDotColor,
                    badgeCount = badgeCount,
                    onClick = {
                        AniListHaptics.play(context, "nav", view)
                        onSelectTab(spec.tab)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun FloatingBottomNavItem(
    spec: NavTabSpec,
    selected: Boolean,
    accentColor: Color,
    inactiveTint: Color,
    activeLabelTint: Color,
    badgeBorderColor: Color,
    unreadDotColor: Color,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val containerScale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "nav_item_scale",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "nav_icon_scale",
    )

    val iconTint by animateColorAsState(
        targetValue = if (selected) accentColor else inactiveTint,
        animationSpec = tween(durationMillis = 180),
        label = "nav_tint",
    )
    val labelTint by animateColorAsState(
        targetValue = if (selected) activeLabelTint else inactiveTint,
        animationSpec = tween(durationMillis = 180),
        label = "nav_label_tint",
    )

    val label = stringResource(spec.labelRes)

    Box(
        modifier = modifier
            .scale(containerScale)
            .heightIn(min = 50.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClickLabel = label,
                onClick = onClick,
            )
            .padding(vertical = 5.dp, horizontal = 2.dp)
            .testTag(spec.testTag),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = if (selected) spec.activeIcon else spec.inactiveIcon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier
                        .size(20.dp)
                        .scale(iconScale),
                )
                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 2.dp, y = (-2).dp)
                            .size(8.5.dp)
                            .clip(CircleShape)
                            .background(unreadDotColor)
                            .border(1.5.dp, badgeBorderColor, CircleShape)
                            .testTag("bottom_notification_unread_dot"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 9.5.sp,
                    letterSpacing = (-0.2).sp,
                ),
                color = labelTint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
