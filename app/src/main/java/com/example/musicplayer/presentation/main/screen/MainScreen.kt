package com.example.musicplayer.presentation.main.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.musicplayer.domain.model.Album
import com.example.musicplayer.domain.model.PlaybackOrigin
import com.example.musicplayer.domain.model.Track
import com.example.musicplayer.presentation.main.MainViewModel
import com.example.musicplayer.presentation.main.component.AlbumView
import com.example.musicplayer.presentation.main.component.MainScreenColumn
import com.example.musicplayer.presentation.main.component.MainScreenColumnSkeleton
import com.example.musicplayer.presentation.main.component.ModalRightSheet
import com.example.musicplayer.presentation.main.state.MainUiState
import com.example.musicplayer.ui.theme.DeepBlack
import com.example.musicplayer.ui.theme.White


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    mainViewModel: MainViewModel,
    navController: NavController,
    onMoreClick: (Track) -> Unit,
    onShowMessage: (String) -> Unit,
    ) {

    BackHandler(enabled = true) {}


    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

    val downloads by mainViewModel.downloads.collectAsStateWithLifecycle()

    var isAlbumViewVisible by remember { mutableStateOf(false) }

    var clickedAlbum by remember { mutableStateOf<Album?>(null) }

    val playerState by mainViewModel.playerState.collectAsStateWithLifecycle()

    val playbackOrigin by mainViewModel.currentPlayingOrigin.collectAsStateWithLifecycle()

    val albumToPass = if (clickedAlbum != null) {
        (uiState as MainUiState.Success).albums.find { it.id == clickedAlbum!!.id }
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = DeepBlack
            )
    ) {
        when (val state = uiState) {
            is MainUiState.Loading ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    MainScreenColumnSkeleton()
                }

            is MainUiState.Success ->
                if (state.tracks.isEmpty() && state.albums.isEmpty()) {
                    Text(
                        textAlign = TextAlign.Center,
                        text = "Списки пустые. В базе данных ничего нет!",
                        fontSize = 18.sp,
                        color = White,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        MainScreenColumn(
                            tracks = state.tracks,
                            albums = state.albums,
                            onTrackClick = { track ->
                                if (playerState.isPlaying && playerState.currentTrack == track) {
                                    mainViewModel.togglePlayPause()
                                } else {
                                    mainViewModel.playTrackWithQueue(
                                        track = track,
                                        queue = state.tracks,
                                        playbackOrigin = PlaybackOrigin.Unknown
                                    )
                                }
                            },
                            onAlbumClick = { album ->
                                clickedAlbum = album
                                isAlbumViewVisible = true
                            },
                            playerState = playerState,
                            onMoreAboutTrack = { track ->
                                onMoreClick(track)
                            },
                            toggleFavorite = { track ->
                                mainViewModel.toggleFavorite(track)
                            },
                            onDownloadClick = { track ->
                                mainViewModel.onDownloadClick(track)
                            },
                            downloads = downloads,
                        )

                    }
                }

            is MainUiState.Error ->
                Text(
                    textAlign = TextAlign.Center,
                    text = "Ошибочка: ${state.message}",
                    fontSize = 23.sp,
                    color = White,
                    modifier = Modifier.fillMaxSize()
                )
        }
        if (isAlbumViewVisible) {
            ModalRightSheet(
                onDismissRequest = {
                    isAlbumViewVisible = false
                    clickedAlbum = null
                },
                content = {
                    albumToPass?.let { album ->
                        AlbumView(
                            album = album,
                            onHeartClick = {
                                mainViewModel.toggleAlbumLike(
                                    album = album,
                                )
                            },
                            onCancelClick = {
                                isAlbumViewVisible = false
                                clickedAlbum = null
                            },
                            onPlayClick = { tracks ->
                                tracks.firstOrNull()?.let { firstTrack ->
                                    mainViewModel.playTrackWithQueue(
                                        track = firstTrack,
                                        queue = tracks,
                                        playbackOrigin = PlaybackOrigin.Album(
                                            albumId = album.id,
                                            albumTitle = album.title,
                                        ),
                                    )
                                }
                            },
                            onContinuePlayClick = {
                                mainViewModel.togglePlayPause()
                            },
                            onPauseClick = {
                                mainViewModel.togglePlayPause()
                            },
                            onDownloadAlbumClick = {
                                mainViewModel.toggleListOfTracks(
                                    tracks = album.tracks,
                                )
                            },
                            onBitmapLoaded = { bitmap ->
                                mainViewModel.updateColorsFromBitmap(
                                    id = album.id,
                                    bitmap = bitmap,
                                )
                            },
                            playerState = playerState,
                            onMoreClick = { track ->
                                onMoreClick(track)
                            },
                            onTrackClick = { track ->
                                mainViewModel.playTrackWithQueue(
                                    track = track,
                                    queue = clickedAlbum!!.tracks,
                                    playbackOrigin = PlaybackOrigin.Album(
                                        albumId = album.id,
                                        albumTitle = album.title,
                                    ),
                                )
                            },
                            toggleFavorite = { track ->
                                mainViewModel.toggleFavorite(track)
                            },
                            onDownloadClick = { track ->
                                mainViewModel.onDownloadClick(track)
                            },
                            downloads = downloads,
                            currentPlayingOrigin = playbackOrigin,
                            onShowMessage = { message ->
                                onShowMessage(message)
                            }
                        )
                    }
                }
            )
        }
    }
}