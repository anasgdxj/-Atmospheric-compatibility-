package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.example.R
import com.example.data.PlayerStatsSnapshot
import com.example.model.CustomPackData
import com.example.model.VibeAvatar
import com.example.model.VibePack
import com.example.model.VibeRankCalculator
import com.example.ui.components.JoinChallengeDialog
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.components.VibeTopBar
import com.example.ui.theme.CoralPop
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintBright
import com.example.ui.theme.PorcelainBorder
import com.example.ui.theme.PorcelainCard
import com.example.ui.theme.PorcelainMuted
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.VioletBright
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletSoft
import com.example.util.WeeklyCountdown
import com.example.util.rememberReducedMotion
import com.example.viewmodel.MainTab
import com.google.firebase.auth.FirebaseUser

@Composable
fun HomeScreen(
    activeTab: MainTab,
    playerName: String,
    nameError: String?,
    selectedPack: VibePack,
    selectedCustomPack: CustomPackData?,
    timedModeEnabled: Boolean,
    stats: PlayerStatsSnapshot,
    weeklyCountdown: WeeklyCountdown,
    showJoinDialog: Boolean,
    joinInput: String,
    joinError: String?,
    currentUser: FirebaseUser?,
    isSigningIn: Boolean,
    authError: String?,
    cloudSyncMessage: String?,
    onSelectTab: (MainTab) -> Unit,
    onNameChanged: (String) -> Unit,
    onSelectAvatar: (VibeAvatar) -> Unit,
    onSelectPack: (VibePack) -> Unit,
    onSelectCustomPack: (CustomPackData) -> Unit,
    onDeleteCustomPack: (String) -> Unit,
    onOpenCustomPackBuilder: () -> Unit,
    onOpenSquad: () -> Unit,
    onToggleTimedMode: () -> Unit,
    onPickRandomPack: () -> Unit,
    onStartChallenge: () -> Unit,
    onStartWeeklyChallenge: () -> Unit,
    onRevisitStart: () -> Unit,
    onToggleMute: () -> Unit,
    onResetStats: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onGoogleSignOut: () -> Unit,
    onSyncCloudNow: () -> Unit,
    onOpenJoinDialog: () -> Unit,
    onDismissJoinDialog: () -> Unit,
    onJoinInputChanged: (String) -> Unit,
    onSubmitJoinInput: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()

    BackHandler(enabled = activeTab != MainTab.HOME) {
        onSelectTab(MainTab.HOME)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightDeep, MidnightBase, Color(0xFF1A163A))
                )
            )
    ) {
        val useSideRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                if (!useSideRail) {
                    VibeBottomNavBar(
                        activeTab = activeTab,
                        onSelectTab = onSelectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .statusBarsPadding()
            ) {
                if (useSideRail) {
                    VibeSideNavRail(
                        activeTab = activeTab,
                        onSelectTab = onSelectTab
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 560.dp)
                    ) {
                        VibeTopBar(
                            stats = stats,
                            onOpenStats = { onSelectTab(MainTab.BADGES) },
                            onToggleMute = onToggleMute,
                            onLogoClick = onRevisitStart
                        )

                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = {
                                if (reducedMotion) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    fadeIn(animationSpec = tween(200)) togetherWith
                                        fadeOut(animationSpec = tween(160))
                                }
                            },
                            label = "main_tab_transition",
                            modifier = Modifier.weight(1f)
                        ) { tab ->
                            when (tab) {
                                MainTab.HOME -> HomeStartDestination(
                                    playerName = playerName,
                                    nameError = nameError,
                                    selectedPack = selectedPack,
                                    selectedCustomPack = selectedCustomPack,
                                    timedModeEnabled = timedModeEnabled,
                                    stats = stats,
                                    weeklyCountdown = weeklyCountdown,
                                    onNameChanged = onNameChanged,
                                    onSelectAvatar = onSelectAvatar,
                                    onBrowsePacks = { onSelectTab(MainTab.PACKS) },
                                    onPickRandomPack = onPickRandomPack,
                                    onToggleTimedMode = onToggleTimedMode,
                                    onOpenWeekly = { onSelectTab(MainTab.WEEKLY) },
                                    onOpenSquad = onOpenSquad,
                                    onOpenCustomPackBuilder = onOpenCustomPackBuilder,
                                    onStartChallenge = onStartChallenge,
                                    onOpenJoinDialog = onOpenJoinDialog
                                )

                                MainTab.PACKS -> PacksDestination(
                                    selectedPack = selectedPack,
                                    selectedCustomPack = selectedCustomPack,
                                    customPacks = stats.customPacks,
                                    timedModeEnabled = timedModeEnabled,
                                    playerName = playerName,
                                    onSelectPack = onSelectPack,
                                    onSelectCustomPack = onSelectCustomPack,
                                    onDeleteCustomPack = onDeleteCustomPack,
                                    onOpenCustomPackBuilder = onOpenCustomPackBuilder,
                                    onToggleTimedMode = onToggleTimedMode,
                                    onPickRandomPack = onPickRandomPack,
                                    onStartWithPack = onStartChallenge
                                )

                                MainTab.WEEKLY -> WeeklyDestination(
                                    stats = stats,
                                    weeklyCountdown = weeklyCountdown,
                                    onStartWeeklyChallenge = onStartWeeklyChallenge
                                )

                                MainTab.BADGES -> BadgesDestination(
                                    stats = stats,
                                    currentUser = currentUser,
                                    isSigningIn = isSigningIn,
                                    authError = authError,
                                    cloudSyncMessage = cloudSyncMessage,
                                    onGoogleSignIn = onGoogleSignIn,
                                    onGoogleSignOut = onGoogleSignOut,
                                    onSyncCloudNow = onSyncCloudNow,
                                    onSelectAvatar = onSelectAvatar,
                                    onResetStats = onResetStats
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showJoinDialog) {
        JoinChallengeDialog(
            joinInput = joinInput,
            joinError = joinError,
            onJoinInputChanged = onJoinInputChanged,
            onSubmit = onSubmitJoinInput,
            onDismiss = onDismissJoinDialog
        )
    }
}

@Composable
private fun HomeStartDestination(
    playerName: String,
    nameError: String?,
    selectedPack: VibePack,
    selectedCustomPack: CustomPackData?,
    timedModeEnabled: Boolean,
    stats: PlayerStatsSnapshot,
    weeklyCountdown: WeeklyCountdown,
    onNameChanged: (String) -> Unit,
    onSelectAvatar: (VibeAvatar) -> Unit,
    onBrowsePacks: () -> Unit,
    onPickRandomPack: () -> Unit,
    onToggleTimedMode: () -> Unit,
    onOpenWeekly: () -> Unit,
    onOpenSquad: () -> Unit,
    onOpenCustomPackBuilder: () -> Unit,
    onStartChallenge: () -> Unit,
    onOpenJoinDialog: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val rank = VibeRankCalculator.forPoints(stats.points)
    val heroRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_vibe_hero)
            .crossfade(false)
            .build()
    }
    val logoRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_launcher_art)
            .crossfade(false)
            .build()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Vivid Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(MidnightDeep)
        ) {
            AsyncImage(
                model = heroRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MidnightDeep.copy(alpha = 0.42f),
                                MidnightBase.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MidnightDeep,
                        tonalElevation = 4.dp,
                        modifier = Modifier
                            .size(62.dp)
                            .testTag("welcome_logo")
                    ) {
                        AsyncImage(
                            model = logoRequest,
                            contentDescription = "شعار تطبيق تطابق الأجواء",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = VioletPrimary.copy(alpha = 0.35f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MintBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "${rank.emoji} ${rank.titleAr} • 🔥 ${stats.dailyStreak} يوم",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextLight
                                )
                            }
                        }

                        Text(
                            text = stringResource(id = R.string.app_name),
                            style = MaterialTheme.typography.displayMedium,
                            color = TextLight,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Text(
                    text = stringResource(id = R.string.hero_hook),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMutedLight
                )
            }
        }

        // Porcelain Quick Setup Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PorcelainCard,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Avatar Picker Strip
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اختر شخصيتك الرمزية",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkDark
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VibeAvatar.entries.forEach { avatar ->
                            val selected = avatar.id == stats.selectedAvatarId
                            Surface(
                                shape = CircleShape,
                                color = if (selected) VioletPrimary else PorcelainMuted,
                                border = if (selected) BorderStroke(2.dp, MintBright) else null,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .clickable { onSelectAvatar(avatar) }
                                    .testTag("avatar_chip_${avatar.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = avatar.emoji,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            }
                        }
                    }
                }

                // Name Input
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(id = R.string.enter_name_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = playerName,
                        onValueChange = onNameChanged,
                        singleLine = true,
                        isError = nameError != null,
                        placeholder = {
                            Text(
                                text = stringResource(id = R.string.enter_name_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted.copy(alpha = 0.75f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = VioletPrimary
                            )
                        },
                        trailingIcon = {
                            if (playerName.isNotEmpty()) {
                                IconButton(onClick = { onNameChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "مسح الاسم",
                                        tint = InkMuted
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VioletPrimary,
                            unfocusedBorderColor = PorcelainBorder,
                            errorBorderColor = CoralPop,
                            focusedTextColor = InkDark,
                            unfocusedTextColor = InkDark,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("name_input")
                    )

                    if (nameError != null) {
                        Text(
                            text = nameError,
                            style = MaterialTheme.typography.labelMedium,
                            color = CoralPop
                        )
                    }
                }

                // Active Selected Pack Preview + Randomizer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VioletSoft,
                        border = BorderStroke(1.2.dp, VioletPrimary.copy(alpha = 0.5f)),
                        onClick = {
                            focusManager.clearFocus()
                            onBrowsePacks()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("selected_pack_shortcut")
                    ) {
                        val displayEmoji = if (selectedPack == VibePack.CUSTOM && selectedCustomPack != null) {
                            selectedCustomPack.emoji
                        } else {
                            selectedPack.emoji
                        }
                        val displayTitle = if (selectedPack == VibePack.CUSTOM && selectedCustomPack != null) {
                            selectedCustomPack.title
                        } else {
                            selectedPack.titleAr
                        }
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = displayEmoji,
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkDark,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "اضغط لتغيير الباقة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VioletPrimary
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "تغيير الباقة",
                                tint = VioletPrimary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CoralPop.copy(alpha = 0.14f),
                        border = BorderStroke(1.2.dp, CoralPop.copy(alpha = 0.5f)),
                        onClick = {
                            focusManager.clearFocus()
                            onPickRandomPack()
                        },
                        modifier = Modifier
                            .size(width = 62.dp, height = 66.dp)
                            .testTag("random_pack_button")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Casino,
                                contentDescription = "اختيار عشوائي",
                                tint = CoralPop,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "عشوائي",
                                style = MaterialTheme.typography.labelMedium,
                                color = CoralPop,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 5-Second Blitz Timer Mode Toggle
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (timedModeEnabled) CoralPop.copy(alpha = 0.12f) else PorcelainMuted,
                    border = BorderStroke(
                        1.dp,
                        if (timedModeEnabled) CoralPop.copy(alpha = 0.6f) else PorcelainBorder
                    ),
                    onClick = onToggleTimedMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_timed_mode_toggle")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = if (timedModeEnabled) CoralPop else VioletPrimary
                            )
                            Column {
                                Text(
                                    text = "وضع السرعة (5 ثوانٍ للسؤال ⚡)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkDark,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "+30 نقطة إضافية + شارة سريع البديهة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted
                                )
                            }
                        }
                        Switch(
                            checked = timedModeEnabled,
                            onCheckedChange = { onToggleTimedMode() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = TextLight,
                                checkedTrackColor = CoralPop
                            )
                        )
                    }
                }

                VibePrimaryButton(
                    text = stringResource(id = R.string.start_challenge_cta),
                    icon = Icons.Rounded.Bolt,
                    onClick = {
                        focusManager.clearFocus()
                        onStartChallenge()
                    },
                    modifier = Modifier.testTag("start_challenge_button")
                )
            }
        }

        // Squad Challenge & Custom Pack Builder Shortcuts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, MintBright.copy(alpha = 0.6f)),
                onClick = onOpenSquad,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_squad_shortcut")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = MintBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "تحدي الشلة",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextLight,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "لوحة جماعية 👥",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedLight
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, VioletBright.copy(alpha = 0.6f)),
                onClick = onOpenCustomPackBuilder,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_custom_pack_shortcut")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = VioletBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "صمم باقتك",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextLight,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "أسئلة خاصة ✍️",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedLight
                        )
                    }
                }
            }
        }

        // Quick shortcut pill to Weekly Challenge Tab
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MidnightSurface,
            border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.7f)),
            onClick = onOpenWeekly,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_weekly_shortcut")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = SolarGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "تحدي الأسبوع (+120 نقطة)",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextLight
                    )
                }
                Text(
                    text = weeklyCountdown.formattedRemainingAr,
                    style = MaterialTheme.typography.labelMedium,
                    color = MintBright
                )
            }
        }

        VibeSecondaryButton(
            text = stringResource(id = R.string.join_challenge_cta),
            icon = Icons.Rounded.Link,
            onClick = onOpenJoinDialog,
            modifier = Modifier.testTag("open_join_dialog_button")
        )

        Text(
            text = "${stringResource(id = R.string.developer_credit)}  •  ${stringResource(id = R.string.copyright_notice)}",
            style = MaterialTheme.typography.labelMedium,
            color = TextMutedLight.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 8.dp)
        )
    }
}

@Composable
private fun VibeBottomNavBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = MidnightDeep,
        contentColor = TextLight,
        windowInsets = WindowInsets.navigationBars
    ) {
        MainTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.titleAr
                    )
                },
                label = {
                    Text(
                        text = tab.titleAr,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MidnightDeep,
                    selectedTextColor = MintBright,
                    indicatorColor = MintBright,
                    unselectedIconColor = TextMutedLight,
                    unselectedTextColor = TextMutedLight
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun VibeSideNavRail(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationRail(
        containerColor = MidnightDeep,
        contentColor = TextLight,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        MainTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.titleAr
                    )
                },
                label = {
                    Text(
                        text = tab.titleAr,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MidnightDeep,
                    selectedTextColor = MintBright,
                    indicatorColor = MintBright,
                    unselectedIconColor = TextMutedLight,
                    unselectedTextColor = TextMutedLight
                ),
                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}")
            )
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    MainTab.PACKS -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
    MainTab.WEEKLY -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
    MainTab.BADGES -> if (selected) Icons.Rounded.Stars else Icons.Outlined.Stars
}
