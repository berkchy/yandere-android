package app.yande.re.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items as listItems
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items as staggeredItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explicit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.yande.re.data.local.UserSettings
import app.yande.re.model.Post
import app.yande.re.ui.FeedLayout
import app.yande.re.ui.GalleryUiState
import app.yande.re.ui.components.AppHeaderBar
import app.yande.re.ui.components.PostCard
import app.yande.re.ui.theme.AppFeed
import app.yande.re.ui.theme.AppHeader
import app.yande.re.ui.theme.AppRadius
import app.yande.re.ui.theme.AppSpacing

private data class FeedContentKey(
    val isLoading: Boolean,
    val error: String?,
    val posts: List<Post>,
    val layout: FeedLayout
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun GalleryScreen(
    state: GalleryUiState,
    favoriteIds: Set<Long>,
    settings: UserSettings,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onTagClick: (String) -> Unit,
    onPageChange: (Int) -> Unit,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    onPageSizeChange: (Int) -> Unit,
    onRatingsChange: (Boolean, Boolean, Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onDownloadFolderChange: (String) -> Unit,
    onWifiOnlyDownloadsChange: (Boolean) -> Unit,
    onFilenamePatternChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onToggleFavorite: (Post) -> Unit,
    onPostClick: (Post) -> Unit,
    onDownload: (Post) -> Unit,
    onLayoutChange: (FeedLayout) -> Unit,
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope
) {
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var viewMenuExpanded by remember { mutableStateOf(false) }
    var quickActionPost by remember { mutableStateOf<Post?>(null) }
    val pageSizes = listOf(20, 40, 60)
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            // One visually-integrated header block: compact top bar, search
            // capsule and pagination row all share surfaceContainerLow, so
            // the feed starts ~30dp higher than with three stacked bars.
            Column(modifier = Modifier.fillMaxWidth()) {
                AppHeaderBar(title = "Explore") {
                    CompactTooltip("Feed layout: ${state.feedLayout.label} — tap to switch") {
                        IconButton(onClick = { onLayoutChange(state.feedLayout.next()) }) {
                            Icon(feedLayoutIcon(state.feedLayout), contentDescription = "Feed layout: ${state.feedLayout.label}. Tap to switch layout")
                        }
                    }
                    IconButton(onClick = onRefresh) { Icon(Icons.Rounded.Refresh, contentDescription = "Refresh") }
                    IconButton(onClick = { showSettings = true }) { Icon(Icons.Rounded.Settings, contentDescription = "Settings") }
                }
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(modifier = Modifier.padding(horizontal = AppSpacing.Medium, vertical = AppSpacing.ExtraSmall)) {
                        SearchCapsule(
                            query = state.query,
                            onQueryChange = onQueryChange,
                            safeEnabled = state.safeEnabled,
                            questionableEnabled = state.questionableEnabled,
                            explicitEnabled = state.explicitEnabled,
                            onRatingsChange = onRatingsChange,
                            onSearch = onSearch
                        )
                        PaginationBar(
                            page = state.page,
                            pageSize = state.pageSize,
                            pageSizes = pageSizes,
                            feedLayout = state.feedLayout,
                            onPrev = onPrevPage,
                            onNext = onNextPage,
                            onJumpToPage = onPageChange,
                            onPageSizeChange = onPageSizeChange,
                            onLayoutChange = onLayoutChange,
                            viewMenuExpanded = viewMenuExpanded,
                            onViewMenuExpandedChange = { viewMenuExpanded = it }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().clipToBounds().padding(padding)) {
            AnimatedContent(
                targetState = FeedContentKey(state.isLoading, state.error, state.posts, state.feedLayout),
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "galleryContent",
                modifier = Modifier.fillMaxSize().clipToBounds()
            ) { key ->
                when {
                    key.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    key.error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(AppSpacing.ExtraLarge)) {
                            Text("Unable to load posts", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(AppSpacing.Small))
                            Text(key.error, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(AppSpacing.Large))
                            Button(onClick = onRefresh) { Text("Retry") }
                        }
                    }
                    key.posts.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No posts found", style = MaterialTheme.typography.bodyLarge)
                    }
                    else -> FeedGrid(
                        key = key,
                        favoriteIds = favoriteIds,
                        onPostClick = onPostClick,
                        onToggleFavorite = onToggleFavorite,
                        onLongClick = { quickActionPost = it },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                }
            }
        }
    }

    quickActionPost?.let { post ->
        QuickActionsSheet(
            post = post,
            isFavorite = favoriteIds.contains(post.id),
            onDismiss = { quickActionPost = null },
            onOpen = { quickActionPost = null; onPostClick(post) },
            onToggleFavorite = { onToggleFavorite(post); quickActionPost = null },
            onDownload = {
                onDownload(post)
                Toast.makeText(context, "Download started", Toast.LENGTH_SHORT).show()
                quickActionPost = null
            },
            onSearchTags = { quickActionPost = null; onTagClick(post.tags) },
            onCopyTags = {
                clipboard.setText(AnnotatedString(post.tags))
                Toast.makeText(context, "Tags copied", Toast.LENGTH_SHORT).show()
                quickActionPost = null
            }
        )
    }

    if (showSettings) {
        ModalBottomSheet(
            onDismissRequest = { showSettings = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            scrimColor = Color.Black.copy(alpha = 0.45f),
            shape = RoundedCornerShape(topStart = AppRadius.ExtraLarge, topEnd = AppRadius.ExtraLarge),
            dragHandle = { BottomSheetDefaults.DragHandle(modifier = Modifier.padding(vertical = AppSpacing.Small)) }
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = AppSpacing.Large, vertical = AppSpacing.Small)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Medium)
            ) {
                Text("Settings", style = MaterialTheme.typography.titleMedium)
                // Grouped tonal setting cards (Metrolist-style): related
                // rows share one rounded surfaceContainerHigh container.
                Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.medium) {
                    Column(modifier = Modifier.padding(horizontal = AppSpacing.Medium, vertical = AppSpacing.Small)) {
                        SettingRow("Dark mode", "Use dark theme", settings.darkMode, onToggleDarkMode)
                        SettingRow("Dynamic color", "Use Material You colors on Android 12+", settings.dynamicColor, onToggleDynamicColor)
                    }
                }
                Text("Downloads", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.medium) {
                    Column(modifier = Modifier.padding(AppSpacing.Medium), verticalArrangement = Arrangement.spacedBy(AppSpacing.Small)) {
                        OutlinedTextField(
                            value = settings.downloadFolder,
                            onValueChange = onDownloadFolderChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            label = { Text("Download subfolder") },
                            placeholder = { Text("Pictures/YandeM3") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            )
                        )
                        SettingRow("Wi-Fi only downloads", "Allow downloads only on Wi-Fi", settings.wifiOnlyDownloads, onWifiOnlyDownloadsChange)
                        Text("Filename pattern", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.Small)) {
                            FilterChip(selected = settings.filenamePattern == "post_id", onClick = { onFilenamePatternChange("post_id") }, label = { Text("Post ID") }, shape = MaterialTheme.shapes.medium)
                            FilterChip(selected = settings.filenamePattern == "yande_id_md5", onClick = { onFilenamePatternChange("yande_id_md5") }, label = { Text("yande_<id>_<hash>") }, shape = MaterialTheme.shapes.medium)
                        }
                    }
                }
                Spacer(Modifier.height(AppSpacing.Medium))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchCapsule(
    query: String,
    onQueryChange: (String) -> Unit,
    safeEnabled: Boolean,
    questionableEnabled: Boolean,
    explicitEnabled: Boolean,
    onRatingsChange: (Boolean, Boolean, Boolean) -> Unit,
    onSearch: () -> Unit
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        // Borderless capsule at rest (Metrolist-style tonal separation);
        // the primary border appears only while focused.
        unfocusedBorderColor = Color.Transparent,
        cursorColor = MaterialTheme.colorScheme.primary
    )
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().height(AppHeader.SearchHeight),
        singleLine = true,
        shape = RoundedCornerShape(AppRadius.Search),
        placeholder = { Text("Search tags", style = MaterialTheme.typography.bodySmall) },
        leadingIcon = {
            Icon(
                Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.ExtraSmall),
                modifier = Modifier.padding(end = AppSpacing.Small)
            ) {
                // No "Go" button: submitting the keyboard search action runs
                // the search, freeing space and one redundant tap.
                RatingIconButton(selected = safeEnabled, icon = Icons.Rounded.Shield, letter = "S", label = "Safe") {
                    onRatingsChange(!safeEnabled, questionableEnabled, explicitEnabled)
                }
                RatingIconButton(selected = questionableEnabled, icon = Icons.Rounded.WarningAmber, letter = "Q", label = "Questionable") {
                    onRatingsChange(safeEnabled, !questionableEnabled, explicitEnabled)
                }
                RatingIconButton(selected = explicitEnabled, icon = Icons.Rounded.Explicit, letter = "E", label = "Explicit") {
                    onRatingsChange(safeEnabled, questionableEnabled, !explicitEnabled)
                }
            }
        },
        textStyle = MaterialTheme.typography.bodySmall,
        colors = fieldColors,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() })
    )
}

