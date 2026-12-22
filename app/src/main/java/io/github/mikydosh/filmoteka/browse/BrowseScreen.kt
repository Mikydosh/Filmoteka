package io.github.mikydosh.filmoteka.browse

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import io.github.mikydosh.filmoteka.R
import io.github.mikydosh.filmoteka.core.browseViewModelFactory
import io.github.mikydosh.filmoteka.model.Category
import io.github.mikydosh.filmoteka.model.MediaItem
import io.github.mikydosh.filmoteka.model.MediaType
import kotlin.math.roundToInt
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun BrowseScreen(
    type: MediaType,
    modifier: Modifier = Modifier,
    viewModel: BrowseViewModel = viewModel(key = type.name, factory = browseViewModelFactory(type)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier) {
        PrimaryTabRow(selectedTabIndex = state.category.ordinal) {
            Category.entries.forEach { category ->
                Tab(
                    selected = state.category == category,
                    onClick = { viewModel.onCategorySelected(category) },
                    text = { Text(stringResource(category.labelRes(type)), maxLines = 1) },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        when {
            state.isLoading -> CenteredBox { CircularProgressIndicator() }
            state.hasError -> CenteredBox {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.browse_error))
                    Button(
                        onClick = viewModel::retry,
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text(stringResource(R.string.browse_retry))
                    }
                }
            }
            else -> MediaGrid(
                items = state.items,
                fullDate = state.category == Category.UPCOMING,
                isLoadingMore = state.isLoadingMore,
                onLoadMore = viewModel::loadMore,
            )
        }
    }
}

@Composable
private fun MediaGrid(items: List<MediaItem>, fullDate: Boolean, isLoadingMore: Boolean, onLoadMore: () -> Unit) {
    val gridState = rememberLazyGridState()
    // true, když zbývá do konce seznamu posledních pár položek
    val nearEnd by remember {
        derivedStateOf {
            val info = gridState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= info.totalItemsCount - 6
        }
    }
    LaunchedEffect(nearEnd, items.size) {
        if (nearEnd) onLoadMore()
    }

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(110.dp),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items) { item -> MediaTile(item, fullDate) }
        if (isLoadingMore) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CenteredBox { CircularProgressIndicator(Modifier.padding(16.dp)) }
            }
        }
    }
}

@Composable
private fun MediaTile(item: MediaItem, fullDate: Boolean) {
    Column {
        Card {
            AsyncImage(
                model = item.posterUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f),
            )
        }
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
        RatingBadge(item.rating, Modifier.padding(top = 4.dp))
        item.dateText(fullDate)?.let { date ->
            Text(
                text = date,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun RatingBadge(rating: Double, modifier: Modifier = Modifier) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    // 0 až 8 = červená -> zelená, 8 až 10 = zelená -> modrá
    val hue = (if (rating <= 8) rating * 10 else 70 + (rating - 8) * 35).toFloat()

    val container: Color
    val content: Color
    when {
        rating <= 0 -> {
            container = MaterialTheme.colorScheme.surfaceVariant
            content = MaterialTheme.colorScheme.onSurfaceVariant
        }
        dark -> {
            container = Color.hsv(hue, 0.55f, 0.55f) // tmavé pozadí
            content = Color.White   // světlý text
        }
        else -> {
            container = Color.hsv(hue, 0.4f, 0.92f) // světlé pozadí
            content = Color.Black  // tmavý text
        }
    }

    Surface(color = container, shape = RoundedCornerShape(8.dp), modifier = modifier) {
        Text(
            text = if (rating > 0) "${(rating * 10).roundToInt()} %" else "–",
            color = content,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun CenteredBox(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.padding(16.dp))
    }
}

// Rok, nebo celé datum
private fun MediaItem.dateText(full: Boolean): String? {
    val date = releaseDate?.takeIf { it.isNotBlank() } ?: return null
    if (!full) return date.take(4)
    return runCatching { LocalDate.parse(date).format(DateTimeFormatter.ofPattern("d. M. yyyy")) }
        .getOrDefault(date)
}

// Název záložky; "upcoming" se u filmů a seriálů jmenuje jinak
private fun Category.labelRes(type: MediaType): Int = when (this) {
    Category.POPULAR -> R.string.browse_popular
    Category.TOP_RATED -> R.string.browse_top_rated
    Category.UPCOMING ->
        if (type == MediaType.MOVIE) R.string.browse_upcoming_movie else R.string.browse_upcoming_tv
}