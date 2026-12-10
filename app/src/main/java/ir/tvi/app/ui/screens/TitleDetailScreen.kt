package ir.tvi.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ir.tvi.app.data.remote.TviApiService
import ir.tvi.app.ui.TviViewModel
import ir.tvi.app.ui.theme.TviBackground
import ir.tvi.app.ui.theme.TviSurface
import ir.tvi.app.ui.theme.TviTextSecondary
import ir.tvi.app.ui.theme.TviYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TitleDetailScreen(
    showId: Int,
    viewModel: TviViewModel,
    onBack: () -> Unit
) {
    val session by viewModel.session.collectAsState()
    val strings = ir.tvi.app.ui.stringsFor(session.lang)
    val isFa = session.lang == "fa"
    val show by viewModel.selectedShow.collectAsState()
    val userLists by viewModel.userLists.collectAsState()
    val actionMessage by viewModel.actionMessage.collectAsState()
    var showListPicker by remember { mutableStateOf(false) }
    var newListTitle by remember { mutableStateOf("") }

    LaunchedEffect(showId) {
        viewModel.loadShowDetail(showId)
        if (session.isAuthenticated) {
            viewModel.loadUserLists()
        }
    }

    Scaffold(
        containerColor = TviBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isFa) show?.titleFa?.ifBlank { show?.title } ?: show?.title ?: strings.detailsFallback
                        else show?.title ?: strings.detailsFallback
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TviBackground)
            )
        }
    ) { padding ->
        val current = show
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = TviApiService.mediaUrl(current.backdropPath?.ifBlank { current.posterPath } ?: current.posterPath),
                    contentDescription = current.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    if (isFa) current.titleFa.ifBlank { current.title } else current.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                if (isFa && current.titleFa.isNotBlank() && current.title != current.titleFa) {
                    Text(current.title, color = TviTextSecondary, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = listOfNotNull(current.genre, current.networkName, current.status)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    color = TviYellow,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = (if (isFa) current.overviewFa.ifBlank { current.overview.orEmpty() } else current.overview.orEmpty())
                        .ifBlank { strings.noOverview },
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.toggleFavorite(current.id) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2B1620),
                            contentColor = Color(0xFFFF6B9D)
                        )
                    ) {
                        Text("❤️ ${strings.favoriteButton}", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showListPicker = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("📌 ${strings.addToList}", color = TviYellow, fontWeight = FontWeight.Bold)
                    }
                }
                if (!actionMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(actionMessage.orEmpty(), color = TviYellow, fontSize = 13.sp)
                }
                if (showListPicker) {
                    AlertDialog(
                        onDismissRequest = { showListPicker = false },
                        title = { Text(strings.addToList) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!session.isAuthenticated) {
                                    Text(strings.signInForWatchlist, color = TviTextSecondary)
                                } else {
                                    userLists.forEach { lst ->
                                        Text(
                                            text = (if (lst.isFavorite) "❤️ " else "• ") + "${lst.title} (${lst.itemCount})",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    viewModel.addToCustomList(lst.id, current.id)
                                                    showListPicker = false
                                                }
                                                .padding(vertical = 8.dp, horizontal = 10.dp),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    OutlinedTextField(
                                        value = newListTitle,
                                        onValueChange = { newListTitle = it },
                                        singleLine = true,
                                        label = { Text(strings.listTitleHint) }
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            if (session.isAuthenticated && newListTitle.isNotBlank()) {
                                TextButton(onClick = {
                                    viewModel.createUserList(newListTitle, "", addShowId = current.id)
                                    newListTitle = ""
                                    showListPicker = false
                                }) {
                                    Text(strings.createAction, color = TviYellow)
                                }
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showListPicker = false }) {
                                Text(strings.cancelAction)
                            }
                        }
                    )
                }
                if (current.episodes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Text("${strings.episodesLabel} (${current.episodes.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    current.episodes.take(30).forEach { ep ->
                        Text(
                            text = "S${ep.seasonNumber}E${ep.episodeNumber} • ${ep.title}",
                            color = TviTextSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
