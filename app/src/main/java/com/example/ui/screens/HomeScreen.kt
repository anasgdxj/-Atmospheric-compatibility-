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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerStatsSnapshot
import com.example.model.VibePack
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.components.VibeTopBar
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.CoralContrast
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.theme.ForestDark
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.TextMutedOnDark
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmOffWhite
import com.example.util.WeeklyCountdown
import com.example.util.rememberReducedMotion
import com.example.viewmodel.MainTab

@Composable
fun HomeScreen(
    activeTab: MainTab,
    playerName: String,
    nameError: String?,
    selectedPack: VibePack,
    stats: PlayerStatsSnapshot,
    weeklyCountdown: WeeklyCountdown,
    showJoinDialog: Boolean,
    joinInput: String,
    joinError: String?,
    onSelectTab: (MainTab) -> Unit,
    onNameChanged: (String) -> Unit,
    onSelectPack: (VibePack) -> Unit,
    onStartChallenge: () -> Unit,
    onStartWeeklyChallenge: () -> Unit,
    onToggleMute: () -> Unit,
    onResetStats: () -> Unit,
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
                    colors = listOf(ForestDeep, ForestDark, Color(0xFF102A24))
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
                            onToggleMute = onToggleMute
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
                                    weeklyCountdown = weeklyCountdown,
                                    onNameChanged = onNameChanged,
                                    onBrowsePacks = { onSelectTab(MainTab.PACKS) },
                                    onOpenWeekly = { onSelectTab(MainTab.WEEKLY) },
                                    onStartChallenge = onStartChallenge,
                                    onOpenJoinDialog = onOpenJoinDialog
                                )

                                MainTab.PACKS -> PacksDestination(
                                    selectedPack = selectedPack,
                                    playerName = playerName,
                                    onSelectPack = onSelectPack,
                                    onStartWithPack = onStartChallenge
                                )

                                MainTab.WEEKLY -> WeeklyDestination(
                                    stats = stats,
                                    weeklyCountdown = weeklyCountdown,
                                    onStartWeeklyChallenge = onStartWeeklyChallenge
                                )

                                MainTab.BADGES -> BadgesDestination(
                                    stats = stats,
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
        AlertDialog(
            onDismissRequest = onDismissJoinDialog,
            containerColor = WarmOffWhite,
            titleContentColor = InkPrimary,
            textContentColor = InkSecondary,
            title = {
                Text(
                    text = "افتح رابط أو كود التحدي",
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "الصق رابط التحدي أو الكود الذي وصلك من صديقك أو شريكك لتبدأ المقارنة فوراً.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = joinInput,
                        onValueChange = onJoinInputChanged,
                        isError = joinError != null,
                        placeholder = {
                            Text("https://vibematch.app/c?d=... أو VM1-...")
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldVibrant,
                            unfocusedBorderColor = WarmBorder,
                            errorBorderColor = CoralContrast,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("join_code_input")
                    )
                    if (joinError != null) {
                        Text(
                            text = joinError,
                            style = MaterialTheme.typography.labelMedium,
                            color = CoralContrast,
                            textAlign = TextAlign.Start
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onSubmitJoinInput,
                    modifier = Modifier.testTag("submit_join_code_button")
                ) {
                    Text(
                        text = "فتح التحدي",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldVibrant
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissJoinDialog) {
                    Text(
                        text = "إلغاء",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkSecondary
                    )
                }
            }
        )
    }
}

@Composable
private fun HomeStartDestination(
    playerName: String,
    nameError: String?,
    selectedPack: VibePack,
    weeklyCountdown: WeeklyCountdown,
    onNameChanged: (String) -> Unit,
    onBrowsePacks: () -> Unit,
    onOpenWeekly: () -> Unit,
    onStartChallenge: () -> Unit,
    onOpenJoinDialog: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Concise Welcome Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(ForestDeep)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_vibe_hero),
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
                                ForestDeep.copy(alpha = 0.58f),
                                ForestDark.copy(alpha = 0.92f)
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
                        color = ForestDeep,
                        tonalElevation = 4.dp,
                        modifier = Modifier
                            .size(64.dp)
                            .testTag("welcome_logo")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_launcher_art),
                            contentDescription = "شعار تطبيق تطابق الأجواء",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = EmeraldVibrant.copy(alpha = 0.35f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Vibe Match • نفس الموجة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextOnDark
                                )
                            }
                        }

                        Text(
                            text = stringResource(id = R.string.app_name),
                            style = MaterialTheme.typography.displayMedium,
                            color = TextOnDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Text(
                    text = stringResource(id = R.string.hero_hook),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMutedOnDark
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WelcomeHighlightChip(text = "⏱️ 60 ثانية", modifier = Modifier.weight(1f))
                    WelcomeHighlightChip(text = "🎯 10 أسئلة", modifier = Modifier.weight(1f))
                    WelcomeHighlightChip(text = "🖼️ بطاقة PNG", modifier = Modifier.weight(1f))
                }
            }
        }

        // Focused Quick Setup Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = WarmOffWhite,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(id = R.string.enter_name_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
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
                                color = InkSecondary.copy(alpha = 0.7f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = EmeraldVibrant
                            )
                        },
                        trailingIcon = {
                            if (playerName.isNotEmpty()) {
                                IconButton(onClick = { onNameChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "مسح الاسم",
                                        tint = InkSecondary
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
                            focusedBorderColor = EmeraldVibrant,
                            unfocusedBorderColor = WarmBorder,
                            errorBorderColor = CoralContrast,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary,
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
                            color = CoralContrast
                        )
                    }
                }

                // Active Selected Pack Preview with quick jump to Packs Tab
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldSoft.copy(alpha = 0.55f),
                    border = BorderStroke(1.2.dp, EmeraldVibrant.copy(alpha = 0.65f)),
                    onClick = {
                        focusManager.clearFocus()
                        onBrowsePacks()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("selected_pack_shortcut")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = selectedPack.emoji,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الباقة المختارة: ${selectedPack.titleAr}",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "اضغط لتبديل الباقة من أصل ${VibePack.standardPacks.size} حزم",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldVibrant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "تغيير الباقة",
                            tint = EmeraldVibrant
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

        // Quick shortcut pill to Weekly Challenge Tab
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ForestElevated,
            border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.65f)),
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
                        tint = AmberHighlight,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "تحدي الأسبوع (+120 نقطة)",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextOnDark
                    )
                }
                Text(
                    text = weeklyCountdown.formattedRemainingAr,
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldBright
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
            style = MaterialTheme.typography.labelSmall,
            color = TextMutedOnDark,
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
        containerColor = ForestDeep,
        contentColor = TextOnDark,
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
                    selectedIconColor = ForestDeep,
                    selectedTextColor = EmeraldBright,
                    indicatorColor = EmeraldBright,
                    unselectedIconColor = TextMutedOnDark,
                    unselectedTextColor = TextMutedOnDark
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
        containerColor = ForestDeep,
        contentColor = TextOnDark,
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
                    selectedIconColor = ForestDeep,
                    selectedTextColor = EmeraldBright,
                    indicatorColor = EmeraldBright,
                    unselectedIconColor = TextMutedOnDark,
                    unselectedTextColor = TextMutedOnDark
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

@Composable
private fun WelcomeHighlightChip(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ForestElevated.copy(alpha = 0.85f),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = TextOnDark,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp)
        )
    }
}
