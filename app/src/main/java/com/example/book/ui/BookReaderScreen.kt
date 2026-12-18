package com.example.book.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.book.BookContent
import com.example.book.BookViewModel
import com.example.book.UrduScriptStyle
import com.example.book.toUrduDigits
import com.example.ui.theme.BookReadingTheme
import com.example.ui.theme.LocalBookPalette
import com.example.ui.theme.UrduNaskhFont
import com.example.ui.theme.UrduNastaliqFont
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookReaderScreen(
    viewModel: BookViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalBookPalette.current
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(
        initialPage = uiState.currentPageIndex,
        pageCount = { BookContent.pages.size }
    )

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                viewModel.onPageChanged(page)
            }
    }

    val jumpToPage: (Int) -> Unit = { targetIndex ->
        val clamped = targetIndex.coerceIn(0, BookContent.pages.lastIndex)
        scope.launch {
            pagerState.animateScrollToPage(clamped)
        }
    }

    BackHandler(enabled = uiState.isTocSheetOpen || uiState.isSettingsOpen || pagerState.currentPage > 0) {
        when {
            uiState.isTocSheetOpen -> viewModel.setTocSheetOpen(false)
            uiState.isSettingsOpen -> viewModel.setSettingsOpen(false)
            pagerState.currentPage > 0 -> jumpToPage(0)
        }
    }

    Scaffold(
        containerColor = palette.pageSurfaceElevated,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            BookTopBar(
                currentTitle = BookContent.pages[pagerState.currentPage].tocTitle,
                onOpenToc = { viewModel.setTocSheetOpen(true) },
                onOpenSettings = { viewModel.setSettingsOpen(true) }
            )
        },
        bottomBar = {
            BookBottomBar(
                currentIndex = pagerState.currentPage,
                totalPages = BookContent.pages.size,
                onPreviousPage = { jumpToPage(pagerState.currentPage - 1) },
                onNextPage = { jumpToPage(pagerState.currentPage + 1) }
            )
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("book_pager")
        ) { pageIndex ->
            BookPageRenderer(
                page = BookContent.pages[pageIndex],
                totalPages = BookContent.pages.size,
                fontSizeSp = uiState.fontSizeSp,
                scriptStyle = uiState.scriptStyle,
                onNavigateToPage = jumpToPage
            )
        }
    }

    if (uiState.isTocSheetOpen) {
        val tocSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.setTocSheetOpen(false) },
            sheetState = tocSheetState,
            containerColor = palette.pageBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "فہرستِ مضامین",
                    fontFamily = UrduNastaliqFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 46.sp,
                    color = palette.primaryInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OrnamentalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                ) {
                    itemsIndexed(BookContent.pages) { index, bookPage ->
                        val isCurrent = index == pagerState.currentPage
                        Surface(
                            color = if (isCurrent) palette.pageSurface else palette.pageBackground,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    viewModel.setTocSheetOpen(false)
                                    jumpToPage(index)
                                }
                                .testTag("sheet_toc_item_${bookPage.pageNumber}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isCurrent) palette.accent else palette.pageSurfaceElevated
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = bookPage.pageNumber.toUrduDigits(),
                                        fontFamily = UrduNaskhFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isCurrent) palette.pageBackground else palette.accent
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = bookPage.tocTitle,
                                    fontFamily = UrduNastaliqFont,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 17.sp,
                                    lineHeight = 34.sp,
                                    color = if (isCurrent) palette.accent else palette.primaryInk,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "صفحہ ${bookPage.pageNumber.toUrduDigits()}",
                                    fontFamily = UrduNaskhFont,
                                    fontSize = 12.sp,
                                    color = palette.secondaryInk
                                )
                            }
                        }
                        if (index < BookContent.pages.lastIndex) {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = palette.borderGold.copy(alpha = 0.22f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (uiState.isSettingsOpen) {
        val settingsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.setSettingsOpen(false) },
            sheetState = settingsSheetState,
            containerColor = palette.pageBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "مطالعہ کی ترتیبات",
                    fontFamily = UrduNastaliqFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 46.sp,
                    color = palette.primaryInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Font Size Control
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "حروف کا سائز",
                            fontFamily = UrduNaskhFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = palette.primaryInk
                        )
                        Text(
                            text = uiState.fontSizeSp.toInt().toUrduDigits(),
                            fontFamily = UrduNaskhFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = palette.accent
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.adjustFontSize(-1f) },
                            modifier = Modifier.testTag("font_decrease_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "حروف چھوٹے کریں",
                                tint = palette.primaryInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Slider(
                            value = uiState.fontSizeSp,
                            onValueChange = { viewModel.setFontSize(it) },
                            valueRange = 15f..26f,
                            colors = SliderDefaults.colors(
                                thumbColor = palette.accent,
                                activeTrackColor = palette.accent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.adjustFontSize(1f) },
                            modifier = Modifier.testTag("font_increase_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "حروف بڑے کریں",
                                tint = palette.primaryInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Script Style Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "رسم الخط (فونٹ)",
                        fontFamily = UrduNaskhFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = palette.primaryInk
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UrduScriptStyle.entries.forEach { style ->
                            val selected = uiState.scriptStyle == style
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setScriptStyle(style) },
                                label = {
                                    Text(
                                        text = style.urduLabel,
                                        fontFamily = if (style == UrduScriptStyle.NASTALIQ) {
                                            UrduNastaliqFont
                                        } else {
                                            UrduNaskhFont
                                        },
                                        fontSize = 15.sp,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accent.copy(alpha = 0.16f),
                                    selectedLabelColor = palette.accent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("script_${style.name.lowercase()}")
                            )
                        }
                    }
                }

                // Paper Theme Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "صفحہ کا رنگ",
                        fontFamily = UrduNaskhFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = palette.primaryInk
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BookReadingTheme.entries.forEach { theme ->
                            val selected = uiState.readingTheme == theme
                            Surface(
                                color = when (theme) {
                                    BookReadingTheme.PAPER -> com.example.ui.theme.PaperBg
                                    BookReadingTheme.SEPIA -> com.example.ui.theme.SepiaBg
                                    BookReadingTheme.NIGHT -> com.example.ui.theme.NightBg
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) palette.accent else palette.borderGold.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.setReadingTheme(theme) }
                                    .testTag("theme_${theme.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = theme.urduLabel,
                                        fontFamily = UrduNaskhFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = when (theme) {
                                            BookReadingTheme.PAPER -> com.example.ui.theme.PaperInk
                                            BookReadingTheme.SEPIA -> com.example.ui.theme.SepiaInk
                                            BookReadingTheme.NIGHT -> com.example.ui.theme.NightInk
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun BookTopBar(
    currentTitle: String,
    onOpenToc: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalBookPalette.current
    Surface(
        color = palette.pageSurfaceElevated,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onOpenToc,
                modifier = Modifier.testTag("top_toc_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FormatListNumbered,
                    contentDescription = stringResource(id = R.string.cd_toc_button),
                    tint = palette.accent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = BookContent.BOOK_TITLE,
                    fontFamily = UrduNaskhFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = palette.primaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = currentTitle,
                    fontFamily = UrduNaskhFont,
                    fontSize = 11.sp,
                    color = palette.secondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("top_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(id = R.string.cd_settings_button),
                    tint = palette.accent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun BookBottomBar(
    currentIndex: Int,
    totalPages: Int,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit
) {
    val palette = LocalBookPalette.current
    val hasPrev = currentIndex > 0
    val hasNext = currentIndex < totalPages - 1
    val progress = (currentIndex + 1).toFloat() / totalPages.toFloat()

    Surface(
        color = palette.pageSurfaceElevated,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            LinearProgressIndicator(
                progress = { progress },
                color = palette.accent,
                trackColor = palette.borderGold.copy(alpha = 0.25f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = palette.pageSurface.copy(alpha = if (hasPrev) 0.9f else 0.35f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = hasPrev, onClick = onPreviousPage)
                        .testTag("prev_page_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_previous_page),
                            tint = if (hasPrev) palette.accent else palette.secondaryInk.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "پچھلا",
                            fontFamily = UrduNaskhFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (hasPrev) palette.primaryInk else palette.secondaryInk.copy(alpha = 0.4f)
                        )
                    }
                }

                Text(
                    text = "صفحہ ${(currentIndex + 1).toUrduDigits()} از ${totalPages.toUrduDigits()}",
                    fontFamily = UrduNaskhFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = palette.primaryInk
                )

                Surface(
                    color = palette.pageSurface.copy(alpha = if (hasNext) 0.9f else 0.35f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = hasNext, onClick = onNextPage)
                        .testTag("next_page_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "اگلا",
                            fontFamily = UrduNaskhFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (hasNext) palette.primaryInk else palette.secondaryInk.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(id = R.string.cd_next_page),
                            tint = if (hasNext) palette.accent else palette.secondaryInk.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
