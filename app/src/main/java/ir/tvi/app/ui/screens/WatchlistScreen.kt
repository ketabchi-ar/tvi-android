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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import ir.tvi.app.ui.theme.TviSurface
import ir.tvi.app.ui.theme.TviTextSecondary
import ir.tvi.app.ui.theme.TviYellow

@Composable
fun WatchlistScreen(
    viewModel: TviViewModel,
    onOpenShow: (Int) -> Unit,
    onOpenList: (Int) -> Unit,
    onOpenAuth: () -> Unit = {}
) {
    val context = LocalContext.current
    val session by viewModel.session.collectAsState()
    val strings = ir.tvi.app.ui.stringsFor(session.lang)
    val watchlist by viewModel.watchlist.collectAsState()
    val userLists by viewModel.userLists.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingListId by remember { mutableStateOf<Int?>(null) }
    var deletingListId by remember { mutableStateOf<Int?>(null) }
    var deletingListTitle by remember { mutableStateOf("") }
    var newTitle by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }

    LaunchedEffect(session.userId) {
        viewModel.loadWatchlist()
    }

    if (!session.isAuthenticated) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = strings.signInForWatchlist,
                    color = TviTextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onOpenAuth,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TviYellow,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(strings.signInBtn, fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 0) TviYellow else TviSurface,
                    contentColor = if (selectedTab == 0) Color.Black else Color.White
                )
            ) {
                Text(strings.tabWatchlist, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { selectedTab = 1 },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 1) TviYellow else TviSurface,
                    contentColor = if (selectedTab == 1) Color.Black else Color.White
                )
            ) {
                Text(strings.tabLists, fontWeight = FontWeight.Bold)
            }
        }

        if (selectedTab == 0) {
            if (watchlist.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = strings.emptyWatchlist,
                        color = TviTextSecondary,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(watchlist) { item ->
                        val sid = item.showId ?: item.id ?: 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(TviSurface)
                                .clickable(enabled = sid > 0) { onOpenShow(sid) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = TviApiService.mediaUrl(item.posterPath),
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 56.dp, height = 84.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.titleFa?.ifBlank { item.title } ?: item.title.orEmpty(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.networkName ?: item.status ?: "",
                                    color = TviYellow,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = { showCreateDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = TviYellow, contentColor = Color.Black)
                    ) {
                        Text(strings.newListButton, fontWeight = FontWeight.Bold)
                    }
                }
                if (userLists.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(strings.emptyLists, color = TviTextSecondary, fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(userLists, key = { it.id }) { lst ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TviSurface)
                                    .clickable { onOpenList(lst.id) }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = (if (lst.isFavorite) "❤️ " else "") + lst.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${lst.itemCount} • ${android.net.Uri.decode(lst.sharePath)}",
                                        color = TviTextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                                IconButton(onClick = {
                                    val shareTarget = lst.shareUrl.ifBlank { "https://tvi.ir${lst.sharePath}" }
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${lst.title}\n$shareTarget")
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, strings.shareLink))
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = strings.shareLink, tint = TviYellow)
                                }
                                if (!lst.isFavorite) {
                                    IconButton(onClick = {
                                        editingListId = lst.id
                                        newTitle = lst.title
                                        newDesc = lst.description
                                        showCreateDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Rename", tint = Color(0xFF38BDF8))
                                    }
                                    IconButton(onClick = {
                                        deletingListId = lst.id
                                        deletingListTitle = lst.title
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF6B6B))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (deletingListId != null) {
        AlertDialog(
            onDismissRequest = { deletingListId = null },
            title = { Text("Delete List", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (deletingListTitle.isNotBlank()) {
                        "Are you sure you want to delete \"$deletingListTitle\"?"
                    } else {
                        "Are you sure you want to delete this list?"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val targetId = deletingListId
                        deletingListId = null
                        if (targetId != null) {
                            viewModel.deleteUserList(targetId)
                        }
                    }
                ) {
                    Text("Delete", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingListId = null }) {
                    Text(if (session.lang == "fa") "لغو" else "Cancel")
                }
            }
        )
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                editingListId = null
            },
            title = {
                Text(
                    if (editingListId != null) {
                        if (session.lang == "fa") "تغییر نام لیست" else "Rename List"
                    } else {
                        strings.createListTitle
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        singleLine = true,
                        label = { Text(strings.listTitleHint) }
                    )
                    OutlinedTextField(
                        value = newDesc,
                        onValueChange = { newDesc = it },
                        label = { Text(strings.listDescHint) }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTitle.isNotBlank()) {
                        val editId = editingListId
                        if (editId != null) {
                            viewModel.updateUserList(editId, newTitle, newDesc)
                        } else {
                            viewModel.createUserList(newTitle, newDesc)
                        }
                        newTitle = ""
                        newDesc = ""
                        editingListId = null
                        showCreateDialog = false
                    }
                }) {
                    Text(
                        if (editingListId != null) (if (session.lang == "fa") "ذخیره" else "Save") else strings.createAction,
                        color = TviYellow
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreateDialog = false
                    editingListId = null
                }) {
                    Text(strings.cancelAction)
                }
            }
        )
    }
}
