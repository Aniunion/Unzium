package eu.kanade.tachiyomi.ui.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import eu.kanade.presentation.anime.components.AnimeCover
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tachiyomi.domain.anime.model.Anime
import tachiyomi.domain.source.model.FeedSavedSearch
import tachiyomi.i18n.sy.SYMR
import tachiyomi.presentation.core.components.SkeletonAnimeCard
import tachiyomi.presentation.core.components.SkeletonFeedIsland
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen

@Composable
fun FeedScreen(
    screenModel: FeedScreenModel,
    onAnimeClick: (Anime, Long) -> Unit,
    onAddSourceClick: () -> Unit,
    onSeeAllClick: (FeedScreenModel.FeedItem) -> Unit,
    contentPadding: PaddingValues,
    usePanorama: Boolean,
) {
    val state by screenModel.state.collectAsState()
    val scope = rememberCoroutineScope()

    // Show skeleton while categories are loading — no indefinite spinner
    if (state.categories.isEmpty()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 0.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            items(3, key = { "skeleton-init-$it" }) { SkeletonFeedIsland() }
        }
        return
    }

    val visibleCategories = remember(state.categories, state.items) {
        if (state.categories.size <= 1) {
            state.categories
        } else {
            state.categories.filterNot { category ->
                category.name == "Global" && state.items[category.id].isNullOrEmpty()
            }
        }
    }

    val pagerState = rememberPagerState { visibleCategories.size }
    val currentPage by remember { derivedStateOf { pagerState.currentPage } }

    LaunchedEffect(visibleCategories.size) {
        if (pagerState.currentPage >= visibleCategories.size && visibleCategories.isNotEmpty()) {
            pagerState.scrollToPage(visibleCategories.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = contentPadding.calculateTopPadding()),
    ) {
        // Floating category tab strip — only shown when multiple categories exist
        if (visibleCategories.size > 1) {
            ScrollableTabRow(
                selectedTabIndex = currentPage.coerceIn(0, visibleCategories.lastIndex),
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                divider = {},
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(
                            tabPositions[currentPage.coerceIn(0, tabPositions.lastIndex)],
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        height = 2.dp,
                    )
                },
            ) {
                visibleCategories.forEachIndexed { index, category ->
                    Tab(
                        selected = currentPage == index,
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(index) }
                        },
                        text = {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (currentPage == index) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.Top,
            key = { page -> visibleCategories.getOrNull(page)?.id ?: page },
        ) { page ->
            val category = visibleCategories.getOrNull(page) ?: return@HorizontalPager
            val items = state.items[category.id]

            val listPadding = remember(contentPadding) {
                PaddingValues(
                    start = 0.dp,
                    top = 0.dp,
                    end = 0.dp,
                    bottom = contentPadding.calculateBottomPadding() + 8.dp,
                )
            }

            when {
                items == null -> {
                    // Initial skeleton while feeds load for this category
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = contentPadding.calculateBottomPadding() + 8.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        items(3, key = { "skeleton-$it" }) { SkeletonFeedIsland() }
                    }
                }

                items.isEmpty() -> {
                    // No feeds configured: show empty state + add sources button
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = contentPadding.calculateBottomPadding()),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // AniList trending carousel even on empty feed — always shows content
                        if (state.featuredItems.isNotEmpty()) {
                            FeaturedAniListCarousel(
                                items = state.featuredItems,
                                onItemClick = onAddSourceClick,
                            )
                            Spacer(Modifier.height(24.dp))
                        }
                        EmptyScreen(stringRes = SYMR.strings.feed_tab_empty)
                        Button(
                            onClick = onAddSourceClick,
                            modifier = Modifier.padding(top = 16.dp),
                        ) {
                            Icon(imageVector = Icons.Outlined.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(text = "Add Sources")
                        }
                    }
                }

                else -> {
                    // AniList trending items for hero carousel (always-on, no extensions needed)
                    val aniListFeatured = state.featuredItems
                    val sourceFeatured = remember(items) {
                        items.flatMap { it.animeList }.distinctBy { it.id }.take(10)
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = listPadding,
                    ) {
                        // ── Hero Carousel ──────────────────────────────────────────
                        when {
                            aniListFeatured.isNotEmpty() -> {
                                item(key = "featured-carousel-anilist") {
                                    FeaturedAniListCarousel(
                                        items = aniListFeatured,
                                        onItemClick = onAddSourceClick,
                                    )
                                }
                            }
                            sourceFeatured.isNotEmpty() -> {
                                item(key = "featured-carousel-source") {
                                    FeaturedCarousel(
                                        animeList = sourceFeatured,
                                        onAnimeClick = { anime ->
                                            val feedId = items
                                                .firstOrNull { it.animeList.any { a -> a.id == anime.id } }
                                                ?.feed?.id ?: -1L
                                            onAnimeClick(anime, feedId)
                                        },
                                    )
                                }
                            }
                        }

                        item(key = "sections-gap") { Spacer(Modifier.height(4.dp)) }

                        // ── Section Carousels ──────────────────────────────────────
                        itemsIndexed(
                            items = items,
                            key = { index, it -> "feed-${it.feed.id}-$index" },
                            contentType = { _, _ -> "feed_section" },
                        ) { _, item ->
                            AnymexSectionRow(
                                item = item,
                                onAnimeClick = { onAnimeClick(it, item.feed.id) },
                                onSeeAllClick = { onSeeAllClick(item) },
                                usePanorama = usePanorama,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
// ANILIST FEATURED CAROUSEL  (always-on — no extensions required)
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun FeaturedAniListCarousel(
    items: ImmutableList<AniListItem>,
    onItemClick: () -> Unit,
) {
    if (items.isEmpty()) return

    val pagerState = rememberPagerState { items.size }

    // Auto-scroll every 4.5 s
    LaunchedEffect(pagerState) {
        while (true) {
            delay(4500L)
            val next = (pagerState.currentPage + 1) % items.size
            pagerState.animateScrollToPage(next)
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
        ) { index ->
            FeaturedAniListCard(item = items[index], onClick = onItemClick)
        }

        // Pill-shaped page indicator dots
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(items.size) { index ->
                val isSelected = pagerState.currentPage == index
                val dotWidth by animateDpAsState(
                    targetValue = if (isSelected) 20.dp else 6.dp,
                    animationSpec = tween(300),
                    label = "dot_al_$index",
                )
                Box(
                    modifier = Modifier
                        .size(width = dotWidth, height = 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) Color.White else Color.White.copy(alpha = 0.45f),
                        ),
                )
            }
        }
    }
}

@Composable
private fun FeaturedAniListCard(
    item: AniListItem,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(item.bannerUrl ?: item.coverUrl)
                .crossfade(true)
                .build(),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Gradient scrim overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            0.5f to Color.Black.copy(alpha = 0.25f),
                            1f to Color.Black.copy(alpha = 0.82f),
                        ),
                    ),
                ),
        )

        // Title + score overlay at bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 22.sp,
            )
            if (item.score > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "★ ${"%.1f".format(item.score / 10.0)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFFD700).copy(alpha = 0.9f),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
// SOURCE-BASED FEATURED CAROUSEL  (fallback when AniList hasn't loaded)
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun FeaturedCarousel(
    animeList: List<Anime>,
    onAnimeClick: (Anime) -> Unit,
) {
    if (animeList.isEmpty()) return

    val pagerState = rememberPagerState { animeList.size }

    // Auto-scroll every 4.5 s
    LaunchedEffect(pagerState) {
        while (true) {
            delay(4500L)
            val next = (pagerState.currentPage + 1) % animeList.size
            pagerState.animateScrollToPage(next)
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
        ) { index ->
            FeaturedCard(
                anime = animeList[index],
                onClick = { onAnimeClick(animeList[index]) },
            )
        }

        // Pill-shaped page indicator dots
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(animeList.size) { index ->
                val isSelected = pagerState.currentPage == index
                val dotWidth by animateDpAsState(
                    targetValue = if (isSelected) 20.dp else 6.dp,
                    animationSpec = tween(300),
                    label = "dot_$index",
                )
                Box(
                    modifier = Modifier
                        .size(width = dotWidth, height = 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) Color.White else Color.White.copy(alpha = 0.45f),
                        ),
                )
            }
        }
    }
}

