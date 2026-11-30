package com.example.musicplayer.presentation.main.component

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.musicplayer.R
import com.example.musicplayer.domain.model.DownloadProgress
import com.example.musicplayer.domain.model.Lyrics
import com.example.musicplayer.domain.model.PlaybackOrigin
import com.example.musicplayer.domain.model.Track
import com.example.musicplayer.presentation.main.util.formatDuration
import com.example.musicplayer.presentation.main.util.increaseSaturation
import com.example.musicplayer.presentation.player.state.PlayerUiState
import com.example.musicplayer.ui.theme.DeepBlack
import com.example.musicplayer.ui.theme.Gray
import com.example.musicplayer.ui.theme.SpotifyGreen
import com.example.musicplayer.ui.theme.White
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.flow.drop


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackView(
    track: Track,
    onCancelClick: () -> Unit,
    onPauseClick: () -> Unit,
    onHeartClick: () -> Unit,
    onLoadClick: () -> Unit,
    playerState: PlayerUiState,
    onBitmapLoaded: (Bitmap) -> Unit,
    isPlaying: Boolean,
    onSkipToPrevious: () -> Unit,
    onSkipToNext: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    playNext: (Track) -> Unit,
    addToPlaylist: (Track) -> Unit,
    setSleepTimer: (Int) -> Unit,
    endAtTrackEnd: () -> Unit,
    isShuffled: Boolean,
    repeatMode: Int,
    upcomingTracks: List<Track>,
    currentQueue: List<Track>,
    onTrackInQueueClick: (Track) -> Unit,
    onMoveTrack: (fromIndex: Int, toIndex: Int) -> Unit,
    removeFromQueue: (Int) -> Unit,
    downloads: Map<String, DownloadProgress>,
    getLyrics: () -> Unit,
    lyrics: Lyrics?,
    isTimerActive: Boolean,
    trackOrigin: PlaybackOrigin,
    onShowMessage: (String) -> Unit,
) {

    LaunchedEffect(track.id) {
        getLyrics()
    }

    LaunchedEffect(lyrics) {
        Log.d("Track View", lyrics.toString())
    }

    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            playerState.bgColor,
            DeepBlack,
        )
    )

    val hatTitle = when (trackOrigin) {
        is PlaybackOrigin.Album -> trackOrigin.albumTitle
        is PlaybackOrigin.Playlist -> trackOrigin.playlistTitle
        is PlaybackOrigin.Mix -> "Mix: ${trackOrigin.genre}"
        PlaybackOrigin.Unknown -> track.title
    }


    val targetIncreasedBgColor = remember(playerState.bgColor) {
        playerState.bgColor.increaseSaturation(
            saturationFactor = 1.4f,
            valueFactor = 1.5f,
            minValue = 0.25f
        )
    }

    val increasedBgColor by animateColorAsState(
        targetValue = targetIncreasedBgColor,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "increasedBgColorAnimation"
    )

    val hazeState = remember { HazeState() }

    var showQueue by remember { mutableStateOf(false) }
    var showTimer by remember { mutableStateOf(false) }
    var isTrackInfoVisible by remember { mutableStateOf(false) }
    var isLyricsVisible by remember { mutableStateOf(false) }


    val trackInfoSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val timerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val lyricsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = false
    )

    val currentIndex = remember(currentQueue, track.id) {
        currentQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
    }

    val latestQueue by rememberUpdatedState(currentQueue)
    val latestTrack by rememberUpdatedState(track)
    val latestOnTrackClick by rememberUpdatedState(onTrackInQueueClick)

    var isProgrammaticScroll by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(
        initialPage = currentIndex,
        pageCount = {
            currentQueue.size
        }
    )

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .drop(1)
            .collect { page ->
                if (isProgrammaticScroll) return@collect

                val queue = latestQueue
                val currentTrack = latestTrack
                if (page in queue.indices) {
                    val pageTrack = queue[page]
                    if (pageTrack.id != currentTrack.id) {
                        latestOnTrackClick(pageTrack)
                    }
                }
            }
    }

    LaunchedEffect(track.id) {
        val targetIndex = latestQueue.indexOfFirst { it.id == track.id }
        val currentPage = pagerState.currentPage

        if (targetIndex in latestQueue.indices && currentPage != targetIndex) {
            isProgrammaticScroll = true
            try {
                if (kotlin.math.abs(targetIndex - currentPage) > 1) {
                    val neighborIndex = if (targetIndex > currentPage) {
                        targetIndex - 1
                    } else {
                        targetIndex + 1
                    }
                    pagerState.scrollToPage(neighborIndex)
                }

                pagerState.animateScrollToPage(
                    page = targetIndex,
                    animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
                )
            } finally {
                isProgrammaticScroll = false
            }
        }
    }

    LaunchedEffect(currentQueue) {
        val targetIndex = currentQueue.indexOfFirst { it.id == latestTrack.id }
        if (targetIndex in currentQueue.indices && pagerState.currentPage != targetIndex) {
            isProgrammaticScroll = true
            try {
                pagerState.scrollToPage(targetIndex)
            } finally {
                isProgrammaticScroll = false
            }
        }
    }


    LaunchedEffect(Unit) {
        sheetState.partialExpand()
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = DeepBlack
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .haze(
                    hazeState
                )
                .background(
                    brush = bgGradient,
                )
                .statusBarsPadding()
                .padding(top = 10.dp)
                .navigationBarsPadding()
        ) {
            PlayerHead(
                onCancelClick = {
                    onCancelClick()
                },
                title = hatTitle,
                onMoreClick = {
                    isTrackInfoVisible = true
                },
            )

            HorizontalPager(
                state = pagerState,
                key = { page -> currentQueue.getOrNull(page)?.id ?: page },
                modifier = Modifier.weight(1f)
            ) { page ->

                val pageTrack = currentQueue.getOrNull(page) ?: return@HorizontalPager
                val isCurrentPage = page == currentIndex

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        TrackImage(
                            url = pageTrack.imageUrl,
                            onBitmapLoaded = { bitmap ->
                                if (isCurrentPage)
                                    onBitmapLoaded(bitmap)
                            },
                        )
                    }

                    AnimatedVisibility(
                        visible = isCurrentPage && lyrics != null,
                        enter = expandVertically(
                            animationSpec = tween(
                                durationMillis = 500,
                                easing = FastOutSlowInEasing
                            )
                        ) + fadeIn(
                            animationSpec = tween(durationMillis = 500)
                        ),
                        exit = shrinkVertically(
                            animationSpec = tween(
                                durationMillis = 250,
                                easing = FastOutSlowInEasing
                            )
                        ) + fadeOut(
                            animationSpec = tween(durationMillis = 200)
                        )
                    ) {

                        val currentLyrics = remember(lyrics) { lyrics }
                        if (currentLyrics != null) {
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 7.dp)
                                    .padding(
                                        horizontal = 24.dp
                                    )
                            ) {
                                LyricsLinesRow(
                                    lyrics = currentLyrics.lines,
                                    currentPosition = playerState.currentPosition,
                                )
                            }
                        }
                    }
                }

            }

            TrackInfoAndHeart(
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                onHeartClick = onHeartClick,
                onLoadClick = onLoadClick,
                titleColor = White,
                bodyColor = White,
                isFavorite = track.isFavorite,
                isLoaded = !track.localAudioPath.isNullOrBlank(),
                downloads = downloads,
            )

            Spacer(modifier = Modifier.height(15.dp))


            PlayerSlider(
                currentPosition = playerState.currentPosition,
                duration = track.duration,
                onSeekFinished = { ms ->
                    onSeekTo(ms)
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            PlayerControl(
                onPauseClick = {
                    onPauseClick()
                },
                isPlaying = isPlaying,
                onSkipToPrevious = onSkipToPrevious,
                onSkipToNext = onSkipToNext,
                onShuffleClick = onShuffleClick,
                onRepeatClick = onRepeatClick,
                isShuffled = isShuffled,
                repeatMode = repeatMode,
                isTimerActive = isTimerActive,
                onTimerClick = {
                    showTimer = true
                },
            )
            Spacer(modifier = Modifier.height(15.dp))
            TrackUtilityBar(
                onQueueClick = {
                    showQueue = true
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            AnimatedVisibility(
                visible = lyrics != null,
                enter = slideInVertically(
                    initialOffsetY = { fullHeight -> fullHeight },
                    animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
                ) + expandVertically(
                    expandFrom = Alignment.Bottom,
                    animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
                ) + fadeIn(
                    animationSpec = tween(durationMillis = 300)
                ),
                exit = slideOutVertically(
                    targetOffsetY = { fullHeight -> fullHeight },
                    animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
                ) + shrinkVertically(
                    shrinkTowards = Alignment.Bottom,
                    animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
                ) + fadeOut(
                    animationSpec = tween(durationMillis = 200)
                )
            ) {
                LyricsButton(
                    onClick = {
                        isLyricsVisible = true
                    },
                    bgColor = increasedBgColor,
                )
            }
        }
        if (showQueue || isTrackInfoVisible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val offset = if (showQueue) {
                            runCatching { sheetState.requireOffset() }.getOrNull() ?: 0f
                        } else {
                            runCatching { trackInfoSheetState.requireOffset() }.getOrNull() ?: 0f
                        }
                        val alphaProgress = if (offset > 0f) {
                            (1f - (offset / 2300f)).coerceIn(0f, 0.7f)
                        } else {
                            0.7f
                        }

                        alpha = alphaProgress
                    }
                    .background(Color.Black) // Делаем глубокое кастомное затемнение
            )
        }

        if (isTrackInfoVisible) {

            ModalBottomSheet(
                onDismissRequest = { isTrackInfoVisible = false },
                sheetState = trackInfoSheetState,
                containerColor = Color.Transparent,
                dragHandle = null, // добавить
                scrimColor = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        bottom = 10.dp
                    )
            ) {

                track.let {
                    TrackInfo(
                        track = track,
                        hazeState = hazeState,
                        playNext = {
                            playNext(
                                track
                            )
                            isTrackInfoVisible = false
                        },
                        addToPlayList = {
                            addToPlaylist(track)
                            isTrackInfoVisible = false
                        },
                        addToFavorites = {
                            isTrackInfoVisible = false
                            onHeartClick()
                        },
                        setTimer = {
                            showTimer = true
                            isTrackInfoVisible = false
                        },
                        onDownloadClick = {
                            onLoadClick()
                            isTrackInfoVisible = false
                        },
                        isTimerActive = isTimerActive,
                        onShowMessage = { message ->
                            onShowMessage(message)
                        }
                    )
                }
            }
        }

        if (isLyricsVisible) {

            ModalBottomSheet(
                onDismissRequest = { isLyricsVisible = false },
                sheetState = lyricsSheetState,
                containerColor = increasedBgColor,
                dragHandle = null, // добавить
                scrimColor = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
            ) {

                lyrics?.let {
                    LyricsFullScreen(
                        lyrics = lyrics.lines,
                        title = track.title,
                        artist = track.artist,
                        currentPosition = playerState.currentPosition,
                        duration = track.duration,
                        onCancelClick = {
                            isLyricsVisible = false
                        },
                        onStartStopClick = {
                            onPauseClick()
                        },
                        onLineClick = { startMs ->
                            onSeekTo(startMs)
                        },
                        bgColor = increasedBgColor,
                        isPlaying = isPlaying,
                        onSeekFinished = { ms ->
                            onSeekTo(ms)
                        },
                    )
                }
            }
        }


    }




    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxSize()
    ) {

        if (showQueue) {
            ModalBottomSheet(
                onDismissRequest = {
                    showQueue = false
                },
                sheetState = sheetState,
                containerColor = Color.Transparent,
                scrimColor = Color.Transparent,
                shape = RoundedCornerShape(40.dp),
                dragHandle = null,
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .navigationBarsPadding()
                    .padding(
                        bottom = 10.dp
                    )
            ) {
                QueueListSheet(
                    currentTrack = playerState.currentTrack,
                    upcomingTracks = upcomingTracks,
                    currentQueue = currentQueue,
                    onTrackClick = { track ->
                        onTrackInQueueClick(track)
                    },
                    isPlaying = isPlaying,
                    onPlayPauseClick = onPauseClick,
                    onMoveTrack = { fromIndex, toIndex ->
                        onMoveTrack(fromIndex, toIndex)
                    },
                    hazeState = hazeState,
                    removeFromQueue = { index ->
                        removeFromQueue(index)
                    },
                    repeatMode = repeatMode,
                    isShuffled = isShuffled,
                    onRepeatClick = onRepeatClick,
                    onShuffleClick = onShuffleClick,
                    onTimerClick = {
                        showTimer = true
                    },
                    isTimerActive = isTimerActive,
                )
            }
        }

        if (showTimer) {
            ModalBottomSheet(
                onDismissRequest = {
                    showTimer = false
                },
                sheetState = timerSheetState,
                containerColor = Color.Transparent,
                scrimColor = Color.Transparent,
                shape = RoundedCornerShape(40.dp),
                dragHandle = null,
                modifier = Modifier
                    .padding(horizontal = 12.dp)
            ) {
                SleepTimerWidget(
                    onTimeClick = { minutes ->
                        setSleepTimer(minutes)
                        showTimer = false
                    },
                    onEndClick = {
                        endAtTrackEnd()
                        showTimer = false
                    },
                    hazeState = hazeState,
                )
            }
        }
    }

}

