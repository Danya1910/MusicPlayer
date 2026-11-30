package com.example.musicplayer.presentation.main.component

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.musicplayer.R
import com.example.musicplayer.domain.model.Track
import com.example.musicplayer.ui.theme.Gray
import com.example.musicplayer.ui.theme.SpotifyGreen
import com.example.musicplayer.ui.theme.White


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingBar(
    track: Track,
    onPlayPauseClick: () -> Unit,
    onCardClick: () -> Unit,
    isPlaying: Boolean,
    currentPosition: Long,
    duration: Long,
    bgColor: Color,
    onBitmapLoaded: (Bitmap) -> Unit,
    currentQueue: List<Track>,
    onTrackInQueueClick: (Track) -> Unit,
    isBluetoothConnected: Boolean,
) {

    val totalDurationSeconds = (duration / 1000).coerceAtLeast(0)
    val currentPosSeconds = (currentPosition / 1000).coerceAtLeast(0)

    val progressValue = currentPosSeconds.toFloat()


    val sliderColors = SliderDefaults.colors(
        disabledThumbColor = Color.Transparent,
        disabledActiveTrackColor = White,
        disabledInactiveTrackColor = Gray
    )

    val currentIndex = remember(currentQueue, track.id) {
        currentQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = currentIndex,
        pageCount = {
            currentQueue.size
        }
    )

    LaunchedEffect(pagerState.settledPage) {
        val settledPage = pagerState.settledPage
        if (settledPage != currentIndex && settledPage in currentQueue.indices) {
            onTrackInQueueClick(currentQueue[settledPage])
        }
    }

    LaunchedEffect(currentIndex) {
        if (pagerState.currentPage != currentIndex && currentIndex in currentQueue.indices) {
            pagerState.animateScrollToPage(currentIndex)
        }
    }

    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .height(60.dp)
            .fillMaxWidth()
            .clip(
                shape = RoundedCornerShape(12.dp)
            )
            .background(
                color = bgColor,
            )
            .clickable {
                onCardClick()
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 10.dp,
                    bottom = 10.dp,
                    end = 37.dp
                )
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(track.imageUrl)
                    .allowHardware(false)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(
                        shape = RoundedCornerShape(7.dp)
                    ),
                onSuccess = { successResult ->
                    val bitmap = successResult.result.drawable.toBitmap()
                    onBitmapLoaded(bitmap)
                }
            )
            Spacer(modifier = Modifier.width(11.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->

                val pageTrack = currentQueue.getOrNull(page) ?: return@HorizontalPager
                Column(
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = pageTrack.title,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = White,
                        maxLines = 1,
                        modifier = Modifier
                            .basicMarquee()
                    )
                    Text(
                        text = pageTrack.artist,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = Gray,
                        maxLines = 1,
                        modifier = Modifier
                            .basicMarquee()
                    )

                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            AnimatedVisibility(
                visible = isBluetoothConnected,
                enter = slideInHorizontally(initialOffsetX = { fullWidth -> fullWidth }) + fadeIn(),
                exit = slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth }) + fadeOut()
            ) {
                Icon(
                    painter = painterResource(
                        R.drawable.ic_bluetooth_bold),
                    contentDescription = null,
                    tint = SpotifyGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(20.dp))
            Icon(
                painter = painterResource(
                    if (isPlaying) R.drawable.ic_pause
                    else R.drawable.ic_play
                ),
                contentDescription = null,
                tint = White,
                modifier = Modifier
                    .width(16.dp)
                    .height(22.dp)
                    .clickable {
                        onPlayPauseClick()
                    }
            )
        }
        Slider(
            value = progressValue,
            onValueChange = {},
            enabled = false,
            valueRange = 0f..if (totalDurationSeconds > 0) totalDurationSeconds.toFloat() else 1f,
            colors = sliderColors,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 10.dp)
                .fillMaxWidth()
                .height(4.dp),
            thumb = {},
            track = { sliderState ->
                Canvas(modifier = Modifier.fillMaxWidth()) {
                    val progress = (sliderState.value - sliderState.valueRange.start) /
                            (sliderState.valueRange.endInclusive - sliderState.valueRange.start)

                    val width = size.width
                    val strokeWidthPx = 3.dp.toPx()
                    val progressX = width * progress

                    val bottomY = size.height

                    drawLine(
                        color = sliderColors.disabledInactiveTrackColor,
                        start = androidx.compose.ui.geometry.Offset(0f, bottomY),
                        end = androidx.compose.ui.geometry.Offset(width, bottomY),
                        strokeWidth = strokeWidthPx
                    )

                    drawLine(
                        color = sliderColors.disabledActiveTrackColor,
                        start = androidx.compose.ui.geometry.Offset(0f, bottomY),
                        end = androidx.compose.ui.geometry.Offset(progressX, bottomY),
                        strokeWidth = strokeWidthPx
                    )
                }

            }
        )
    }
}