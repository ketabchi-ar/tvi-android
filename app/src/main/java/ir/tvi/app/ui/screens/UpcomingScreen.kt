package ir.tvi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import ir.tvi.app.data.remote.TviApiService
import ir.tvi.app.data.remote.UpcomingItemDto
import ir.tvi.app.ui.TviViewModel
import ir.tvi.app.ui.stringsFor
import ir.tvi.app.ui.theme.TviSurface
import ir.tvi.app.ui.theme.TviSurfaceBorder
import ir.tvi.app.ui.theme.TviTagBg
import ir.tvi.app.ui.theme.TviTextLight
import ir.tvi.app.ui.theme.TviTextSecondary
import ir.tvi.app.ui.theme.TviYellow

@Composable
fun UpcomingScreen(
    viewModel: TviViewModel,
    onOpenShow: (Int) -> Unit
) {
    val session by viewModel.session.collectAsState()
    val strings = stringsFor(session.lang)
    val upcoming by viewModel.upcoming.collectAsState()
    val loading by viewModel.upcomingLoading.collectAsState()

    LaunchedEffect(session.userId) {
        viewModel.loadUpcoming()
    }

    val data = upcoming
    if (loading && data == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = TviYellow)
        }
        return
    }

    val hasAny = data != null && (data.today.isNotEmpty() || data.thisWeek.isNotEmpty() || data.later.isNotEmpty())
    if (!hasAny) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(strings.emptyUpcoming, color = TviTextSecondary, fontSize = 14.sp)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (data!!.today.isNotEmpty()) {
            item { UpcomingSectionHeader(strings.upcomingToday) }
            items(data.today, key = { "t_${it.showId}_${it.episodeId ?: it.airDate}" }) { item ->
                UpcomingScheduleCard(item, strings.airsLabel) { onOpenShow(item.showId) }
            }
        }
        if (data.thisWeek.isNotEmpty()) {
            item { UpcomingSectionHeader(strings.upcomingWeek) }
            items(data.thisWeek, key = { "w_${it.showId}_${it.episodeId ?: it.airDate}" }) { item ->
                UpcomingScheduleCard(item, strings.airsLabel) { onOpenShow(item.showId) }
            }
        }
        if (data.later.isNotEmpty()) {
            item { UpcomingSectionHeader(strings.upcomingLater) }
            items(data.later, key = { "l_${it.showId}_${it.episodeId ?: it.airDate}" }) { item ->
                UpcomingScheduleCard(item, strings.airsLabel) { onOpenShow(item.showId) }
            }
        }
    }
}

@Composable
private fun UpcomingSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 15.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
private fun UpcomingScheduleCard(
    item: UpcomingItemDto,
    airsLabel: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TviSurface)
            .border(1.dp, TviSurfaceBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = TviApiService.mediaUrl(item.posterPath),
            contentDescription = item.showTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(75.dp)
                .height(110.dp)
                .background(TviSurfaceBorder)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(TviTagBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = item.showTitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!item.networkName.isNullOrBlank()) {
                    Text(
                        text = item.networkName,
                        fontSize = 11.sp,
                        color = TviTextSecondary,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            val epLabel = if (item.seasonNumber > 0 || item.episodeNumber > 0) {
                "S${item.seasonNumber.toString().padStart(2, '0')} | E${item.episodeNumber.toString().padStart(2, '0')} • ${item.episodeTitle}"
            } else {
                item.episodeTitle.ifBlank { item.showTitle }
            }
            Text(
                text = epLabel,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TviTextLight,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            val dateOnly = item.airDate.substringBefore(" ").ifBlank { "TBA" }
            Text(
                text = "$airsLabel $dateOnly",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TviYellow
            )
        }
    }
}