@Composable
@Preview(showBackground = true)
private fun TopBarPreview() {
    Column(
        verticalArrangement = Arrangement.SpaceAround,
        modifier = Modifier
            .fillMaxSize()
            .background(
                DeepBlack,
            )
    ) {
        PlayerHead(
            onCancelClick = {},
            title = "?",
            onMoreClick = {},
        )
    }
}

@Composable
private fun PlayerHead(
    onCancelClick: () -> Unit,
    title: String,
    onMoreClick: () -> Unit,
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(30.dp)
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_tick_down),
            contentDescription = null,
            tint = White,
            modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    onCancelClick()
                }
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            textAlign = TextAlign.Center,
            text = title,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            color = White,
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(R.drawable.ic_ellipsis),
            contentDescription = null,
            tint = White,
            modifier = Modifier
                .size(27.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    onMoreClick()
                }
        )
    }

}

@Composable
private fun TrackImage(
    url: String,
    onBitmapLoaded: (Bitmap) -> Unit,

    ) {
    Box(
        modifier = Modifier
            .padding(horizontal = 34.dp)
            .fillMaxWidth()
            .aspectRatio(1f)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(url)
                .allowHardware(false)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            onSuccess = { successResult ->
                val bitmap = successResult.result.drawable.toBitmap()
                onBitmapLoaded(bitmap)
            }
        )
    }
}

