package ir.tvi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ir.tvi.app.data.remote.ShowDto
import ir.tvi.app.data.remote.TviApiService
import ir.tvi.app.ui.TviViewModel
import ir.tvi.app.ui.theme.TviSurface
import ir.tvi.app.ui.theme.TviSurfaceBorder
import ir.tvi.app.ui.theme.TviTextSecondary
import ir.tvi.app.ui.theme.TviYellow

@Composable
fun ExploreScreen(
    viewModel: TviViewModel,
    onOpenShow: (Int) -> Unit
) {
    val session by viewModel.session.collectAsState()
    val strings = ir.tvi.app.ui.stringsFor(session.lang)
    val query by viewModel.searchQuery.collectAsState()
    val shows by viewModel.shows.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val searchMessage by viewModel.searchMessage.collectAsState()

    val displayList = if (query.trim().length >= 2) searchResults else shows

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onSearchQueryChanged,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            placeholder = { Text(strings.searchPlaceholder, color = TviTextSecondary) },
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

        Spacer(modifier = Modifier.height(14.dp))

        if (isSearching) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = TviYellow)
            }
        } else if (searchMessage != null && displayList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(searchMessage.orEmpty(), color = TviTextSecondary, fontSize = 14.sp)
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
            }
        }
    }
}

@Composable
private fun ShowPosterCard(show: ShowDto, isFa: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(TviSurface)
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
