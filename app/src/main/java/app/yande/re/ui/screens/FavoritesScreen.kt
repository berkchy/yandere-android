package app.yande.re.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import app.yande.re.model.FavoritePost
import app.yande.re.ui.components.AppHeaderBar
import app.yande.re.ui.theme.AppFeed
import app.yande.re.ui.theme.AppSpacing

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun FavoritesScreen(
    favorites: List<FavoritePost>,
    onPostClick: (FavoritePost) -> Unit,
    onRemove: (Long) -> Unit,
    onTagClick: (String) -> Unit,
    onDownloadsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRefresh: () -> Unit,
    isRefreshInProgress: Boolean,
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope
) {
    var pullRefreshing by remember { mutableStateOf(false) }
    val pullRefreshState = rememberPullToRefreshState()
    LaunchedEffect(isRefreshInProgress) {
        if (!isRefreshInProgress) pullRefreshing = false
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // Same shared header as Explore (logo, height, tone, padding) so
        // switching tabs never makes the top-left element jump.
        topBar = {
            AppHeaderBar(title = "Favorites") {
                IconButton(onClick = onDownloadsClick) { Icon(Icons.Filled.Download, contentDescription = "Downloads") }
                IconButton(onClick = onSettingsClick) { Icon(Icons.Rounded.Settings, contentDescription = "Settings") }
            }
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = pullRefreshing,
            onRefresh = {
                pullRefreshing = true
                onRefresh()
            },
            state = pullRefreshState,
            indicator = { indicatorState, refreshing ->
                PullToRefreshDefaults.Indicator(
                    state = indicatorState,
                    isRefreshing = refreshing,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
        if (favorites.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Small, Alignment.CenterVertically),
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(AppSpacing.ExtraLarge)
            ) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                        Icon(
                            Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(AppSpacing.Large).size(32.dp)
                        )
                    }
                    Text("No favorites yet", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Tap the heart on any post in Explore to save it here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(160.dp),
            contentPadding = PaddingValues(AppFeed.Padding),
            verticalItemSpacing = AppFeed.Spacing,
            horizontalArrangement = Arrangement.spacedBy(AppFeed.Spacing),
            modifier = Modifier.fillMaxSize().clipToBounds()
        ) {
            items(favorites, key = { it.id }) { fav ->
                with(sharedTransitionScope) {
                    Card(
                        onClick = { onPostClick(fav) },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .sharedBounds(
                                sharedContentState = rememberSharedContentState(key = "post-${fav.id}"),
                                animatedVisibilityScope = animatedVisibilityScope
                            )
                            .animateItem()
                    ) {
                        Box {
                            val ratio = if (fav.width > 0 && fav.height > 0) fav.width.toFloat() / fav.height.toFloat() else 1f
                            AsyncImage(
                                model = fav.previewUrl ?: fav.sampleUrl ?: fav.fileUrl,
                                contentDescription = "Favorite ${fav.id}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().aspectRatio(ratio.coerceIn(0.7f, 1.5f))
                            )
                            IconButton(onClick = { onRemove(fav.id) }, modifier = Modifier.align(Alignment.TopEnd).padding(AppSpacing.ExtraSmall)) {
                                // Same fixed tonal chip as the favorite heart
                                // on Explore cards: legible on any artwork.
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.92f),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    shape = CircleShape,
                                    shadowElevation = 2.dp,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove favorite", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(7.dp).size(18.dp))
                                }
                            }
                        }
                        Column(Modifier.padding(horizontal = AppSpacing.Medium, vertical = AppSpacing.Small)) {
                            Text("Post #${fav.id}", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${fav.rating.uppercase()} • ${fav.score}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        }
        }
    }
}
