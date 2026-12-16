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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import ir.tvi.app.ui.theme.TviBlueAccent
import ir.tvi.app.ui.theme.TviSurface
import ir.tvi.app.ui.theme.TviSurfaceBorder
import ir.tvi.app.ui.theme.TviTextSecondary
import ir.tvi.app.ui.theme.TviYellow

private val GENRES_LIST = listOf(
    "ALL", "Action", "Sci-Fi", "Drama", "Thriller", "Comedy", "Animation", "Horror", "Adventure"
)

@Composable
fun ExploreScreen(
    viewModel: TviViewModel,
    onOpenShow: (Int) -> Unit,
    onSeeAllMovies: () -> Unit = {}
) {
    val session by viewModel.session.collectAsState()
    val strings = stringsFor(session.lang)
    val query by viewModel.searchQuery.collectAsState()
    val shows by viewModel.shows.collectAsState()
    val exploreLoading by viewModel.exploreLoading.collectAsState()
    val exploreError by viewModel.exploreError.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val searchMessage by viewModel.searchMessage.collectAsState()
    val showCounts by viewModel.showCatalogCounts.collectAsState()

    var selectedFilter by remember { mutableStateOf("all") }
    var selectedGenre by remember { mutableStateOf("ALL") }

    val isMovieItem: (ShowDto) -> Boolean = { show ->
        val st = (show.status ?: "").trim()
        val net = show.networkName ?: ""
        st.equals("Movie", ignoreCase = true) ||
            st.equals("Planned (2026)", ignoreCase = true) ||
            net.contains("2026") ||
            !st.contains("Series", ignoreCase = true)
    }

    val isSearchingMode = query.trim().length >= 2
    val baseList = if (isSearchingMode) searchResults else shows

    val genreFiltered = remember(baseList, selectedGenre, isSearchingMode) {
        if (isSearchingMode || selectedGenre == "ALL") {
            baseList
        } else {
            val target = selectedGenre.lowercase()
            baseList.filter { s ->
                (s.genre ?: "").lowercase().contains(target) ||
                    s.title.lowercase().contains(target) ||
                    s.titleFa.lowercase().contains(target) ||
                    (s.overview ?: "").lowercase().contains(target)
            }
        }
    }

    val displayList = remember(genreFiltered, selectedFilter) {
        when (selectedFilter) {
            "movies" -> genreFiltered.filter(isMovieItem)
            "series" -> genreFiltered.filter { !isMovieItem(it) }
            else -> genreFiltered
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.onSearchQueryChanged(it) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text(strings.searchPlaceholder, color = TviTextSecondary, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TviYellow) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = TviTextSecondary)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = TviSurface,
                unfocusedContainerColor = TviSurface,
                focusedBorderColor = TviYellow,
                unfocusedBorderColor = TviSurfaceBorder
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Media type filter pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "all" to strings.filterAll,
                "series" to strings.filterSeries,
                "movies" to strings.filterMovies
            ).forEach { (key, label) ->
                WebFilterPill(
                    label = label,
                    selected = selectedFilter == key,
                    onClick = { selectedFilter = key }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Genre filter pills (matching web)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GENRES_LIST.forEach { genre ->
                WebFilterPill(
                    label = if (genre == "ALL" && session.lang == "fa") strings.filterAll else genre,
                    selected = selectedGenre == genre,
                    onClick = { selectedGenre = genre }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isSearching || (exploreLoading && shows.isEmpty() && !isSearchingMode)) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = TviYellow)
            }
        } else if (!isSearchingMode && exploreError != null && shows.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(strings.loadFailed, color = Color(0xFFFF6B6B), fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.loadExplore() },
                        colors = ButtonDefaults.buttonColors(containerColor = TviYellow, contentColor = Color.Black)
                    ) {
                        Text(strings.retrySearch, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        } else if (searchMessage != null && displayList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(searchMessage.orEmpty(), color = TviTextSecondary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { viewModel.onSearchQueryChanged(query, forceRemote = false) }) {
                            Text(strings.retrySearch, color = Color.White, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { viewModel.onSearchQueryChanged(query, forceRemote = true) },
                            colors = ButtonDefaults.buttonColors(containerColor = TviYellow, contentColor = Color.Black)
                        ) {
                            Text(strings.searchTmdb, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else if (!isSearchingMode && selectedFilter == "all") {
            val topShows = remember(genreFiltered) { genreFiltered.filter { !isMovieItem(it) } }
            val trendingMovies = remember(genreFiltered) { genreFiltered.filter(isMovieItem) }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    ExploreSectionHeader(
                        title = strings.popularShows + if (showCounts) " (${topShows.size})" else "",
                        actionLabel = "${strings.seeAll} ›",
                        onAction = { selectedFilter = "series" }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(topShows.take(30), key = { it.id }) { show ->
                            HorizontalExploreCard(
                                show = show,
                                isFa = session.lang == "fa",
                                subColor = TviYellow,
                                subText = show.networkName ?: strings.filterSeries,
                                onClick = { onOpenShow(show.id) }
                            )
                        }
                    }
                }
                item {
                    ExploreSectionHeader(
                        title = strings.trendingMovies + if (showCounts) " (${trendingMovies.size})" else "",
                        actionLabel = "${strings.seeAll} ›",
                        onAction = onSeeAllMovies
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(trendingMovies.take(30), key = { it.id }) { movie ->
                            HorizontalExploreCard(
                                show = movie,
                                isFa = session.lang == "fa",
                                subColor = TviBlueAccent,
                                subText = movie.releaseYear?.toString() ?: (movie.networkName ?: strings.filterMovies),
                                onClick = { onOpenShow(movie.id) }
                            )
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(displayList, key = { it.id }) { show ->
                    ShowPosterCard(show = show, isFa = session.lang == "fa", onClick = { onOpenShow(show.id) })
                }
                if (isSearchingMode) {
                    item(span = { GridItemSpan(3) }) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(strings.missingTitleHint, color = TviTextSecondary, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(onClick = { viewModel.onSearchQueryChanged(query, forceRemote = true) }) {
                                Text(strings.searchTmdb, color = TviYellow, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreSectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            text = actionLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TviYellow,
            modifier = Modifier.clickable(onClick = onAction)
        )
    }
}

@Composable
private fun HorizontalExploreCard(
    show: ShowDto,
    isFa: Boolean,
    subColor: Color,
    subText: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(118.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(TviSurface)
            .border(1.dp, TviSurfaceBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = TviApiService.mediaUrl(show.posterPath),
            contentDescription = show.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .background(TviSurfaceBorder)
        )
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = if (isFa) show.titleFa.ifBlank { show.title } else show.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subText,
                fontSize = 10.sp,
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ShowPosterCard(show: ShowDto, isFa: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(TviSurface)
            .border(1.dp, TviSurfaceBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = TviApiService.mediaUrl(show.posterPath),
            contentDescription = show.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .background(TviSurfaceBorder)
        )
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = if (isFa) show.titleFa.ifBlank { show.title } else show.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = show.genre?.ifBlank { show.networkName ?: "" } ?: "",
                fontSize = 10.sp,
                color = TviTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
