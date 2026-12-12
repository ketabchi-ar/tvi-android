package ir.tvi.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ir.tvi.app.data.remote.TviApiService
import ir.tvi.app.ui.TviViewModel
import ir.tvi.app.ui.stringsFor
import ir.tvi.app.ui.theme.TviBackground
import ir.tvi.app.ui.theme.TviSurface
import ir.tvi.app.ui.theme.TviTextSecondary
import ir.tvi.app.ui.theme.TviYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListDetailScreen(
    listId: Int? = null,
    username: String? = null,
    slug: String? = null,
    viewModel: TviViewModel,
    onOpenShow: (Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val session by viewModel.session.collectAsState()
    val strings = stringsFor(session.lang)
    val detail by viewModel.selectedList.collectAsState()
    val isFa = session.lang == "fa"

    LaunchedEffect(listId, username, slug) {
        if (listId != null && listId > 0) {
            viewModel.loadListDetail(listId)
        } else if (!username.isNullOrBlank() && !slug.isNullOrBlank()) {
            viewModel.loadListByPath(username, slug)
        }
    }

    Scaffold(
        containerColor = TviBackground,
        topBar = {
            TopAppBar(
                title = { Text(detail?.title ?: strings.detailsFallback) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    detail?.let { lst ->
                        if (lst.shareUrl.isNotBlank()) {
                            IconButton(onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${lst.title}\n${lst.shareUrl}")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, strings.shareLink))
                            }) {
                                Icon(Icons.Default.Share, contentDescription = strings.shareLink, tint = TviYellow)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TviBackground)
            )
        }
    ) { padding ->
        val current = detail
        if (current == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = TviYellow)
            }
        } else {
            val isOwner = session.isAuthenticated && session.userId == current.userId
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(TviSurface)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = (if (current.isFavorite) "❤️ " else "") + current.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "@${current.username} • ${android.net.Uri.decode(current.sharePath)}",
                            color = TviYellow,
                            fontSize = 12.sp
                        )
                        if (current.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(current.description, color = TviTextSecondary, fontSize = 13.sp)
                        }
                    }
                }
                if (current.items.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(strings.emptyListItems, color = TviTextSecondary, fontSize = 14.sp)
                        }
                    }
                } else {
                    items(current.items, key = { it.id }) { show ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(TviSurface)
                                .clickable { onOpenShow(show.id) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = TviApiService.mediaUrl(show.posterPath),
                                contentDescription = show.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 52.dp, height = 78.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isFa) show.titleFa.ifBlank { show.title } else show.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = listOfNotNull(show.genre, show.networkName)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • "),
                                    color = TviTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            if (isOwner) {
                                IconButton(onClick = { viewModel.removeFromCustomList(current.id, show.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color(0xFFFF6B6B))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
