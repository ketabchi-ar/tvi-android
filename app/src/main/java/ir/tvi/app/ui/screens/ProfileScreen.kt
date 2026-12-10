package ir.tvi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.tvi.app.BuildConfig
import ir.tvi.app.ui.TviViewModel
import ir.tvi.app.ui.stringsFor
import ir.tvi.app.ui.theme.TviBackground
import ir.tvi.app.ui.theme.TviSurface
import ir.tvi.app.ui.theme.TviTextSecondary
import ir.tvi.app.ui.theme.TviYellow

@Composable
fun ProfileScreen(
    viewModel: TviViewModel,
    onOpenShow: (Int) -> Unit = {}
) {
    val session by viewModel.session.collectAsState()
    val strings = stringsFor(session.lang)
    val otpSent by viewModel.otpSent.collectAsState()
    val authMessage by viewModel.authMessage.collectAsState()
    val userStats by viewModel.userStats.collectAsState()
    val watchedHistory by viewModel.watchedHistory.collectAsState()
    val mcpToken by viewModel.mcpToken.collectAsState()
    val clipboard = LocalClipboardManager.current

    var identifier by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var showWatchedDialog by remember { mutableStateOf(false) }
    var watchedTab by remember { mutableStateOf("series") }
    var showMcpDialog by remember { mutableStateOf(false) }

    LaunchedEffect(session.isAuthenticated, session.userId) {
        if (session.isAuthenticated) {
            viewModel.loadProfileStats()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(strings.accountTitle, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val isFa = session.lang == "fa"
            Button(
                onClick = { viewModel.setLanguage("fa") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFa) TviYellow else TviSurface,
                    contentColor = if (isFa) Color.Black else Color.White
                )
            ) {
                Text("فارسی")
            }
            Button(
                onClick = { viewModel.setLanguage("en") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isFa) TviYellow else TviSurface,
                    contentColor = if (!isFa) Color.Black else Color.White
                )
            ) {
                Text("English")
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (session.isAuthenticated) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TviSurface)
                    .padding(16.dp)
            ) {
                Text(session.username.ifBlank { session.userId }, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("User ID: ${session.userId}", color = TviTextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TviBackground)
                            .clickable {
                                watchedTab = "series"
                                viewModel.loadWatchedHistory()
                                showWatchedDialog = true
                            }
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("${userStats?.totalEpisodes ?: 0}", color = TviYellow, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(strings.statEpisodes, color = TviTextSecondary, fontSize = 11.sp)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TviBackground)
                            .clickable {
                                watchedTab = "movies"
                                viewModel.loadWatchedHistory()
                                showWatchedDialog = true
                            }
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("${userStats?.totalMovies ?: 0}", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(strings.statMovies, color = TviTextSecondary, fontSize = 11.sp)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TviBackground)
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("${userStats?.totalRatings ?: 0}", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(strings.statRatings, color = TviTextSecondary, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = viewModel::signOut,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.signOut)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TviSurface)
                    .padding(16.dp)
            ) {
                Text(strings.mcpCardTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(strings.mcpCardDesc, color = TviTextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        viewModel.loadMcpToken()
                        showMcpDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = TviYellow, contentColor = Color.Black)
                ) {
                    Text(strings.mcpCardBtn, fontWeight = FontWeight.Bold)
                }
            }

            val achs = userStats?.achievements.orEmpty()
            if (achs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(TviSurface)
                        .padding(16.dp)
                ) {
                    val unlockedCount = achs.count { it.unlocked }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.achievementsTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("$unlockedCount / ${achs.size}", color = TviYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    achs.sortedByDescending { if (it.unlocked) 101 else it.percent }.take(10).forEach { ach ->
                        val title = if (session.lang == "fa" && ach.titleFa.isNotBlank()) ach.titleFa else ach.title
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(TviBackground)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${ach.icon} $title", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                val statusText = if (ach.unlocked) strings.achievementsUnlocked else "${ach.current}/${ach.target} (${ach.remaining} ${strings.achievementsLeft})"
                                Text(statusText, color = if (ach.unlocked) Color(0xFF34D399) else TviYellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (ach.percent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
                                color = if (ach.unlocked) Color(0xFF34D399) else TviYellow,
                                trackColor = Color(0xFF232329)
                            )
                        }
                    }
                }
            }
        } else {
            OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(strings.identifierLabel) }
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (otpSent) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(strings.otpCodeLabel) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.verifyOtp(identifier, code) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = TviYellow, contentColor = Color.Black)
                ) {
                    Text(strings.verifyOtp, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = { viewModel.requestOtp(identifier) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = TviYellow, contentColor = Color.Black)
                ) {
                    Text(strings.sendOtp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (!authMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(authMessage.orEmpty(), color = TviYellow, fontSize = 13.sp)
        }
    }

    if (showWatchedDialog) {
        val series = watchedHistory?.series.orEmpty()
        val movies = watchedHistory?.movies.orEmpty()
        AlertDialog(
            onDismissRequest = { showWatchedDialog = false },
            containerColor = TviSurface,
            title = { Text(strings.watchedTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { watchedTab = "series" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (watchedTab == "series") TviYellow else TviBackground,
                                contentColor = if (watchedTab == "series") Color.Black else Color.White
                            )
                        ) {
                            Text("${strings.watchedSeriesTab} (${series.size})", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = { watchedTab = "movies" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (watchedTab == "movies") TviYellow else TviBackground,
                                contentColor = if (watchedTab == "movies") Color.Black else Color.White
                            )
                        ) {
                            Text("${strings.watchedMoviesTab} (${movies.size})", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        if (watchedTab == "series") {
                            if (series.isEmpty()) {
                                item {
                                    Text(strings.emptyWatchedSeries, color = TviTextSecondary, fontSize = 13.sp)
                                }
                            } else {
                                items(series) { item ->
                                    val title = if (session.lang == "fa" && item.titleFa.isNotBlank()) item.titleFa else item.title
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(TviBackground)
                                            .clickable {
                                                showWatchedDialog = false
                                                onOpenShow(item.showId)
                                            }
                                            .padding(10.dp)
                                    ) {
                                        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        val epInfo = if (item.totalEpisodes > 0) "${item.watchedEpisodes} / ${item.totalEpisodes}" else "${item.watchedEpisodes}"
                                        Text("$epInfo ${strings.statEpisodes}", color = TviYellow, fontSize = 12.sp)
                                    }
                                }
                            }
                        } else {
                            if (movies.isEmpty()) {
                                item {
                                    Text(strings.emptyWatchedMovies, color = TviTextSecondary, fontSize = 13.sp)
                                }
                            } else {
                                items(movies) { item ->
                                    val title = if (session.lang == "fa" && item.titleFa.isNotBlank()) item.titleFa else item.title
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(TviBackground)
                                            .clickable {
                                                showWatchedDialog = false
                                                onOpenShow(item.showId)
                                            }
                                            .padding(10.dp)
                                    ) {
                                        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        val meta = listOfNotNull(
                                            item.imdbRating?.let { "★ ${String.format("%.1f", it)}" },
                                            item.releaseYear?.toString()
                                        ).joinToString(" • ")
                                        if (meta.isNotBlank()) {
                                            Text(meta, color = Color(0xFF38BDF8), fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWatchedDialog = false }) {
                    Text(strings.cancelAction, color = TviYellow)
                }
            }
        )
    }

    if (showMcpDialog) {
        val mcpUrl = "${BuildConfig.API_BASE_URL}mcp"
        val tokenValue = mcpToken.orEmpty()
        AlertDialog(
            onDismissRequest = { showMcpDialog = false },
            containerColor = TviSurface,
            title = { Text(strings.mcpModalTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.mcpIntro, color = TviTextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(strings.mcpExample1, color = TviYellow, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(strings.mcpExample2, color = TviYellow, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(strings.mcpEndpointLabel, color = TviTextSecondary, fontSize = 11.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(TviBackground)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(mcpUrl, color = Color(0xFF38BDF8), fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        TextButton(onClick = { clipboard.setText(AnnotatedString(mcpUrl)) }) {
                            Text(strings.mcpCopy, color = TviYellow, fontSize = 11.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(strings.mcpTokenLabel, color = TviTextSecondary, fontSize = 11.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(TviBackground)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tokenValue.ifBlank { "..." }, color = Color(0xFF34D399), fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        TextButton(onClick = { if (tokenValue.isNotBlank()) clipboard.setText(AnnotatedString(tokenValue)) }) {
                            Text(strings.mcpCopy, color = TviYellow, fontSize = 11.sp)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.rotateMcpToken() }) {
                    Text(strings.mcpRotate, color = TviYellow)
                }
            },
            confirmButton = {
                TextButton(onClick = { showMcpDialog = false }) {
                    Text(strings.cancelAction)
                }
            }
        )
    }
}