/**
 * Compact pagination integrated into the header surface (no separate band,
 * no always-visible jump field / "Go" button). Tapping the page pill opens
 * a jump dialog; its trailing button is a labelled view menu (layout +
 * posts-per-page) instead of the old cryptic numeric dropdown.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaginationBar(
    page: Int,
    pageSize: Int,
    pageSizes: List<Int>,
    feedLayout: FeedLayout,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onJumpToPage: (Int) -> Unit,
    onPageSizeChange: (Int) -> Unit,
    onLayoutChange: (FeedLayout) -> Unit,
    viewMenuExpanded: Boolean,
    onViewMenuExpandedChange: (Boolean) -> Unit
) {
    var showJumpDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.ExtraSmall).heightIn(min = AppHeader.ControlHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Small)
    ) {
        FilledTonalIconButton(
            onClick = onPrev,
            enabled = page > 1,
            modifier = Modifier.size(AppHeader.ControlSize),
            shape = RoundedCornerShape(AppRadius.Control)
        ) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous page", modifier = Modifier.size(18.dp))
        }

        CompactTooltip("Jump to page") {
            Surface(
                onClick = { showJumpDialog = true },
                shape = RoundedCornerShape(AppRadius.Control),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = AppSpacing.Medium, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.ExtraSmall)
                ) {
                    Text("Page $page", style = MaterialTheme.typography.labelMedium)
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = "Jump to page",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        FilledTonalIconButton(
            onClick = onNext,
            modifier = Modifier.size(AppHeader.ControlSize),
            shape = RoundedCornerShape(AppRadius.Control)
        ) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Next page", modifier = Modifier.size(18.dp))
        }

        Spacer(Modifier.weight(1f))

        Box {
            CompactTooltip("Feed layout and posts per page (currently ${feedLayout.label}, $pageSize per page)") {
                FilledTonalButton(
                    onClick = { onViewMenuExpandedChange(true) },
                    modifier = Modifier.height(AppHeader.ControlSize),
                    shape = RoundedCornerShape(AppRadius.Control),
                    contentPadding = PaddingValues(horizontal = AppSpacing.Medium, vertical = 0.dp)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(AppSpacing.ExtraSmall))
                    Text("$pageSize / page", style = MaterialTheme.typography.labelMedium)
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
            DropdownMenu(
                expanded = viewMenuExpanded,
                onDismissRequest = { onViewMenuExpandedChange(false) },
                modifier = Modifier.width(280.dp)
            ) {
                MenuHeader("Feed layout")
                FeedLayout.entries.forEach { layout ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(layout.label, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    layout.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        leadingIcon = { Icon(feedLayoutIcon(layout), contentDescription = null) },
                        trailingIcon = {
                            if (layout == feedLayout) {
                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        onClick = { onViewMenuExpandedChange(false); onLayoutChange(layout) }
                    )
                }
                Divider(modifier = Modifier.padding(vertical = AppSpacing.ExtraSmall))
                MenuHeader("Posts per page")
                pageSizes.forEach { size ->
                    DropdownMenuItem(
                        text = { Text("$size per page") },
                        trailingIcon = {
                            if (size == pageSize) {
                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        onClick = { onViewMenuExpandedChange(false); onPageSizeChange(size) }
                    )
                }
            }
        }
    }

    if (showJumpDialog) {
        JumpToPageDialog(
            currentPage = page,
            onDismiss = { showJumpDialog = false },
            onJump = { target ->
                showJumpDialog = false
                onJumpToPage(target)
            }
        )
    }
}

@Composable
private fun MenuHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = AppSpacing.Medium, vertical = AppSpacing.Small)
    )
}

/** Keyboard-first page jump: IME Go/Done submits, no inline field needed. */
@Composable
private fun JumpToPageDialog(currentPage: Int, onDismiss: () -> Unit, onJump: (Int) -> Unit) {
    var fieldValue by remember(currentPage) {
        mutableStateOf(
            TextFieldValue(
                text = currentPage.toString(),
                selection = TextRange(0, currentPage.toString().length)
            )
        )
    }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    val parsed = fieldValue.text.toIntOrNull()
    val isValid = parsed != null && parsed >= 1
    val canJump = isValid && parsed != currentPage
    val submit = { if (canJump) parsed?.let(onJump) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Jump to page") },
        text = {
            OutlinedTextField(
                value = fieldValue,
                onValueChange = { input ->
                    val digits = input.text.filter(Char::isDigit).take(5)
                    fieldValue = TextFieldValue(digits, TextRange(digits.length))
                },
                label = { Text("Page number") },
                singleLine = true,
                isError = fieldValue.text.isNotEmpty() && !isValid,
                supportingText = {
                    Text(if (fieldValue.text.isNotEmpty() && !isValid) "Enter a page number of 1 or more" else "Current page is $currentPage")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { submit() }, onDone = { submit() }),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
            )
        },
        confirmButton = {
            TextButton(onClick = submit, enabled = canJump) { Text("Go to page") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun FeedGrid(
    key: FeedContentKey,
    favoriteIds: Set<Long>,
    onPostClick: (Post) -> Unit,
    onToggleFavorite: (Post) -> Unit,
    onLongClick: (Post) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    when (key.layout) {
        FeedLayout.SINGLE_COLUMN -> LazyColumn(
            contentPadding = PaddingValues(AppFeed.Padding),
            verticalArrangement = Arrangement.spacedBy(AppFeed.SingleColumnSpacing),
            modifier = Modifier.fillMaxSize().clipToBounds()
        ) {
            listItems(key.posts, key = { it.id }) { post ->
                PostCardItem(
                    post = post,
                    feedLayout = FeedLayout.SINGLE_COLUMN,
                    isFavorite = favoriteIds.contains(post.id),
                    onPostClick = onPostClick,
                    onToggleFavorite = onToggleFavorite,
                    onLongClick = onLongClick,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    modifier = Modifier.animateItem()
                )
            }
        }

        FeedLayout.GRID_2_COLUMN -> LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(AppFeed.Padding),
            verticalArrangement = Arrangement.spacedBy(AppFeed.Spacing),
            horizontalArrangement = Arrangement.spacedBy(AppFeed.Spacing),
            modifier = Modifier.fillMaxSize().clipToBounds()
        ) {
            gridItems(key.posts, key = { it.id }) { post ->
                PostCardItem(
                    post = post,
                    feedLayout = FeedLayout.GRID_2_COLUMN,
                    isFavorite = favoriteIds.contains(post.id),
                    onPostClick = onPostClick,
                    onToggleFavorite = onToggleFavorite,
                    onLongClick = onLongClick,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    modifier = Modifier.animateItem()
                )
            }
        }

        FeedLayout.STAGGERED -> LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(160.dp),
            contentPadding = PaddingValues(AppFeed.Padding),
            verticalItemSpacing = AppFeed.Spacing,
            horizontalArrangement = Arrangement.spacedBy(AppFeed.Spacing),
            modifier = Modifier.fillMaxSize().clipToBounds()
        ) {
            staggeredItems(key.posts, key = { it.id }) { post ->
                PostCardItem(
                    post = post,
                    feedLayout = FeedLayout.STAGGERED,
                    isFavorite = favoriteIds.contains(post.id),
                    onPostClick = onPostClick,
                    onToggleFavorite = onToggleFavorite,
                    onLongClick = onLongClick,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun PostCardItem(
    post: Post,
    feedLayout: FeedLayout,
    isFavorite: Boolean,
    onPostClick: (Post) -> Unit,
    onToggleFavorite: (Post) -> Unit,
    onLongClick: (Post) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier
) {
    PostCard(
        post = post,
        isFavorite = isFavorite,
        feedLayout = feedLayout,
        onClick = { onPostClick(post) },
        onToggleFavorite = { onToggleFavorite(post) },
        onLongClick = { onLongClick(post) },
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickActionsSheet(
    post: Post,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownload: () -> Unit,
    onSearchTags: () -> Unit,
    onCopyTags: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        scrimColor = Color.Black.copy(alpha = 0.45f),
        shape = RoundedCornerShape(topStart = AppRadius.ExtraLarge, topEnd = AppRadius.ExtraLarge),
        dragHandle = { BottomSheetDefaults.DragHandle(modifier = Modifier.padding(vertical = AppSpacing.Small)) }
    ) {
        Column(
            modifier = Modifier.navigationBarsPadding().padding(horizontal = AppSpacing.Large, vertical = AppSpacing.Small),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Small)
        ) {
            Column {
                Text("Post #${post.id}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${post.ratingLabel} · Score ${post.score}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            QuickActionRow(
                icon = Icons.Filled.OpenInBrowser,
                title = "Open post",
                subtitle = "View full image and tags",
                onClick = onOpen
            )
            QuickActionRow(
                icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                title = if (isFavorite) "Remove from favorites" else "Add to favorites",
                subtitle = if (isFavorite) "Already saved in Favorites" else "Save to Favorites",
                onClick = onToggleFavorite
            )
            QuickActionRow(
                icon = Icons.Filled.Download,
                title = "Download",
                subtitle = "Save the original image",
                onClick = onDownload
            )
            QuickActionRow(
                icon = Icons.Rounded.Search,
                title = "Search these tags",
                subtitle = post.tagList.take(3).joinToString(" · ").ifBlank { "No tags available" },
                onClick = onSearchTags
            )
            QuickActionRow(
                icon = Icons.Rounded.ContentCopy,
                title = "Copy tags",
                subtitle = "Copy all ${post.tagList.size} tags to the clipboard",
                onClick = onCopyTags
            )
            Spacer(Modifier.height(AppSpacing.Large))
        }
    }
}

@Composable
private fun QuickActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.Medium, vertical = AppSpacing.Medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Medium)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Rating toggle pill (icon + S/Q/E letter). Active vs inactive is
 * unmistakable on the dark capsule: filled primary with onPrimary content
 * when on; lighter surfaceContainerHighest with full-strength onSurface
 * content and an outline border when off.
 */
@Composable
private fun RatingIconButton(
    selected: Boolean,
    icon: ImageVector,
    letter: String,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.height(AppHeader.ControlSize),
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.height(AppHeader.ControlSize).padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.ExtraSmall)
        ) {
            Icon(
                icon,
                contentDescription = "$label rating ($letter), ${if (selected) "on" else "off"}",
                modifier = Modifier.size(15.dp)
            )
            Text(letter, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun feedLayoutIcon(layout: FeedLayout): ImageVector = when (layout) {
    FeedLayout.SINGLE_COLUMN -> Icons.Rounded.ViewAgenda
    FeedLayout.GRID_2_COLUMN -> Icons.Rounded.GridView
    FeedLayout.STAGGERED -> Icons.Rounded.ViewModule
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompactTooltip(text: String, content: @Composable () -> Unit) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip { Text(text) } },
        state = rememberTooltipState()
    ) {
        content()
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.Small), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
