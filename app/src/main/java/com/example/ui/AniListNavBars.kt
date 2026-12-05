package com.example.ui

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.graphics.luminance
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
import com.example.R
import com.example.ui.theme.AniListInkLight
import com.example.ui.theme.AniListSoftTextDark
import com.example.ui.theme.AniListSoftTextLight
import com.example.ui.theme.AniListWhite
import com.example.ui.theme.GlassActionBgDark
import com.example.ui.theme.GlassActionBgLight
import com.example.ui.theme.GlassActivePillDark
import com.example.ui.theme.GlassActivePillLight
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.SoraFontFamily
import com.example.web.AniListHaptics
import com.example.web.AniTab
import com.example.web.BlurPillRect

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
    val badgeBorderColor = MaterialTheme.colorScheme.background
    val badgeContentColor = if (animatedAccent.luminance() > 0.55f) Color(0xFF11111B) else AniListWhite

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
                            val badgeText = if (unreadNotifications > 99) "99+" else unreadNotifications.toString()
                            Box(
                                modifier = Modifier
                                    .offset(x = (-1).dp, y = 1.dp)
                                    .clip(CircleShape)
                                    .background(animatedAccent)
                                    .border(1.dp, badgeBorderColor, CircleShape)
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = badgeText,
                                    color = badgeContentColor,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 9.sp,
                                    maxLines = 1,
                                )
                            }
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
    val badgeBorderColor = MaterialTheme.colorScheme.background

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
                .testTag("floating_bottom_navbar"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            tabs.forEach { spec ->
                val isSelected = activeTab == spec.tab
                val badgeCount = if (spec.tab == AniTab.NOTIFICATION) unreadNotifications else 0
                FloatingBottomNavItem(
                    spec = spec,
                    selected = isSelected,
                    accentColor = animatedAccent,
                    activePillFill = activePillFill,
                    inactiveTint = inactiveTint,
                    activeLabelTint = activeLabelTint,
                    badgeBorderColor = badgeBorderColor,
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
    activePillFill: Color,
    inactiveTint: Color,
    activeLabelTint: Color,
    badgeBorderColor: Color,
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

    val pillBg by animateColorAsState(
        targetValue = if (selected) activePillFill else Color.Transparent,
        animationSpec = tween(durationMillis = 190),
        label = "nav_pill_bg",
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

    val badgeContentColor = if (accentColor.luminance() > 0.55f) Color(0xFF11111B) else AniListWhite
    val label = stringResource(spec.labelRes)

    Box(
        modifier = modifier
            .scale(containerScale)
            .heightIn(min = 50.dp)
            .clip(CircleShape)
            .background(pillBg)
            .clickable(
                interactionSource = interaction,
                indication = ripple(bounded = true, color = accentColor),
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
                    val badgeText = if (badgeCount > 99) "99+" else badgeCount.toString()
                    Box(
                        modifier = Modifier
                            .offset(x = 8.dp, y = (-5).dp)
                            .clip(CircleShape)
                            .background(accentColor)
                            .border(1.dp, badgeBorderColor, CircleShape)
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = badgeText,
                            color = badgeContentColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 9.sp,
                            maxLines = 1,
                        )
                    }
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
