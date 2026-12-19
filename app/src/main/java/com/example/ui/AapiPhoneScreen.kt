package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.CuteYesButton
import com.example.ui.components.DreamyBackground
import com.example.ui.state.AapiPhoneViewModel
import com.example.ui.state.YesChoice
import com.example.ui.theme.BlushFrameBg
import com.example.ui.theme.DeepBerryInk
import com.example.ui.theme.FrostedBorderWhite
import com.example.ui.theme.FrostedPearlSurface
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.MutedViolet
import com.example.ui.theme.OrchidButtonEnd
import com.example.ui.theme.OrchidButtonStart
import com.example.ui.theme.RoseButtonEnd
import com.example.ui.theme.RoseButtonStart
import com.example.ui.theme.SoftBadgePink
import com.example.ui.theme.SoftBadgePurple
import com.example.ui.theme.SoftPlumBody
import com.example.ui.theme.SparkleGold
import com.example.ui.theme.SuccessBerry
import kotlinx.coroutines.delay

@Composable
fun AapiPhoneScreen(
    viewModel: AapiPhoneViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    // Smoothly return from celebration back to request on system back press
    BackHandler(enabled = uiState.isCelebrating) {
        viewModel.onReset()
    }

    // Staggered entrance visibility flags
    var showBadge by remember { mutableStateOf(false) }
    var showCharacter by remember { mutableStateOf(false) }
    var showHeading by remember { mutableStateOf(false) }
    var showSubtitle by remember { mutableStateOf(false) }
    var showButtons by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(60)
        showBadge = true
        delay(90)
        showCharacter = true
        delay(100)
        showHeading = true
        delay(100)
        showSubtitle = true
        delay(100)
        showButtons = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Animated dreamy pink & purple gradient with floating hearts & sparkles
        DreamyBackground(isCelebrating = uiState.isCelebrating)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center,
        ) {
            val isWideScreen = maxWidth >= 600.dp
            val characterSize: Dp = when {
                maxHeight < 640.dp -> 170.dp
                isWideScreen -> 230.dp
                else -> 215.dp
            }
            val cardHorizontalPadding = if (isWideScreen) 32.dp else 18.dp
            val cardInnerPadding = if (isWideScreen) 30.dp else 22.dp

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = cardHorizontalPadding, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // Luminous frosted-pearl glass card
                Box(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .shadow(
                            elevation = 24.dp,
                            shape = RoundedCornerShape(36.dp),
                            ambientColor = OrchidButtonStart.copy(alpha = 0.35f),
                            spotColor = RoseButtonStart.copy(alpha = 0.32f),
                        )
                        .clip(RoundedCornerShape(36.dp))
                        .background(FrostedPearlSurface)
                        .border(
                            width = 2.dp,
                            color = FrostedBorderWhite,
                            shape = RoundedCornerShape(36.dp),
                        )
                        .padding(horizontal = cardInnerPadding, vertical = 24.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Top playful badge
                        AnimatedVisibility(
                            visible = showBadge,
                            enter = fadeIn() + scaleIn(
                                initialScale = 0.7f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            ),
                        ) {
                            StatusBadge(isCelebrating = uiState.isCelebrating)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Cute animated crying / celebrating character portrait
                        AnimatedVisibility(
                            visible = showCharacter,
                            enter = fadeIn(tween(380)) + scaleIn(
                                initialScale = 0.65f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessLow,
                                ),
                            ),
                        ) {
                            CharacterShowcase(
                                isCelebrating = uiState.isCelebrating,
                                pokeCount = uiState.characterPokeCount,
                                size = characterSize,
                                onTap = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.onCharacterTapped()
                                },
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Switch smoothly between Request view and Celebration view
                        AnimatedContent(
                            targetState = uiState.isCelebrating,
                            transitionSpec = {
                                (fadeIn(tween(320)) + scaleIn(
                                    initialScale = 0.86f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                )) togetherWith (fadeOut(tween(180)) + scaleOut(targetScale = 0.92f))
                            },
                            label = "card_content_switch",
                        ) { celebrating ->
                            if (!celebrating) {
                                RequestContent(
                                    showHeading = showHeading,
                                    showSubtitle = showSubtitle,
                                    showButtons = showButtons,
                                    onYesClick = viewModel::onYesClicked,
                                )
                            } else {
                                CelebrationContent(
                                    onReplayConfetti = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.onReplayConfetti()
                                    },
                                    onReset = viewModel::onReset,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Full-screen confetti, stars & hearts explosion overlay
        ConfettiOverlay(
            burstId = uiState.confettiBurstId,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun StatusBadge(isCelebrating: Boolean) {
    val bgColor = if (isCelebrating) SoftBadgePurple else SoftBadgePink
    val textColor = if (isCelebrating) OrchidButtonStart else SuccessBerry
    val icon = if (isCelebrating) Icons.Rounded.Celebration else Icons.Rounded.AutoAwesome
    val label = stringResource(
        if (isCelebrating) R.string.celebration_badge else R.string.ask_badge
    )

    Surface(
        shape = CircleShape,
        color = bgColor,
        tonalElevation = 0.dp,
        modifier = Modifier
            .border(
                width = 1.dp,
                color = textColor.copy(alpha = 0.2f),
                shape = CircleShape,
            )
            .testTag("status_badge"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
            )
        }
    }
}

@Composable
private fun CharacterShowcase(
    isCelebrating: Boolean,
    pokeCount: Int,
    size: Dp,
    onTap: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "character_motion")
    val bobOffset by infiniteTransition.animateFloat(
        initialValue = if (isCelebrating) -10f else -5f,
        targetValue = if (isCelebrating) 10f else 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isCelebrating) 520 else 1550,
                easing = EaseInOutSine,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bob_offset",
    )
    val tiltDegrees by infiniteTransition.animateFloat(
        initialValue = if (isCelebrating) -4f else -2.2f,
        targetValue = if (isCelebrating) 4f else 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isCelebrating) 640 else 1900,
                easing = EaseInOutSine,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tilt_degrees",
    )

    // Extra cute squish jump on tap
    var isSquished by remember { mutableStateOf(false) }
    LaunchedEffect(pokeCount) {
        if (pokeCount > 0) {
            isSquished = true
            delay(140)
            isSquished = false
        }
    }
    val tapScale by animateFloatAsState(
        targetValue = if (isSquished) 1.1f else 1f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = 420f),
        label = "tap_scale",
    )

    val ringColors = if (isCelebrating) {
        listOf(SparkleGold, RoseButtonStart, OrchidButtonStart)
    } else {
        listOf(RoseButtonEnd, OrchidButtonEnd, RoseButtonStart)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size + 18.dp)
            .graphicsLayer {
                translationY = bobOffset
                rotationZ = tiltDegrees
                scaleX = tapScale
                scaleY = tapScale
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap,
            )
            .testTag("character_image"),
    ) {
        // Outer glowing candy halo ring
        Box(
            modifier = Modifier
                .size(size + 14.dp)
                .clip(CircleShape)
                .background(Brush.sweepGradient(colors = ringColors))
                .padding(5.dp)
                .clip(CircleShape)
                .background(BlushFrameBg),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = isCelebrating,
                transitionSpec = {
                    (fadeIn(tween(300)) + scaleIn(
                        initialScale = 0.72f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                    )) togetherWith (fadeOut(tween(180)) + scaleOut(targetScale = 0.75f))
                },
                label = "character_art_transition",
            ) { celebrating ->
                if (!celebrating) {
                    Image(
                        painter = painterResource(id = R.drawable.img_crying_phone_1797687984052),
                        contentDescription = stringResource(R.string.cd_crying_character),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(size)
                            .clip(CircleShape),
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_happy_celebrate_1797687985091),
                        contentDescription = stringResource(R.string.cd_happy_character),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(size)
                            .clip(CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun RequestContent(
    showHeading: Boolean,
    showSubtitle: Boolean,
    showButtons: Boolean,
    onYesClick: (YesChoice) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Main animated heading
        AnimatedVisibility(
            visible = showHeading,
            enter = fadeIn(tween(360)) + slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            ),
        ) {
            Text(
                text = stringResource(R.string.main_heading),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 31.sp,
                    lineHeight = 37.sp,
                ),
                color = DeepBerryInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("main_heading"),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Cute funny subtitle
        AnimatedVisibility(
            visible = showSubtitle,
            enter = fadeIn(tween(360)) + slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = tween(360),
            ),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.main_subtitle),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = SoftPlumBody,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .testTag("main_subtitle"),
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Playful old-phone status chip
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftBadgePink.copy(alpha = 0.72f),
                    tonalElevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryAlert,
                            contentDescription = null,
                            tint = HeartCrimson,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.fun_phone_status),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = DeepBerryInk.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // EXACTLY TWO YES BUTTONS SIDE BY SIDE (NO "No" button!)
        AnimatedVisibility(
            visible = showButtons,
            enter = fadeIn(tween(320)) + scaleIn(
                initialScale = 0.82f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CuteYesButton(
                    text = stringResource(R.string.button_yes_1),
                    gradientColors = listOf(RoseButtonStart, RoseButtonEnd),
                    shadowColor = RoseButtonStart.copy(alpha = 0.45f),
                    testTag = "yes_button_1",
                    pulsePhaseOffset = 0f,
                    onClick = { onYesClick(YesChoice.FIRST_YES) },
                    modifier = Modifier.weight(1f),
                )
                CuteYesButton(
                    text = stringResource(R.string.button_yes_2),
                    gradientColors = listOf(OrchidButtonStart, OrchidButtonEnd),
                    shadowColor = OrchidButtonStart.copy(alpha = 0.45f),
                    testTag = "yes_button_2",
                    pulsePhaseOffset = 0.55f,
                    onClick = { onYesClick(YesChoice.SECOND_YES) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CelebrationContent(
    onReplayConfetti: () -> Unit,
    onReset: () -> Unit,
) {
    val heartPulseTransition = rememberInfiniteTransition(label = "celebration_heart")
    val heartScale by heartPulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "heart_scale",
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.celebration_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 25.sp,
                lineHeight = 32.sp,
            ),
            color = SuccessBerry,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("celebration_title"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = stringResource(R.string.cd_heart_icon),
                tint = HeartCrimson,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = heartScale
                        scaleY = heartScale
                    },
            )
            Text(
                text = stringResource(R.string.celebration_subtitle),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                ),
                color = DeepBerryInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("celebration_subtitle"),
            )
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = OrchidButtonStart,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = heartScale
                        scaleY = heartScale
                    },
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SoftBadgePurple.copy(alpha = 0.85f),
            tonalElevation = 0.dp,
        ) {
            Text(
                text = stringResource(R.string.celebration_footer),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                ),
                color = OrchidButtonStart,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Replay confetti & hearts button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalButton(
                onClick = onReplayConfetti,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = RoseButtonStart,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("replay_confetti_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Celebration,
                    contentDescription = stringResource(R.string.cd_sound_icon),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.replay_confetti),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                )
            }

            TextButton(
                onClick = onReset,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("reset_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = null,
                    tint = MutedViolet,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = stringResource(R.string.reset_button),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                    color = MutedViolet,
                )
            }
        }
    }
}
