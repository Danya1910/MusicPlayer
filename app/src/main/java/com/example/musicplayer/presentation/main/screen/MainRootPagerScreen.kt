package com.example.musicplayer.presentation.main.screen

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.musicplayer.domain.model.PlaybackOrigin
import com.example.musicplayer.domain.model.Track
import com.example.musicplayer.presentation.main.MainViewModel
import com.example.musicplayer.presentation.main.SearchViewModel
import com.example.musicplayer.presentation.main.component.AddTrackToPlayListWidget
import com.example.musicplayer.presentation.main.component.BottomBar
import com.example.musicplayer.presentation.main.component.NowPlayingBar
import com.example.musicplayer.presentation.main.component.PlayListNameInput
import com.example.musicplayer.presentation.main.component.SleepTimerWidget
import com.example.musicplayer.presentation.main.component.ToastHost
import com.example.musicplayer.presentation.main.component.TrackInfo
import com.example.musicplayer.presentation.main.component.TrackView
import com.example.musicplayer.presentation.navigation.TabScreen
import com.example.musicplayer.ui.theme.DeepBlack
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainRootPagerScreen(
    mainViewModel: MainViewModel,
    searchViewModel: SearchViewModel,
    rootNavController: NavController,
) {

    val context = LocalContext.current

    val hazeState = remember { HazeState() }

    val playerState by mainViewModel.playerState.collectAsStateWithLifecycle()
    val favorites by mainViewModel.favoritesPlaylist.collectAsStateWithLifecycle()

    val nowPlayingOrigin by mainViewModel.currentPlayingOrigin.collectAsStateWithLifecycle()

    val isTimerActive by mainViewModel.isSleepTimerActive.collectAsStateWithLifecycle()

    val toast by mainViewModel.toast.collectAsStateWithLifecycle()

    LaunchedEffect(toast) {
        Log.d("TOAST_DEBUG", "Current toast: $toast")
    }

    val lyrics by mainViewModel.lyrics.collectAsStateWithLifecycle()

    val allUsersPlaylists by mainViewModel.allPlaylistsWithFavorites.collectAsStateWithLifecycle()

    val currentTrack = playerState.currentTrack

    val isPlaying = playerState.isPlaying

    val scope = rememberCoroutineScope()

    val upcomingTracks by mainViewModel.upcomingTracks.collectAsStateWithLifecycle()
    val currentQueue by mainViewModel.currentQueue.collectAsStateWithLifecycle()
    val isBluetoothConnected by mainViewModel.isBluetoothConnected.collectAsStateWithLifecycle()

    val downloads by mainViewModel.downloads.collectAsStateWithLifecycle()

    val tabNavController = rememberNavController()

    val backStackEntry by tabNavController.currentBackStackEntryAsState()
    val selectedTab: TabScreen = when (backStackEntry?.destination?.route) {
        TabScreen.Home::class.qualifiedName -> TabScreen.Home
        TabScreen.Search::class.qualifiedName -> TabScreen.Search
        TabScreen.Library::class.qualifiedName -> TabScreen.Library
        else -> TabScreen.Home
    }

    val bottomPadding = if (currentTrack != null) 145.dp else 85.dp

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val trackInfoSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val timerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val playListSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val nameInputSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)


    var isTrackViewVisible by remember { mutableStateOf(false) }
    var isTrackInfoVisible by remember { mutableStateOf(false) }
    var showTimer by remember { mutableStateOf(false) }
    var isPlayListSelectionVisible by remember { mutableStateOf(false) }

    var currentInfoToShow by remember { mutableStateOf<Track?>(null) }
    var currentTrackForAdd by remember { mutableStateOf<Track?>(null) }
    var showPlayListName by remember { mutableStateOf(false) }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = DeepBlack
            )
            .haze(hazeState)
    ) {
        NavHost(
            navController = tabNavController,
            startDestination = TabScreen.Home,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = bottomPadding)
        ) {

            composable<TabScreen.Home> {
                MainScreen(
                    mainViewModel = mainViewModel,
                    navController = rootNavController,
                    onMoreClick = { track ->
                        currentInfoToShow = track
                        isTrackInfoVisible = true
                    },
                    onShowMessage = { message ->
                        Toast.makeText(
                            context, message, Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }

            composable<TabScreen.Search> {
               SearchScreen(
                   searchViewModel = searchViewModel,
                   mainViewModel = mainViewModel,
                   onMoreClick = { track ->
                       currentInfoToShow = track
                       isTrackInfoVisible = true
                   },
               )
            }

            composable<TabScreen.Library> {
                LibraryScreen(
                    mainViewModel = mainViewModel,
                    navController = rootNavController,
                    tabController = tabNavController,
                    favorites = favorites,
                    onMoreClick = { track ->
                        currentInfoToShow = track
                        isTrackInfoVisible = true
                    },
                    onShowMessage = { message ->
                        Toast.makeText(
                            context, message, Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }

        }


        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            BottomBar(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    tabNavController.navigate(tab) {
                        popUpTo(tabNavController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        currentTrack?.let { track ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 85.dp)
                    .navigationBarsPadding()
            ) {
                NowPlayingBar(
                    track = track,
                    onPlayPauseClick = {
                        mainViewModel.togglePlayPause()
                    },
                    onCardClick = {
                        isTrackViewVisible = true
                    },
                    isPlaying = isPlaying,
                    currentPosition = playerState.currentPosition,
                    duration = track.duration,
                    bgColor = playerState.bgColor,
                    onBitmapLoaded = { bitmap ->
                        mainViewModel.updateColorsFromBitmap(
                            id = track.id,
                            bitmap = bitmap,
                        )
                    },
                    currentQueue = currentQueue,
                    onTrackInQueueClick = { track ->
                        mainViewModel.playTrackWithQueue(
                            track = track,
                            queue = currentQueue,
                            playbackOrigin = PlaybackOrigin.Unknown,
                        )
                    },
                    isBluetoothConnected = isBluetoothConnected,
                )
            }
        }

        if (isTrackInfoVisible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val offset =
                            runCatching { trackInfoSheetState.requireOffset() }.getOrNull() ?: 0f

                        val startFadeOffset = 500f

                        val alphaProgress = if (offset > startFadeOffset) {
                            (0.8f - ((offset - startFadeOffset) / 1800f)).coerceIn(0f, 0.8f)
                        } else {
                            0.8f
                        }
                        alpha = alphaProgress
                    }
                    .background(DeepBlack)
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

                currentInfoToShow?.let {
                    TrackInfo(
                        track = currentInfoToShow!!,
                        hazeState = hazeState,
                        playNext = {
                            mainViewModel.playNext(
                                track = currentInfoToShow!!
                            )
                            isTrackInfoVisible = false
                        },
                        addToPlayList = {
                            currentTrackForAdd = currentInfoToShow!!
                            isTrackInfoVisible = false
                            isPlayListSelectionVisible = true
                        },
                        addToFavorites = {
                            currentTrackForAdd = currentInfoToShow!!
                            isTrackInfoVisible = false
                            mainViewModel.toggleFavorite(
                                track = currentInfoToShow!!
                            )
                        },
                        setTimer = {
                            showTimer = true
                            isTrackInfoVisible = false
                        },
                        onDownloadClick = {
                            mainViewModel.onDownloadClick(
                                track = currentInfoToShow!!
                            )
                            isTrackInfoVisible = false
                        },
                        isTimerActive = isTimerActive,
                        onShowMessage = { message ->
                            Toast.makeText(
                                context, message, Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }
        }

        if (showTimer) {

            ModalBottomSheet(
                onDismissRequest = { showTimer = false },
                sheetState = timerSheetState,
                containerColor = Color.Transparent,
                dragHandle = null,
                scrimColor = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        bottom = 10.dp
                    )
            ) {
                SleepTimerWidget(
                    onTimeClick = { minutes ->
                        mainViewModel.setSleepTime(minutes)
                        showTimer = false
                    },
                    onEndClick = {
                        mainViewModel.stopOnTrackEnd()
                        showTimer = false
                    },
                    hazeState = hazeState,
                )
            }
        }

        if (isTrackViewVisible) {
            ModalBottomSheet(
                onDismissRequest = { isTrackViewVisible = false },
                sheetState = sheetState,
                containerColor = Color.Transparent,
                dragHandle = null,
                scrimColor = DeepBlack.copy(alpha = 0.5f),
                contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
                modifier = Modifier
                    .fillMaxSize()
            ) {
                currentTrack?.let { track ->
                    TrackView(
                        track = track,
                        onCancelClick = {
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                if (!sheetState.isVisible) {
                                    isTrackViewVisible = false
                                }
                            }
                        },
                        onPauseClick = {
                            mainViewModel.togglePlayPause()
                        },
                        onHeartClick = {
                            mainViewModel.toggleFavorite(
                                track = track,
                            )

                        },
                        onLoadClick = {
                            mainViewModel.onDownloadClick(
                                track = track,
                            )
                        },
                        playerState = playerState,
                        onBitmapLoaded = { bitmap ->
                            mainViewModel.updateColorsFromBitmap(
                                id = track.id,
                                bitmap = bitmap,
                            )
                        },
                        isPlaying = isPlaying,
                        onSkipToNext = {
                            mainViewModel.skipToNext()
                        },
                        onSkipToPrevious = {
                            mainViewModel.skipToPrevious()
                        },
                        onSeekTo = { ms ->
                            mainViewModel.seekTo(positionMs = ms)
                        },
                        onShuffleClick = {
                            mainViewModel.toggleShuffleMode()
                        },
                        onRepeatClick = {
                            mainViewModel.toggleRepeatMode()
                        },
                        playNext = { track ->
                            mainViewModel.playNext(
                                track = track
                            )
                        },
                        addToPlaylist = {
                            currentTrackForAdd = track
                            isPlayListSelectionVisible = true
                        },
                        isShuffled = playerState.isShuffleEnabled,
                        repeatMode = playerState.repeatMode,
                        upcomingTracks = upcomingTracks,
                        currentQueue = currentQueue,
                        onTrackInQueueClick = { track ->
                            mainViewModel.playTrackWithQueue(
                                track = track,
                                queue = currentQueue,
                                playbackOrigin = nowPlayingOrigin,
                            )
                        },
                        onMoveTrack = { fromIndex, toIndex ->
                            mainViewModel.moveTrack(
                                fromIndex = fromIndex,
                                toIndex = toIndex,
                            )
                        },
                        removeFromQueue = { index ->
                            mainViewModel.removeTrackFromQueue(
                                index = index
                            )
                        },
                        downloads = downloads,
                        getLyrics = {
                            mainViewModel.getLyrics(
                                trackId = track.id
                            )
                        },
                        lyrics = lyrics,
                        setSleepTimer = { minutes ->
                            mainViewModel.setSleepTime(minutes)
                        },
                        endAtTrackEnd = {
                            mainViewModel.stopOnTrackEnd()
                        },
                        isTimerActive = isTimerActive,
                        trackOrigin = nowPlayingOrigin,
                        onShowMessage = { message ->
                            Toast.makeText(
                                context, message, Toast.LENGTH_SHORT
                            ).show()
                        },
                    )

                }
            }
        }

        if (isPlayListSelectionVisible) {
            ModalBottomSheet(
                onDismissRequest = { isPlayListSelectionVisible = false },
                sheetState = playListSheetState,
                containerColor = Color.Transparent,
                dragHandle = null,
                scrimColor = DeepBlack.copy(alpha = 0.5f),
                contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(
                        bottom = 10.dp
                    )
            ) {
                currentTrackForAdd?.let {
                    AddTrackToPlayListWidget(
                        playLists = allUsersPlaylists,
                        favoritesUi = favorites,
                        onCancelClick = {
                            isPlayListSelectionVisible = false
                            currentTrackForAdd = null
                        },
                        onDoneClick = {
                            isPlayListSelectionVisible = false
                            currentTrackForAdd = null
                        },
                        onCreateClick = {
                            showPlayListName = true
                            isPlayListSelectionVisible = false
                        },
                        onAddInPlayListClick = { id ->
                            mainViewModel.addTrackToPlayList(
                                playListId = id,
                                trackId = currentTrackForAdd!!.id
                            )
                        },
                        onRemoveFromPlayList = { id ->
                            mainViewModel.removeTrackFromPlayList(
                                playListId = id,
                                trackId = currentTrackForAdd!!.id
                            )
                        },
                        currentTrackToSave = currentTrackForAdd!!,
                    )
                }
            }
        }

        if (showPlayListName) {
            ModalBottomSheet(
                onDismissRequest = { showPlayListName = false },
                sheetState = nameInputSheetState,
                containerColor = Color.Transparent,
                dragHandle = null,
                scrimColor = DeepBlack.copy(alpha = 0.5f),
                contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(
                        bottom = 10.dp
                    )
            ) {
                currentTrackForAdd?.let { track ->
                    PlayListNameInput(
                        onCreateClick = { title ->
                            mainViewModel.createPlayListWithTrack(
                                title = title,
                                trackId = track.id,
                                imageUrl = track.imageUrl,
                            )
                            showPlayListName = false
                        },
                        trackName = track.title
                    )
                }
            }
        }

        ToastHost(
            toast = toast,
            onDismiss = {
                mainViewModel.resetToast()
            },
            onChangeClick = {
                isPlayListSelectionVisible = true
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .padding(
                    bottom = if (currentTrack != null) 150.dp else 90.dp
                )
                .navigationBarsPadding()
        )

    }

}