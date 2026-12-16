package ir.tvi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ir.tvi.app.data.remote.ShowDto
import ir.tvi.app.data.remote.TviApiService
import ir.tvi.app.ui.TviViewModel
import ir.tvi.app.ui.stringsFor
import ir.tvi.app.ui.theme.TviGreenCheck
import ir.tvi.app.ui.theme.TviSurface
import ir.tvi.app.ui.theme.TviSurfaceBorder
import ir.tvi.app.ui.theme.TviTagBg
import ir.tvi.app.ui.theme.TviTextSecondary
import ir.tvi.app.ui.theme.TviYellow

@Composable
fun MoviesScreen(
    viewModel: TviViewModel,
    onOpenShow: (Int) -> Unit,
    onRequireAuth: () -> Unit
) {
    val session by viewModel.session.collectAsState()
    val strings = stringsFor(session.lang)
    val shows by viewModel.shows.collectAsState()
    val exploreLoading by viewModel.exploreLoading.collectAsState()
    val watchlistIds by viewModel.movieWatchlistIds.collectAsState()
    val watchedIds by viewModel.movieWatchedIds.collectAsState()

    var movieFilter by remember { mutableStateOf("all") }

    LaunchedEffect(session.userId) {
        viewModel.loadMovieStatus()
    }

    val allMovies = remember(shows) {
        shows.filter { s ->
            val st = (s.status ?: "").trim()
            val net = s.networkName ?: ""
            st.equals("Movie", ignoreCase = true) ||
                st.equals("Planned (2026)", ignoreCase = true) ||
                net.contains("2026") ||
                !st.contains("Series", ignoreCase = true)
        }
    }

    val filteredMovies = remember(allMovies, movieFilter, watchlistIds, watchedIds) {
        when (movieFilter) {
            "watchlist" -> allMovies.filter { it.id in watchlistIds }
            "watched" -> allMovies.filter { it.id in watchedIds }
            else -> allMovies
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Filter pills bar matching web (.filter-pills-bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WebFilterPill(
                label = strings.moviesAll,
                selected = movieFilter == "all",
                onClick = { movieFilter = "all" }
            )
            WebFilterPill(
                label = "${strings.moviesWatchlist} (${watchlistIds.size})",
                selected = movieFilter == "watchlist",
                onClick = { movieFilter = "watchlist" }
            )
            WebFilterPill(
                label = "${strings.moviesWatched} (${watchedIds.size})",
                selected = movieFilter == "watched",
                onClick = { movieFilter = "watched" }
            )
        }

        if (exploreLoading && allMovies.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = TviYellow)
            }
        } else if (filteredMovies.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(strings.emptyMovies, color = TviTextSecondary, fontSize = 14.sp)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredMovies, key = { it.id }) { movie ->
                    MovieGridCard(
                        movie = movie,
                        isFa = session.lang == "fa",
                        isWatchlist = movie.id in watchlistIds,
                        isWatched = movie.id in watchedIds,
                        onOpen = { onOpenShow(movie.id) },
                        onToggleWatchlist = {
                            if (!session.isAuthenticated) {
                                onRequireAuth()
                            } else {
                                val act = if (movie.id in watchlistIds) "remove" else "watchlist"
                                viewModel.toggleMovieAction(movie.id, act)
                            }
                        },
                        onToggleWatched = {
                            if (!session.isAuthenticated) {
                                onRequireAuth()
                            } else {
                                val act = if (movie.id in watchedIds) "remove" else "watched"
                                viewModel.toggleMovieAction(movie.id, act)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieGridCard(
    movie: ShowDto,
    isFa: Boolean,
    isWatchlist: Boolean,
    isWatched: Boolean,
    onOpen: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onToggleWatched: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(TviSurface)
            .border(1.dp, TviSurfaceBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onOpen)
    ) {
        Box {
            AsyncImage(
                model = TviApiService.mediaUrl(movie.posterPath),
                contentDescription = movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .background(TviSurfaceBorder)
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onToggleWatchlist,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                ) {
                    Icon(
                        imageVector = if (isWatchlist) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isWatchlist) TviYellow else Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
                IconButton(
                    onClick = onToggleWatched,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                ) {
                    Icon(
                        imageVector = if (isWatched) Icons.Filled.Visibility else Icons.Outlined.Visibility,
                        contentDescription = null,
                        tint = if (isWatched) TviGreenCheck else Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = if (isFa) movie.titleFa.ifBlank { movie.title } else movie.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            val parts = buildList {
                movie.imdbRating?.let { add("★ ${String.format("%.1f", it)}") }
                add("${movie.episodeRuntimeMinutes ?: 120}m")
                movie.releaseYear?.let { add(it.toString()) }
            }
            Text(
                text = parts.joinToString(" • "),
                fontSize = 10.sp,
                color = TviTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun WebFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) TviYellow else TviTagBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.Black else Color.White
        )
    }
}