@Composable
private fun FeaturedCard(
    anime: Anime,
    onClick: () -> Unit,
) {
    val (entry, _) = AnimeCover.getEntry(anime.id, usePanoramaOverride = true)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        entry(
            data = anime,
            modifier = Modifier.fillMaxSize(),
            onClick = null,
            ratio = 16f / 9f,
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            0.5f to Color.Black.copy(alpha = 0.25f),
                            1f to Color.Black.copy(alpha = 0.82f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(
                text = anime.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 22.sp,
            )
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
// SECTION ROW  (AnymeX ReusableCarousel style)
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun AnymexSectionRow(
    item: FeedScreenModel.FeedItem,
    onAnimeClick: (Anime) -> Unit,
    onSeeAllClick: () -> Unit,
    usePanorama: Boolean,
) {
    val title = remember(item.feed.id, item.feed.type, item.savedSearch?.id) {
        if (item.savedSearch != null) {
            "${item.source.name} · ${item.savedSearch.name}"
        } else {
            val type = FeedSavedSearch.Type.from(item.feed.type)
            "${item.source.name} · ${type.name}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        // ── Section header ─────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                // Vertical accent bar (AnymeX signature detail)
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (item.isLoading) {
                    Spacer(Modifier.width(8.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                    )
                }
            }
            TextButton(
                onClick = onSeeAllClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Text(
                    text = "See all",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── Card row ───────────────────────────────────────────────────────
        if (item.animeList.isEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(5, key = { "skel-${item.feed.id}-$it" }) {
                    SkeletonAnimeCard(width = 100.dp)
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(
                    items = item.animeList,
                    key = { index, anime -> "anime-${item.feed.id}-${anime.id}-$index" },
                    contentType = { _, _ -> "glass_card" },
                ) { _, anime ->
                    GlassCard(
                        anime = anime,
                        onClick = { onAnimeClick(anime) },
                        usePanorama = usePanorama,
                    )
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
// GLASS CARD  (AnymeX GlassCard style — frosted gradient title overlay)
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun GlassCard(
    anime: Anime,
    onClick: () -> Unit,
    usePanorama: Boolean,
) {
    val (entry, ratio) = AnimeCover.getEntry(anime.id, usePanoramaOverride = usePanorama)
    val cardWidth = if (entry == AnimeCover.Panorama) 180.dp else 108.dp

    Box(
        modifier = Modifier
            .width(cardWidth)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick),
    ) {
        // Cover image
        entry(
            data = anime,
            modifier = Modifier.fillMaxWidth(),
            onClick = null,
            ratio = ratio,
        )

        // Frosted glass gradient title overlay (AnymeX glass effect)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.32f),
                            Color.Black.copy(alpha = 0.60f),
                        ),
                    ),
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
        ) {
            Text(
                text = anime.title,
                color = Color.White.copy(alpha = 0.96f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 13.sp,
            )
        }
    }
}