@Composable
private fun TrackInfoAndHeart(
    trackId: String,
    title: String,
    artist: String,
    onHeartClick: () -> Unit,
    onLoadClick: () -> Unit,
    titleColor: Color,
    bodyColor: Color,
    isFavorite: Boolean,
    isLoaded: Boolean,
    downloads: Map<String, DownloadProgress>,
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 15.dp)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .basicMarquee()
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = artist,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                color = Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(22.dp))
        LoadButtonWithRing(
            isLoaded = isLoaded,
            progress = downloads[trackId],
            onLoadClick = onLoadClick,
        )
        AnimatedContent(
            targetState = isFavorite,
            transitionSpec = {
                val springSpec = spring<Float>(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )

                (fadeIn(animationSpec = tween(220)) +
                        scaleIn(initialScale = 0.5f, animationSpec = springSpec)) togetherWith
                        (fadeOut(animationSpec = tween(220)) +
                                scaleOut(targetScale = 0.5f, animationSpec = tween(220)))
            },
        ) { favoriteState ->
            Icon(
                painter = painterResource(
                    if (favoriteState) R.drawable.ic_tick_circle
                    else R.drawable.ic_circle_plus
                ),
                contentDescription = null,
                tint = if (isFavorite) Color.Unspecified else Gray,
                modifier = Modifier
                    .size(36.dp)
                    .padding(6.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onHeartClick()
                    },
            )
        }
    }
}


