package app.yande.re.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import app.yande.re.model.Post
import app.yande.re.ui.FeedLayout
import app.yande.re.ui.theme.AppSpacing

/**
 * Artwork card. Click opens the post (unchanged); long-press opens quick
 * actions (favorite / download / search + copy tags) via [onLongClick].
 * Rating badge and metadata stay identical across layouts except that the
 * single-column feed also shows a small metadata footer under the image.
 */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalFoundationApi::class)
@Composable
fun PostCard(
    post: Post,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier,
    feedLayout: FeedLayout = FeedLayout.STAGGERED,
    onLongClick: () -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "cardScale"
    )
    val rawRatio = if (post.width > 0 && post.height > 0) post.width.toFloat() / post.height.toFloat() else 1f
    val ratio = when (feedLayout) {
        FeedLayout.SINGLE_COLUMN -> rawRatio.coerceIn(0.75f, 1.8f)
        FeedLayout.GRID_2_COLUMN -> rawRatio.coerceIn(0.85f, 1.25f)
        FeedLayout.STAGGERED -> rawRatio.coerceIn(0.7f, 1.5f)
    }

    with(sharedTransitionScope) {
        Card(
            modifier = modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "post-${post.id}"),
                    animatedVisibilityScope = animatedVisibilityScope
                )
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick
                ),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            // Borderless/elevationless: the tonal container itself (deep
            // warm dark surface underneath) provides the separation.
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column {
                // Clip artwork to the card shape so image corners can never
                // poke outside the rounded card (stray strips at edges).
                Box(modifier = Modifier.clip(MaterialTheme.shapes.large)) {
                    SubcomposeAsyncImage(
                        model = post.gridImageUrl,
                        contentDescription = "Post ${post.id}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(ratio)
                    ) {
                        when (painter.state) {
                            is AsyncImagePainter.State.Loading -> ShimmerBlock(Modifier.fillMaxSize())
                            is AsyncImagePainter.State.Error -> ErrorBlock(Modifier.fillMaxSize())
                            else -> SubcomposeAsyncImageContent()
                        }
                    }

                    RatingBadge(
                        post = post,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(AppSpacing.ExtraSmall)
                    )

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(AppSpacing.ExtraSmall)
                    ) {
                        // Fixed tonal chip (not artwork-dependent): light
                        // container + subtle border stays legible over both
                        // bright and dark artwork in either theme.
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.92f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(7.dp).size(19.dp)
                            )
                        }
                    }
                }

                if (feedLayout == FeedLayout.SINGLE_COLUMN) {
                    SingleColumnMetadata(post)
                }
            }
        }
    }
}

/**
 * Compact single-letter S/Q/E badge (~20dp tall) on a subtle dark scrim.
 * Letter-only in every layout (the single-column footer spells the rating
 * out), with a tiny coloured dot — recognisable at a glance, negligible
 * clutter over the artwork, readable on bright and dark images alike.
 */
@Composable
private fun RatingBadge(post: Post, modifier: Modifier = Modifier) {
    val (letter, dotColor) = when (post.rating.lowercase()) {
        "q" -> "Q" to Color(0xFFFFC107)
        "e" -> "E" to Color(0xFFFF6B81)
        else -> "S" to Color(0xFF7AC74F)
    }
    Surface(
        modifier = modifier,
        color = Color.Black.copy(alpha = 0.55f),
        contentColor = Color.White,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .background(dotColor, CircleShape)
            )
            Text(
                text = letter,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SingleColumnMetadata(post: Post) {
    Column(
        modifier = Modifier.padding(horizontal = AppSpacing.Medium, vertical = AppSpacing.Small),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = "Post #${post.id}  ·  ${post.ratingLabel}  ·  Score ${post.score}",
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        val dimensions = if (post.width > 0 && post.height > 0) "${post.width} × ${post.height}" else "Unknown size"
        val ext = post.fileExt.ifBlank { "image" }.uppercase()
        val author = post.author.ifBlank { "Unknown author" }
        Text(
            text = "$dimensions  ·  $ext  ·  $author",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ShimmerBlock(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest)
    )
}

@Composable
fun ErrorBlock(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Image unavailable",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
