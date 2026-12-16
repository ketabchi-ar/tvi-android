package ir.tvi.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ir.tvi.app.analytics.AnalyticsTracker
import ir.tvi.app.ui.TviViewModel
import ir.tvi.app.ui.screens.ExploreScreen
import ir.tvi.app.ui.screens.ListDetailScreen
import ir.tvi.app.ui.screens.MoviesScreen
import ir.tvi.app.ui.screens.ProfileScreen
import ir.tvi.app.ui.screens.TitleDetailScreen
import ir.tvi.app.ui.screens.UpcomingScreen
import ir.tvi.app.ui.screens.WatchlistScreen
import ir.tvi.app.ui.stringsFor
import ir.tvi.app.ui.theme.TviBackground
import ir.tvi.app.ui.theme.TviSurfaceBorder
import ir.tvi.app.ui.theme.TviTagBg
import ir.tvi.app.ui.theme.TviTextLight
import ir.tvi.app.ui.theme.TviTextSecondary
import ir.tvi.app.ui.theme.TviTheme
import ir.tvi.app.ui.theme.TviYellow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TviTheme {
                val navController = rememberNavController()
                val vm: TviViewModel = viewModel()
                val session by vm.session.collectAsState()
                val shows by vm.shows.collectAsState()
                val watchlist by vm.watchlist.collectAsState()
                val showCounts by vm.showCatalogCounts.collectAsState()
                val strings = stringsFor(session.lang)
                val layoutDir = if (session.lang == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val mainTabRoutes = listOf("watchlist", "movies", "explore", "upcoming")
                val showTopHeader = currentRoute in mainTabRoutes || currentRoute == "profile"

                LaunchedEffect(currentRoute) {
                    if (!currentRoute.isNullOrBlank()) {
                        AnalyticsTracker.logScreen(currentRoute)
                    }
                }

                LaunchedEffect(intent?.data) {
                    val data = intent?.data ?: return@LaunchedEffect
                    val segs = data.pathSegments
                    if (segs.size == 2) {
                        val u = Uri.encode(segs[0])
                        val s = Uri.encode(segs[1])
                        navController.navigate("listByPath/$u/$s")
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                    Scaffold(
                        containerColor = TviBackground,
                        topBar = {
                            if (showTopHeader) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(TviBackground)
                                        .statusBarsPadding()
                                ) {
                                    // Brand Bar (matching web .brand-bar)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (currentRoute == "profile") {
                                                IconButton(
                                                    onClick = { navController.popBackStack() },
                                                    modifier = Modifier.padding(end = 4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                        contentDescription = null,
                                                        tint = Color.White
                                                    )
                                                }
                                            }
                                            Text(
                                                text = buildAnnotatedString {
                                                    withStyle(SpanStyle(color = TviYellow, fontWeight = FontWeight.Black)) {
                                                        append("TV")
                                                    }
                                                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Black)) {
                                                        append("I")
                                                    }
                                                },
                                                fontSize = 24.sp,
                                                letterSpacing = 1.sp,
                                                modifier = Modifier.clickable {
                                                    navController.navigate("explore") {
                                                        popUpTo("explore") { inclusive = false }
                                                        launchSingleTop = true
                                                    }
                                                }
                                            )
                                        }

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Quick Language Pill
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .background(TviTagBg)
                                                    .clickable {
                                                        vm.setLanguage(if (session.lang == "fa") "en" else "fa")
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = if (session.lang == "fa") "FA" else "EN",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TviTextLight
                                                )
                                            }

                                            // User / Sign In Badge (matching web .user-badge)
                                            val badgeLabel = if (session.isAuthenticated) {
                                                "@${session.username.ifBlank { strings.navProfile }}"
                                            } else {
                                                strings.signInBadge
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .background(if (currentRoute == "profile") TviYellow else TviTagBg)
                                                    .clickable {
                                                        if (currentRoute != "profile") {
                                                            navController.navigate("profile") { launchSingleTop = true }
                                                        }
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = badgeLabel,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (currentRoute == "profile") Color.Black else TviYellow
                                                )
                                            }
                                        }
                                    }

                                    // Web-style Top Tabs (.tabs-nav)
                                    val tabs = listOf(
                                        "watchlist" to strings.navWatchlistTab,
                                        "movies" to strings.navMoviesTab,
                                        "explore" to strings.navExploreTab,
                                        "upcoming" to strings.navUpcomingTab
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .padding(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                                    ) {
                                        tabs.forEach { (route, label) ->
                                            TopWebTab(
                                                label = label,
                                                selected = currentRoute == route,
                                                onClick = {
                                                    navController.navigate(route) {
                                                        launchSingleTop = true
                                                    }
                                                }
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = TviSurfaceBorder, thickness = 1.dp)

                                    // Sub-header controls (.sub-controls)
                                    if (currentRoute in mainTabRoutes) {
                                        val pillText = when (currentRoute) {
                                            "watchlist" -> strings.pillWatchNext
                                            "movies" -> strings.pillMovies
                                            "upcoming" -> strings.pillUpcoming
                                            else -> strings.pillDiscover
                                        }
                                        val summaryText = when (currentRoute) {
                                            "watchlist" -> if (session.isAuthenticated) "${watchlist.size} ${strings.titlesCount}" else ""
                                            "explore" -> if (showCounts && shows.isNotEmpty()) "${shows.size} ${strings.titlesCount}" else ""
                                            else -> ""
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(TviTagBg)
                                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                                            ) {
                                                Text(
                                                    text = pillText,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TviTextLight
                                                )
                                            }
                                            if (summaryText.isNotEmpty()) {
                                                Text(
                                                    text = summaryText,
                                                    fontSize = 12.sp,
                                                    color = TviTextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ) { padding ->
                        NavHost(
                            navController = navController,
                            startDestination = "explore",
                            modifier = Modifier.padding(padding)
                        ) {
                            composable("watchlist") {
                                WatchlistScreen(
                                    viewModel = vm,
                                    onOpenShow = { id -> navController.navigate("detail/$id") },
                                    onOpenList = { listId -> navController.navigate("list/$listId") },
                                    onOpenAuth = { navController.navigate("profile") { launchSingleTop = true } }
                                )
                            }
                            composable("movies") {
                                MoviesScreen(
                                    viewModel = vm,
                                    onOpenShow = { id -> navController.navigate("detail/$id") },
                                    onRequireAuth = { navController.navigate("profile") { launchSingleTop = true } }
                                )
                            }
                            composable("explore") {
                                ExploreScreen(
                                    viewModel = vm,
                                    onOpenShow = { id -> navController.navigate("detail/$id") },
                                    onSeeAllMovies = { navController.navigate("movies") { launchSingleTop = true } }
                                )
                            }
                            composable("upcoming") {
                                UpcomingScreen(
                                    viewModel = vm,
                                    onOpenShow = { id -> navController.navigate("detail/$id") }
                                )
                            }
                            composable(
                                route = "list/{listId}",
                                arguments = listOf(navArgument("listId") { type = NavType.IntType })
                            ) { backStack ->
                                val lid = backStack.arguments?.getInt("listId") ?: 0
                                ListDetailScreen(
                                    listId = lid,
                                    viewModel = vm,
                                    onOpenShow = { id -> navController.navigate("detail/$id") },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(
                                route = "listByPath/{username}/{slug}",
                                arguments = listOf(
                                    navArgument("username") { type = NavType.StringType },
                                    navArgument("slug") { type = NavType.StringType }
                                )
                            ) { backStack ->
                                val uname = Uri.decode(backStack.arguments?.getString("username").orEmpty())
                                val slug = Uri.decode(backStack.arguments?.getString("slug").orEmpty())
                                ListDetailScreen(
                                    username = uname,
                                    slug = slug,
                                    viewModel = vm,
                                    onOpenShow = { id -> navController.navigate("detail/$id") },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("profile") {
                                ProfileScreen(
                                    viewModel = vm,
                                    onOpenShow = { id -> navController.navigate("detail/$id") }
                                )
                            }
                            composable(
                                route = "detail/{showId}",
                                arguments = listOf(navArgument("showId") { type = NavType.IntType })
                            ) { backStack ->
                                val showId = backStack.arguments?.getInt("showId") ?: 0
                                TitleDetailScreen(
                                    showId = showId,
                                    viewModel = vm,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopWebTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(IntrinsicSize.Max)
            .clickable(onClick = onClick)
            .padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else TviTextSecondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                .background(if (selected) TviYellow else Color.Transparent)
        )
    }
}
