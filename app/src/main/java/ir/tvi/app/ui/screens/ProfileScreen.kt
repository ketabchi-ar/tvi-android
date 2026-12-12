package ir.tvi.app.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import ir.tvi.app.BuildConfig
import ir.tvi.app.ui.TviViewModel
import ir.tvi.app.ui.stringsFor
import ir.tvi.app.ui.theme.TviBackground
import ir.tvi.app.ui.theme.TviSurface
import ir.tvi.app.ui.theme.TviTextSecondary
import ir.tvi.app.ui.theme.TviYellow
import java.io.File
import java.io.FileOutputStream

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
    val usernameCheck by viewModel.usernameCheck.collectAsState()
    val usernameSaveError by viewModel.usernameSaveError.collectAsState()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var identifier by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var showWatchedDialog by remember { mutableStateOf(false) }
    var watchedTab by remember { mutableStateOf("series") }
    var showMcpDialog by remember { mutableStateOf(false) }
    var showShareStatsDialog by remember { mutableStateOf(false) }
    var shareTemplateIdx by remember { mutableIntStateOf(0) }
    var showEditUsernameDialog by remember { mutableStateOf(false) }
    var editUsernameInput by remember { mutableStateOf("") }
    var showStatUsername by remember { mutableStateOf(true) }
    var showStatWatchTime by remember { mutableStateOf(true) }
    var showStatMovies by remember { mutableStateOf(true) }
    var showStatEpisodes by remember { mutableStateOf(true) }
    var showStatBrand by remember { mutableStateOf(true) }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "@${session.username.ifBlank { session.userId }.removePrefix("@")}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            editUsernameInput = session.username.removePrefix("@")
                            viewModel.clearUsernameState()
                            showEditUsernameDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 32.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(strings.editUsername, color = TviYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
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

            // Story Share Stats Card directly on Profile
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF16161D), Color(0xFF1C1A12))))
                    .border(1.dp, Color(0x47FFD400), RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("@${session.username.ifBlank { session.userId }}", color = TviTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("TVI", color = TviYellow, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    val daysCount = (userStats?.totalMinutes ?: 0) / 1440
                    Text(
                        "${userStats?.totalMovies ?: 0} ${strings.statMovies} • ${userStats?.totalEpisodes ?: 0} ${strings.statEpisodes} • $daysCount d",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showShareStatsDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = TviYellow, contentColor = Color.Black)
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Share Stats",
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.shareStatsBtn, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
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

    if (showEditUsernameDialog) {
        AlertDialog(
            onDismissRequest = { showEditUsernameDialog = false },
            containerColor = TviSurface,
            title = { Text(strings.editUsername, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.usernameHint, color = TviTextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = editUsernameInput,
                        onValueChange = {
                            editUsernameInput = it.lowercase().replace(" ", "")
                            viewModel.checkUsernameAvailability(editUsernameInput)
                        },
                        prefix = { Text("@", color = TviYellow, fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val check = usernameCheck
                    if (!usernameSaveError.isNullOrBlank()) {
                        Text(usernameSaveError ?: "", color = Color(0xFFFF6B6B), fontSize = 12.sp)
                    } else if (check != null && editUsernameInput.isNotBlank()) {
                        Text(
                            text = if (check.available) "✓ @${check.username}" else (check.error ?: "Unavailable"),
                            color = if (check.available) Color(0xFF34D399) else Color(0xFFFF6B6B),
                            fontSize = 12.sp
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditUsernameDialog = false }) {
                    Text(strings.cancelAction)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateUsername(editUsernameInput) {
                            showEditUsernameDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TviYellow, contentColor = Color.Black)
                ) {
                    Text(strings.saveAction, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showShareStatsDialog) {
        val uname = session.username.ifBlank { session.userId }.removePrefix("@")
        val moviesCnt = userStats?.totalMovies ?: 0
        val epsCnt = userStats?.totalEpisodes ?: 0
        val minsCnt = userStats?.totalMinutes ?: 0
        val daysCnt = minsCnt / 1440
        val hoursCnt = minsCnt / 60

        val cardBg = when (shareTemplateIdx) {
            1 -> Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF090D16)))
            2 -> Brush.verticalGradient(listOf(Color(0xFF1A0A0E), Color(0xFF120D10), Color(0xFF09090B)))
            3 -> Brush.verticalGradient(listOf(Color(0x22FFFFFF), Color(0x11000000)))
            else -> Brush.verticalGradient(listOf(Color(0xFF0B0B0E), Color(0xFF16161D)))
        }

        AlertDialog(
            onDismissRequest = { showShareStatsDialog = false },
            containerColor = TviSurface,
            title = { Text(strings.shareStatsTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            0 to strings.tplDark,
                            1 to strings.tplGlass,
                            2 to strings.tplCinema,
                            3 to strings.tplTransparent
                        ).forEach { (idx, label) ->
                            Button(
                                onClick = { shareTemplateIdx = idx },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (shareTemplateIdx == idx) TviYellow else TviBackground,
                                    contentColor = if (shareTemplateIdx == idx) Color.Black else Color.White
                                )
                            ) {
                                Text(label, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            Triple("@", showStatUsername) { showStatUsername = !showStatUsername },
                            Triple("Time", showStatWatchTime) { showStatWatchTime = !showStatWatchTime },
                            Triple("Movies", showStatMovies) { showStatMovies = !showStatMovies },
                            Triple("Eps", showStatEpisodes) { showStatEpisodes = !showStatEpisodes },
                            Triple("TVI", showStatBrand) { showStatBrand = !showStatBrand }
                        ).forEach { (lbl, enabled, toggle) ->
                            Button(
                                onClick = toggle,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (enabled) Color(0xFF2B2B36) else TviBackground,
                                    contentColor = if (enabled) TviYellow else TviTextSecondary
                                )
                            ) {
                                Text(lbl, fontSize = 9.sp, maxLines = 1)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .aspectRatio(9f / 16f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardBg)
                            .border(
                                width = if (shareTemplateIdx == 2) 2.dp else 1.dp,
                                color = if (shareTemplateIdx == 3) Color(0x44FFFFFF) else if (shareTemplateIdx == 1) Color(0x33FFFFFF) else Color(0x66FFD400),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                if (showStatBrand) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("TVI", color = TviYellow, fontWeight = FontWeight.Black, fontSize = 18.sp)
                                        Text("tvi.ir", color = TviTextSecondary, fontSize = 10.sp)
                                    }
                                }
                            }
                            Column {
                                if (showStatUsername) {
                                    Text("@$uname", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                                if (showStatWatchTime) {
                                    Text("$daysCnt", color = TviYellow, fontWeight = FontWeight.Black, fontSize = 40.sp)
                                    Text("${hoursCnt}h", color = TviTextSecondary, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    if (showStatMovies) {
                                        Column {
                                            Text("$moviesCnt", color = Color(0xFF38BDF8), fontWeight = FontWeight.Black, fontSize = 22.sp)
                                            Text(strings.statMovies, color = TviTextSecondary, fontSize = 10.sp)
                                        }
                                    }
                                    if (showStatEpisodes) {
                                        Column {
                                            Text("$epsCnt", color = Color(0xFF34D399), fontWeight = FontWeight.Black, fontSize = 22.sp)
                                            Text(strings.statEpisodes, color = TviTextSecondary, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                            if (showStatBrand) {
                                Text("Tracked with TVI", color = TviTextSecondary, fontSize = 10.sp)
                            } else {
                                Spacer(modifier = Modifier.height(1.dp))
                            }
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showShareStatsDialog = false }) {
                    Text(strings.cancelAction)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val bmp = renderStoryStatsBitmap(
                            tplIdx = shareTemplateIdx,
                            username = uname,
                            moviesCount = moviesCnt,
                            episodesCount = epsCnt,
                            daysCount = daysCnt,
                            hoursCount = hoursCnt,
                            showUsername = showStatUsername,
                            showWatchTime = showStatWatchTime,
                            showMovies = showStatMovies,
                            showEpisodes = showStatEpisodes,
                            showBrand = showStatBrand
                        )
                        val sharedDir = File(context.cacheDir, "shared").apply { mkdirs() }
                        val outFile = File(sharedDir, "tvi_story_${shareTemplateIdx + 1}.png")
                        FileOutputStream(outFile).use { fos ->
                            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
                        }
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, strings.shareStatsTitle))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TviYellow, contentColor = Color.Black)
                ) {
                    Text(strings.shareAction, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

private fun renderStoryStatsBitmap(
    tplIdx: Int,
    username: String,
    moviesCount: Int,
    episodesCount: Int,
    daysCount: Int,
    hoursCount: Int,
    showUsername: Boolean = true,
    showWatchTime: Boolean = true,
    showMovies: Boolean = true,
    showEpisodes: Boolean = true,
    showBrand: Boolean = true
): Bitmap {
    val w = 1080
    val h = 1920
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    val isTransparent = tplIdx == 3
    if (!isTransparent) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (tplIdx) {
            1 -> bgPaint.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), intArrayOf(0xFF0F172A.toInt(), 0xFF1E1B4B.toInt(), 0xFF090D16.toInt()), null, Shader.TileMode.CLAMP)
            2 -> bgPaint.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), intArrayOf(0xFF1A0A0E.toInt(), 0xFF120D10.toInt(), 0xFF09090B.toInt()), null, Shader.TileMode.CLAMP)
            else -> bgPaint.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), intArrayOf(0xFF0B0B0E.toInt(), 0xFF16161D.toInt()), null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFD400.toInt() }
        if (tplIdx == 0) {
            canvas.drawRect(0f, 0f, w.toFloat(), 22f, accentPaint)
            canvas.drawRect(0f, (h - 22).toFloat(), w.toFloat(), h.toFloat(), accentPaint)
        } else if (tplIdx == 1) {
            val glassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x14FFFFFF }
            canvas.drawRoundRect(RectF(70f, 220f, (w - 70).toFloat(), (h - 220).toFloat()), 48f, 48f, glassPaint)
        } else {
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x73FFD400
                style = Paint.Style.STROKE
                strokeWidth = 6f
            }
            canvas.drawRect(48f, 48f, (w - 48).toFloat(), (h - 48).toFloat(), borderPaint)
        }
    }

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    if (isTransparent) {
        textPaint.setShadowLayer(18f, 0f, 4f, 0xCC000000.toInt())
    }
    textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

    if (showBrand) {
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.color = 0xFFFFD400.toInt()
        textPaint.textSize = 68f
        canvas.drawText("TVI", (w - 84).toFloat(), 140f, textPaint)
        textPaint.color = if (isTransparent) 0xFFE4E4E7.toInt() else 0xFF94A3B8.toInt()
        textPaint.textSize = 28f
        canvas.drawText("tvi.ir", (w - 84).toFloat(), 182f, textPaint)
    }

    textPaint.textAlign = Paint.Align.LEFT
    if (showUsername) {
        textPaint.color = if (isTransparent) 0xFFFFD400.toInt() else 0xFF94A3B8.toInt()
        textPaint.textSize = 32f
        canvas.drawText("WATCH REPORT", 96f, 340f, textPaint)
        textPaint.color = 0xFFFFFFFF.toInt()
        textPaint.textSize = 72f
        canvas.drawText("@$username", 96f, 425f, textPaint)
    }

    var cursorY = 760f
    if (showWatchTime) {
        textPaint.color = 0xFFFFD400.toInt()
        textPaint.textSize = 210f
        canvas.drawText("$daysCount", 96f, cursorY, textPaint)
        textPaint.color = 0xFFE4E4E7.toInt()
        textPaint.textSize = 44f
        canvas.drawText("DAYS WATCHED ($hoursCount HOURS)", 96f, cursorY + 70f, textPaint)
        cursorY = 1140f
    } else {
        cursorY = 820f
    }

    if (showMovies) {
        textPaint.color = 0xFF38BDF8.toInt()
        textPaint.textSize = 132f
        canvas.drawText("$moviesCount", 96f, cursorY, textPaint)
        textPaint.color = if (isTransparent) 0xFFE4E4E7.toInt() else 0xFFA1A1AA.toInt()
        textPaint.textSize = 36f
        canvas.drawText("MOVIES", 96f, cursorY + 60f, textPaint)
    }

    if (showEpisodes) {
        val epX = if (showMovies) 560f else 96f
        textPaint.color = 0xFF34D399.toInt()
        textPaint.textSize = 132f
        canvas.drawText("$episodesCount", epX, cursorY, textPaint)
        textPaint.color = if (isTransparent) 0xFFE4E4E7.toInt() else 0xFFA1A1AA.toInt()
        textPaint.textSize = 36f
        canvas.drawText("EPISODES", epX, cursorY + 60f, textPaint)
    }

    if (showBrand) {
        textPaint.color = if (isTransparent) 0xFFD4D4D8.toInt() else 0xFF71717A.toInt()
        textPaint.textSize = 30f
        canvas.drawText("Tracked with TVI • Movies & TV Series", 96f, (h - 110).toFloat(), textPaint)
    }
    return bmp
}
