package com.example.musicplayer.presentation.main.screen

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.musicplayer.R
import com.example.musicplayer.domain.model.PlaybackOrigin
import com.example.musicplayer.domain.model.SearchSuggestion
import com.example.musicplayer.domain.model.Track
import com.example.musicplayer.presentation.main.MainViewModel
import com.example.musicplayer.presentation.main.SearchViewModel
import com.example.musicplayer.presentation.main.component.LoadingDots
import com.example.musicplayer.presentation.main.component.SearchGenreItem
import com.example.musicplayer.presentation.main.component.TrackItem
import com.example.musicplayer.presentation.main.state.SearchUiState
import com.example.musicplayer.presentation.main.util.buildHighlightedText
import com.example.musicplayer.presentation.main.util.shimmer
import com.example.musicplayer.ui.theme.Black
import com.example.musicplayer.ui.theme.DeepBlack
import com.example.musicplayer.ui.theme.Gray
import com.example.musicplayer.ui.theme.White
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild


@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel,
    mainViewModel: MainViewModel,
    onMoreClick: (Track) -> Unit,

    ) {

    val hazeState = remember { HazeState() }

    val results by searchViewModel.results.collectAsStateWithLifecycle()
    val suggestions by searchViewModel.suggestions.collectAsStateWithLifecycle()

    val tracksResult by searchViewModel.topTracks.collectAsStateWithLifecycle()

    val playerState by mainViewModel.playerState.collectAsStateWithLifecycle()

    val downloads by mainViewModel.downloads.collectAsStateWithLifecycle()

    LaunchedEffect(results) {
        Log.d("Match", results.toString())
    }

    LaunchedEffect(suggestions) {
        Log.d("Suggestions", suggestions.toString())
    }

    var query by remember { mutableStateOf("") }

    var isFocused by remember { mutableStateOf(false) }


    var cancelRequested by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    LaunchedEffect(cancelRequested) {
        if (cancelRequested) {
            focusManager.clearFocus(force = true)
            cancelRequested = false
        }
    }


    val searchFieldHeight = 166.dp

    val offsetY by animateDpAsState(
        targetValue = if (isFocused) (-60).dp else 0.dp,
        animationSpec = tween(250),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AnimatedVisibility(
            visible = !isFocused,
            enter = slideInVertically(
                initialOffsetY = { fullHeight -> -fullHeight },
                animationSpec = tween(250),
            ),
            exit = slideOutVertically(
                targetOffsetY = { fullHeight -> -fullHeight },
                animationSpec = tween(200),
            ),
        ) {
            TopBar()
        }


        Box(
            modifier = Modifier
                .offset(
                    y = offsetY
                )
        ) {

            AnimatedVisibility(
                visible = !isFocused,
                enter = fadeIn(tween(250)),
                exit = fadeOut(tween(200)),
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(
                        top = searchFieldHeight + 12.dp
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .haze(
                            state = hazeState
                        )
                        .padding(
                            horizontal = 12.dp
                        )
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SearchGenreItem(
                                title = "Pop",
                                color = Color(0xFF477D95),
                                icon = R.drawable.pop,
                                onClick = {
                                    mainViewModel.playGenre(
                                        genreFilter = "Pop",
                                        genreLabel = "Pop",
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            SearchGenreItem(
                                title = "Hip-Hop",
                                color = Color(0xFFE13300),
                                icon = R.drawable.hip_hop,
                                onClick = {
                                    mainViewModel.playGenre(
                                        genreFilter = "HipHop",
                                        genreLabel = "Hip-Hop",
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SearchGenreItem(
                                title = "Emo Rap",
                                color = Color(0xFF51095E),
                                icon = R.drawable.emo_rap,
                                onClick = {
                                    mainViewModel.playGenre(
                                        genreFilter = "Emo Rap",
                                        genreLabel = "Emo Rap",
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            SearchGenreItem(
                                title = "Post-Punk",
                                color = Color(0xFF04064C),
                                icon = R.drawable.post_punk,
                                onClick = {
                                    mainViewModel.playGenre(
                                        genreFilter = "Post-Punk",
                                        genreLabel = "Post-Punk",
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            AnimatedVisibility(
                visible = isFocused,
                enter = fadeIn(tween(250)),
                exit = fadeOut(tween(200)),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    if (results is SearchUiState.Loading) {
                        LoadingDots(
                            modifier = Modifier
                                .fillMaxSize()
                        )
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(
                        top = searchFieldHeight + 12.dp
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .haze(
                            state = hazeState
                        )
                        .padding(
                            horizontal = 12.dp
                        )
                ) {
                    itemsIndexed(
                        items = suggestions,
                        key = { _, suggestion ->
                            when (suggestion) {
                                is SearchSuggestion.Artist -> "artist:${suggestion.value}"
                                is SearchSuggestion.Track -> "track:${suggestion.value}"
                                is SearchSuggestion.Album -> "album:${suggestion.value}"
                            }
                        }
                    ) { _, suggestion ->
                        SuggestionItem(
                            title = suggestion.value,
                            query = query,
                            onClick = {
                                query = suggestion.value
                                searchViewModel.onQueryChanged(
                                    query = suggestion.value
                                )
                            },
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    itemsIndexed(
                        items = tracksResult,
                        key = { _, track ->
                            track.track.id
                        }
                    ) { _, track ->
                        TrackItem(
                            track = track.track,
                            onTrackClick = {
                                if (
                                    playerState.currentTrack?.id == track.track.id
                                ) {
                                    mainViewModel.togglePlayPause()
                                } else {
                                    mainViewModel.playTrack(
                                        track = track.track,
                                        playbackOrigin = PlaybackOrigin.Unknown
                                    )
                                }
                            },
                            onMoreClick = {
                                onMoreClick(track.track)
                            },
                            toggleFavorite = {
                                mainViewModel.toggleFavorite(track.track)
                            },
                            onDownloadClick = {
                                mainViewModel.onDownloadClick(track.track)
                            },
                            isLoaded = !track.track.localAudioPath.isNullOrBlank(),
                            downloads = downloads,
                            currentPlayingId = playerState.currentTrack?.id ?: "",
                            isPlaying = playerState.isPlaying,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(
                        top = 60.dp
                    )
            ) {
                SearchField(
                    value = query,
                    onQueryChange = {
                        query = it
                        searchViewModel.onQueryChanged(
                            query = it
                        )
                    },
                    onCancelClick = {
                        query = ""
                        searchViewModel.onQueryChanged("")
                        cancelRequested = true
                    },
                    isFocused = isFocused,
                    onFocusChanged = { isFocused = it },
                    hintText = "What do you want to listen to?",
                    hazeState = hazeState,
                )
            }
        }
    }
}

@Composable
private fun TopBar() {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 10.dp)
            .padding(horizontal = 16.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_user_avatar),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(35.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "Search",
            fontWeight = FontWeight.SemiBold,
            fontSize = 27.sp,
            color = White,
        )
    }

}

@Composable
private fun SearchField(
    value: String,
    onQueryChange: (String) -> Unit,
    onCancelClick: () -> Unit,
    isFocused: Boolean,
    onFocusChanged: (Boolean) -> Unit,
    hintText: String,
    hazeState: HazeState,
) {

    LaunchedEffect(isFocused) {
        Log.d("Focus", "isFocused: $isFocused")
    }


    val showCancel = isFocused

    val gradientColors = listOf(
        Color(0xFFFFFFFF).copy(alpha = 0.5f),
        Color(0xFFFFFFFF).copy(alpha = 0.3f),
        Color(0xFFFFFFFF).copy(alpha = 0.2f),
        Color(0xFFFFFFFF).copy(alpha = 0.1f),
        Color(0xFFFFFFFF).copy(alpha = 0.2f),
        Color(0xFFFFFFFF).copy(alpha = 0.5f),
    )


    val cornerRadius by animateDpAsState(
        targetValue = if (isFocused) 100.dp else 5.dp,
        animationSpec = tween(durationMillis = 250),
    )

    val fieldPadding by animateDpAsState(
        targetValue = if (showCancel) 8.dp else 0.dp,
        animationSpec = tween(durationMillis = 500),
    )

    val fieldColor by animateColorAsState(
        targetValue = if (isFocused) DeepBlack else White,
        animationSpec = tween(durationMillis = 250),
    )

    val textColor by animateColorAsState(
        targetValue = if (isFocused) White else Black,
        animationSpec = tween(durationMillis = 250),
    )

    val cancelWidth by animateDpAsState(
        targetValue = if (showCancel) 92.dp else 0.dp,
        animationSpec = tween(250),
    )

    val cancelAlpha by animateFloatAsState(
        targetValue = if (showCancel) 1f else 0f,
        animationSpec = tween(250),
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .height(56.dp)
                .weight(1f)
                .clip(
                    shape = RoundedCornerShape(cornerRadius)
                )
                .background(
                    color = fieldColor
                )
                .hazeChild(
                    state = hazeState,
                    style = HazeStyle(
                        backgroundColor = Color.Transparent,
                        blurRadius = 10.dp,
                        tint = HazeTint(color = DeepBlack.copy(alpha = 0.0f)),
                        noiseFactor = 0.001f
                    ),
                )
                .border(
                    width = 1.dp,
                    shape = CircleShape,
                    brush = Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    ),
                )
                .padding(
                    end = fieldPadding
                )
        ) {
            BasicTextField(
                value = value,
                onValueChange = onQueryChange,
                textStyle = TextStyle(
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = textColor,
                ),
                decorationBox = { innerTextField ->

                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 12.dp)
                    ) {
                        if (value.isEmpty() && hintText.isNotEmpty()) {
                            Text(
                                hintText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Gray
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .onFocusChanged {
                        onFocusChanged(it.isFocused)
                    },
            )
        }
        Box(
            modifier = Modifier
                .width(cancelWidth)
                .alpha(cancelAlpha)
                .clipToBounds(), // Важно: чтобы кнопка не вылезала за пределы при анимации ширины
            contentAlignment = Alignment.CenterStart,
        ) {
            if (showCancel) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(8.dp)) // Вот он, единственный отступ между полем и кнопкой
                    CloseButton(
                        text = "Cancel",
                        onClick = { onCancelClick() },
                        hazeState = hazeState,
                    )
                }
            }
        }
    }
}

@Composable
private fun CloseButton(
    text: String,
    onClick: () -> Unit,
    hazeState: HazeState,
) {

    val gradientColors = listOf(
        Color(0xFFFFFFFF).copy(alpha = 0.5f),
        Color(0xFFFFFFFF).copy(alpha = 0.3f),
        Color(0xFFFFFFFF).copy(alpha = 0.2f),
        Color(0xFFFFFFFF).copy(alpha = 0.1f),
        Color(0xFFFFFFFF).copy(alpha = 0.2f),
        Color(0xFFFFFFFF).copy(alpha = 0.5f),
    )

    Box(
        modifier = Modifier
            .height(50.dp)
            .clip(
                shape = CircleShape
            )
            .hazeChild(
                state = hazeState,
                style = HazeStyle(
                    backgroundColor = DeepBlack,
                    blurRadius = 10.dp,
                    tint = HazeTint(color = DeepBlack.copy(alpha = 0.8f)),
                    noiseFactor = 0.001f
                ),
            )
            .border(
                width = 1.dp,
                shape = CircleShape,
                brush = Brush.linearGradient(
                    colors = gradientColors,
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                ),
            )
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 12.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = White,
        )
    }

}

@Composable
private fun SuggestionItem(
    title: String,
    query: String,
    onClick: () -> Unit,
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clickable {
                onClick()
            }
            .padding(horizontal = 15.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_search_for_field),
            contentDescription = null,
            tint = White,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.width(20.dp))
        Text(
            text = buildHighlightedText(
                full = title,
                query = query,
                matchedColor = Gray,
                restColor = White,
            ),
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            maxLines = 1,
            modifier = Modifier
                .basicMarquee()
        )
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            painter = painterResource(R.drawable.ic_arrow_follow),
            contentDescription = null,
            tint = White,
        )
    }

}