@Composable
private fun LoadButtonWithRing(
    isLoaded: Boolean,
    progress: DownloadProgress?,
    onLoadClick: () -> Unit,
) {
    val isDownloading = progress is DownloadProgress.InProgress
    val percent = (progress as? DownloadProgress.InProgress)?.percent ?: -1

    val animatedProgress by animateFloatAsState(
        targetValue = if (percent >= 0) percent / 100f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "downloadProgress",
    )

    val infiniteRotation = rememberInfiniteTransition(label = "spin").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
        ),
        label = "rotation",
    )

    Box(
        modifier = Modifier
            .size(36.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onLoadClick() },
        contentAlignment = Alignment.Center,
    ) {

        Icon(
            painter = painterResource(R.drawable.ic_load),
            contentDescription = null,
            tint = when {
                isLoaded -> SpotifyGreen
                else -> Gray
            },
            modifier = Modifier
                .size(36.dp)
                .padding(6.dp),
        )

        if (isDownloading) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val iconPadding = 6.5.dp.toPx()
                val stroke = 2.dp.toPx()
                val inset = iconPadding + stroke / 2
                val arcSize = Size(
                    width = size.width - inset * 2,
                    height = size.height - inset * 2,
                )
                val topLeft = Offset(inset, inset)

                drawArc(
                    color = Gray.copy(alpha = 0.25f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke),
                )

                if (percent >= 0) {
                    drawArc(
                        color = SpotifyGreen,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                } else {
                    rotate(infiniteRotation.value) {
                        drawArc(
                            color = SpotifyGreen,
                            startAngle = 0f,
                            sweepAngle = 90f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerSlider(
    currentPosition: Long,
    duration: Long,
    onSeekFinished: (Long) -> Unit,
    modifier: Modifier,
) {

    var showTotalDuration by remember { mutableStateOf(true) }


    val totalDurationSeconds = (duration / 1000).coerceAtLeast(0)
    val currentPosSeconds = (currentPosition / 1000).coerceAtLeast(0)

    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var isUserDragging by remember { mutableStateOf(false) }

    LaunchedEffect(currentPosSeconds, isUserDragging) {
        if (!isUserDragging) {
            sliderPosition = currentPosSeconds.toFloat()
        }
    }

    val sliderColors = SliderDefaults.colors(
        thumbColor = Color.White,
        activeTrackColor = White,
        inactiveTrackColor = Gray
    )

    Column(
        modifier = modifier
            .padding(
                horizontal = 24.dp
            )
    ) {
        Slider(
            value = sliderPosition,
            onValueChange = { newValue ->
                isUserDragging = true
                sliderPosition = newValue
            },
            onValueChangeFinished = {
                isUserDragging = false
                onSeekFinished(sliderPosition.toLong() * 1000L)
            },
            valueRange = 0f..if (totalDurationSeconds > 0) totalDurationSeconds.toFloat() else 1f,
            colors = sliderColors,
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp),
            thumb = {
                if (totalDurationSeconds > 0) {
                    SliderDefaults.Thumb(
                        interactionSource = remember { MutableInteractionSource() },
                        colors = sliderColors,
                        modifier = Modifier
                            .padding(top = 1.5.dp)
                            .size(12.dp)
                            .minimumInteractiveComponentSize()
                    )
                }
            },
            track = { sliderState ->
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    val progress = (sliderState.value - sliderState.valueRange.start) /
                            (sliderState.valueRange.endInclusive - sliderState.valueRange.start)

                    val width = size.width
                    val height = size.height

                    val strokeWidthPx = 4.dp.toPx()

                    val progressX = width * progress
                    val centerY = height / 2

                    drawLine(
                        color = sliderColors.inactiveTrackColor,
                        start = Offset(0f, centerY),
                        end = Offset(width, centerY),
                        strokeWidth = strokeWidthPx,
                        cap = StrokeCap.Round
                    )

                    drawLine(
                        color = sliderColors.activeTrackColor,
                        start = Offset(0f, centerY),
                        end = Offset(progressX, centerY),
                        strokeWidth = strokeWidthPx,
                        cap = StrokeCap.Round
                    )
                }
            }
        )
        Spacer(modifier = Modifier.height(5.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(
                text = formatDuration(ms = currentPosition),
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                color = Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = if (showTotalDuration)
                    formatDuration(ms = duration)
                else {
                    val remainingTime = duration - currentPosition
                    "-${formatDuration(ms = remainingTime)}"
                },
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                color = Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        showTotalDuration = !showTotalDuration
                    }
            )
        }
    }
}

@Composable
private fun PlayerControl(
    onPauseClick: () -> Unit,
    isPlaying: Boolean,
    onSkipToPrevious: () -> Unit,
    onSkipToNext: () -> Unit,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    isShuffled: Boolean,
    repeatMode: Int,
    isTimerActive: Boolean,
    onTimerClick: () -> Unit,
) {


    val icon = when (repeatMode) {
        1 -> R.drawable.ic_repeat_track
        2 -> R.drawable.ic_repeat_list
        else -> R.drawable.ic_repeat_default
    }

    val repeatColor = if (repeatMode == 0) White else SpotifyGreen

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 24.dp
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .padding(10.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_shuffle),
                contentDescription = null,
                tint = if (isShuffled) SpotifyGreen else White,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onShuffleClick()
                    }
            )
        }

        Icon(
            painter = painterResource(R.drawable.ic_track_back),
            contentDescription = null,
            tint = White,
            modifier = Modifier
                .clickable {
                    onSkipToPrevious()
                }
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(67.dp)
                .clip(
                    shape = CircleShape
                )
                .background(
                    color = White
                )
                .clickable {
                    onPauseClick()
                }
        ) {
            Icon(
                painter = painterResource(
                    if (isPlaying) R.drawable.ic_pause
                    else R.drawable.ic_play
                ),
                contentDescription = null,
                tint = DeepBlack,
                modifier = Modifier
                    .width(21.dp)
                    .height(26.dp)
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_track_next),
            contentDescription = null,
            tint = White,
            modifier = Modifier
                .clickable {
                    onSkipToNext()
                }
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
        ) {
            if (isTimerActive) {
                Icon(
                    painter = painterResource(R.drawable.ic_timer),
                    contentDescription = null,
                    tint = White,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onTimerClick()
                        }
                )
            } else {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = repeatColor,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onRepeatClick()
                        }
                )
            }
        }
    }

}


@Composable
private fun TrackUtilityBar(
    onQueueClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 24.dp
            )
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_queue),
            contentDescription = null,
            tint = White,
            modifier = Modifier
                .clickable {
                    onQueueClick()
                }
        )
    }
}


@Composable
private fun LyricsButton(
    onClick: () -> Unit,
    bgColor: Color,
) {
    Box(
        modifier = Modifier
            .padding(
                horizontal = 24.dp
            )
            .fillMaxWidth()
            .clip(
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            )
            .background(
                color = bgColor,
            )
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 18.dp,
            )
            .padding(
                top = 8.dp
            )
            .navigationBarsPadding()
    ) {
        Text(
            text = "Lyrics preview",
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            color = White,
        )
    }
}