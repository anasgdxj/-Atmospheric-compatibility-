package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ChallengeCodec
import com.example.model.SquadRoom
import com.example.model.VibeAvatar
import com.example.ui.components.QrCodeCard
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeScreenScaffold
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.theme.CoralPop
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintBright
import com.example.ui.theme.PorcelainBorder
import com.example.ui.theme.PorcelainCard
import com.example.ui.theme.PorcelainMuted
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletSoft
import com.google.firebase.auth.FirebaseUser

@Composable
fun SquadScreen(
    currentUser: FirebaseUser?,
    isSigningIn: Boolean,
    authError: String?,
    squadRooms: List<SquadRoom>,
    activeRoom: SquadRoom?,
    isSquadLoading: Boolean,
    squadError: String?,
    onGoogleSignIn: () -> Unit,
    onJoinRoomByCode: (String) -> Unit,
    onSelectRoom: (SquadRoom) -> Unit,
    onPlayRoom: (SquadRoom) -> Unit,
    onCopyInvite: (String) -> Unit,
    onShareInvite: (SquadRoom, String) -> Unit,
    onStartNewQuizForSquad: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    VibeScreenScaffold {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(MidnightSurface)
                            .testTag("squad_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "رجوع",
                            tint = TextLight
                        )
                    }
                    Column {
                        Text(
                            text = "تحدي الشلة الجماعي 👥",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextLight
                        )
                        Text(
                            text = "غرفة واحدة تجمع حتى 12 صديق في لوحة ترتيب حية",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMutedLight
                        )
                    }
                }
            }

            if (currentUser == null) {
                SquadAuthGateCard(
                    isSigningIn = isSigningIn,
                    authError = authError,
                    onGoogleSignIn = onGoogleSignIn
                )
            } else {
                key(currentUser.uid) {
                    SquadAuthenticatedContent(
                        uid = currentUser.uid,
                        squadRooms = squadRooms,
                        activeRoom = activeRoom,
                        isSquadLoading = isSquadLoading,
                        squadError = squadError,
                        onJoinRoomByCode = onJoinRoomByCode,
                        onSelectRoom = onSelectRoom,
                        onPlayRoom = onPlayRoom,
                        onCopyInvite = onCopyInvite,
                        onShareInvite = onShareInvite,
                        onStartNewQuizForSquad = onStartNewQuizForSquad
                    )
                }
            }
        }
    }
}

@Composable
private fun SquadAuthGateCard(
    isSigningIn: Boolean,
    authError: String?,
    onGoogleSignIn: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = PorcelainCard,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(VioletSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = null,
                    tint = VioletPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }

            Text(
                text = "سجّل بحساب Google لفتح غرف الشلة",
                style = MaterialTheme.typography.headlineSmall,
                color = InkDark,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "تُحفظ غرف الشلة ولوحة الترتيب المباشرة ومزامنة باقاتك الخاصة بأمان عبر حساب Google.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )

            if (authError != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CoralPop.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, CoralPop),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = authError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoralPop,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            VibePrimaryButton(
                text = if (isSigningIn) "جاري تسجيل الدخول..." else "تسجيل الدخول عبر Google",
                icon = Icons.AutoMirrored.Rounded.Login,
                enabled = !isSigningIn,
                onClick = onGoogleSignIn,
                modifier = Modifier.testTag("squad_google_signin_button")
            )
        }
    }
}

@Composable
private fun SquadAuthenticatedContent(
    uid: String,
    squadRooms: List<SquadRoom>,
    activeRoom: SquadRoom?,
    isSquadLoading: Boolean,
    squadError: String?,
    onJoinRoomByCode: (String) -> Unit,
    onSelectRoom: (SquadRoom) -> Unit,
    onPlayRoom: (SquadRoom) -> Unit,
    onCopyInvite: (String) -> Unit,
    onShareInvite: (SquadRoom, String) -> Unit,
    onStartNewQuizForSquad: () -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    var showQr by remember { mutableStateOf(false) }

    // Join Room by Code Card
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PorcelainCard,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "انضم إلى غرفة شلة",
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it },
                    singleLine = true,
                    placeholder = { Text("كود الغرفة مثل SQ123456") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VioletPrimary,
                        unfocusedBorderColor = PorcelainBorder,
                        focusedTextColor = InkDark,
                        unfocusedTextColor = InkDark,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("squad_join_code_input")
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VioletPrimary,
                    onClick = { onJoinRoomByCode(codeInput) },
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("squad_join_code_button")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSquadLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = TextLight,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "دخول",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextLight
                            )
                        }
                    }
                }
            }

            if (squadError != null) {
                Text(
                    text = squadError,
                    style = MaterialTheme.typography.labelMedium,
                    color = CoralPop
                )
            }
        }
    }

    // Active Squad Room Card
    if (activeRoom != null) {
        val inviteUrl = ChallengeCodec.buildSquadShareUrl(activeRoom.id)
        val hasJoined = uid in activeRoom.memberUids

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MidnightSurface,
            border = BorderStroke(1.5.dp, SolarGold.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeRoom.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextLight,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "المضيف: ${activeRoom.hostName} • ${activeRoom.packTitle}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMutedLight
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = GoldSoft
                    ) {
                        Text(
                            text = "كود: ${activeRoom.id}",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VibeSecondaryButton(
                        text = "نسخ الدعوة",
                        icon = Icons.Rounded.ContentCopy,
                        onClick = { onCopyInvite(inviteUrl) },
                        modifier = Modifier.weight(1f)
                    )
                    VibeSecondaryButton(
                        text = "مشاركة",
                        icon = Icons.Rounded.Share,
                        onClick = { onShareInvite(activeRoom, inviteUrl) },
                        borderColor = MintBright.copy(alpha = 0.7f),
                        contentColor = MintBright,
                        modifier = Modifier.weight(1f)
                    )
                }

                VibeSecondaryButton(
                    text = if (showQr) "إخفاء باركود QR" else "عرض QR للغرفة",
                    icon = Icons.Rounded.QrCode2,
                    onClick = { showQr = !showQr },
                    modifier = Modifier.testTag("squad_toggle_qr_button")
                )

                if (showQr) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        QrCodeCard(
                            content = inviteUrl,
                            caption = "امسح الكود للانضمام لغرفة «${activeRoom.title}»"
                        )
                    }
                }

                if (!hasJoined) {
                    VibePrimaryButton(
                        text = "أجب وادخل لوحة الترتيب الآن 🎯",
                        icon = Icons.Rounded.Bolt,
                        onClick = { onPlayRoom(activeRoom) },
                        containerColor = MintAccent,
                        contentColor = MidnightDeep,
                        modifier = Modifier.testTag("squad_play_room_button")
                    )
                }

                // Live Leaderboard
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightDeep,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Leaderboard,
                                contentDescription = null,
                                tint = SolarGold
                            )
                            Text(
                                text = "لوحة ترتيب الشلة (${activeRoom.scoreboard.size}/12)",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextLight,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (activeRoom.scoreboard.isEmpty()) {
                            Text(
                                text = "لم يشارك أحد بعد — شارك الكود أو QR مع شلتك!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMutedLight
                            )
                        } else {
                            activeRoom.scoreboard.forEachIndexed { idx, entry ->
                                val medal = when (idx) {
                                    0 -> "🥇"
                                    1 -> "🥈"
                                    2 -> "🥉"
                                    else -> "${idx + 1}."
                                }
                                val avatar = VibeAvatar.fromId(entry.avatarId)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MidnightSurface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(text = medal, style = MaterialTheme.typography.titleMedium)
                                            Text(text = avatar.emoji, style = MaterialTheme.typography.titleMedium)
                                            Column {
                                                Text(
                                                    text = entry.name,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = TextLight,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${entry.matchesCount}/10 • ${entry.chemistryTitle}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = TextMutedLight
                                                )
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(99.dp),
                                            color = if (entry.percentage >= 75) MintAccent else VioletPrimary
                                        ) {
                                            Text(
                                                text = "${entry.percentage}%",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (entry.percentage >= 75) MidnightDeep else TextLight,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // List of User's Squad Rooms
    if (squadRooms.isNotEmpty()) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = PorcelainCard,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "غرفك النشطة (${squadRooms.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkDark,
                    fontWeight = FontWeight.Bold
                )
                squadRooms.forEach { room ->
                    val selected = activeRoom?.id == room.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) VioletSoft else PorcelainMuted,
                        border = if (selected) BorderStroke(1.5.dp, VioletPrimary) else null,
                        onClick = { onSelectRoom(room) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = room.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkDark,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${room.packTitle} • ${room.participantCount} مشارك",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkMuted
                                )
                            }
                            Text(
                                text = room.id,
                                style = MaterialTheme.typography.labelMedium,
                                color = VioletPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    VibePrimaryButton(
        text = "أنشئ تحدياً جديداً ثم حوّله لغرفة شلة 🚀",
        icon = Icons.Rounded.Bolt,
        onClick = onStartNewQuizForSquad,
        modifier = Modifier.testTag("squad_create_flow_button")
    )
}
