package com.example.book.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.book.BookContent
import com.example.book.BookPage
import com.example.book.UrduScriptStyle
import com.example.book.toUrduDigits
import com.example.ui.theme.LocalBookPalette
import com.example.ui.theme.PaperBg
import com.example.ui.theme.UrduNaskhFont
import com.example.ui.theme.UrduNastaliqFont

@Composable
fun BookPageRenderer(
    page: BookPage,
    totalPages: Int,
    fontSizeSp: Float,
    scriptStyle: UrduScriptStyle,
    onNavigateToPage: (Int) -> Unit
) {
    when (page) {
        is BookPage.TitlePage -> TitlePageView(
            totalPages = totalPages,
            onStartReading = { onNavigateToPage(2) },
            onOpenToc = { onNavigateToPage(1) }
        )

        is BookPage.TableOfContentsPage -> TableOfContentsPageView(
            totalPages = totalPages,
            onSelectPageIndex = onNavigateToPage
        )

        is BookPage.FamilyTreeChapter -> FamilyTreePageView(
            chapter = page,
            totalPages = totalPages,
            fontSizeSp = fontSizeSp,
            scriptStyle = scriptStyle
        )

        is BookPage.StoryChapter -> StoryChapterPageView(
            chapter = page,
            totalPages = totalPages,
            fontSizeSp = fontSizeSp,
            scriptStyle = scriptStyle
        )

        is BookPage.KhatamShudPage -> KhatamShudPageView(
            totalPages = totalPages,
            onReturnToCover = { onNavigateToPage(0) },
            onReturnToToc = { onNavigateToPage(1) }
        )
    }
}

@Composable
private fun TitlePageView(
    totalPages: Int,
    onStartReading: () -> Unit,
    onOpenToc: () -> Unit
) {
    val palette = LocalBookPalette.current

    BookPageFrame(
        pageNumber = 1,
        totalPages = totalPages,
        runningHeader = "",
        showRunningHeader = false,
        showCornerOrnaments = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PaperBg,
                border = BorderStroke(1.dp, palette.borderGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .width(175.dp)
                    .height(215.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_book_cover_ornament_1797571608503),
                    contentDescription = stringResource(id = R.string.cd_book_ornament),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = BookContent.BOOK_TITLE,
                fontFamily = UrduNastaliqFont,
                fontWeight = FontWeight.Bold,
                fontSize = 31.sp,
                lineHeight = 62.sp,
                color = palette.primaryInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = BookContent.BOOK_SUBTITLE,
                fontFamily = UrduNaskhFont,
                fontSize = 14.sp,
                lineHeight = 24.sp,
                color = palette.secondaryInk,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))
            OrnamentalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = palette.pageSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(0.8.dp, palette.borderGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(0.86f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = BookContent.WRITER_LABEL,
                        fontFamily = UrduNaskhFont,
                        fontSize = 13.sp,
                        color = palette.accent,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = BookContent.WRITER_NAME,
                        fontFamily = UrduNastaliqFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        lineHeight = 42.sp,
                        color = palette.primaryInk,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onStartReading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = if (palette.isDark) palette.pageBackground else PaperBg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("start_reading_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "مطالعہ شروع کریں",
                        fontFamily = UrduNaskhFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                OutlinedButton(
                    onClick = onOpenToc,
                    border = BorderStroke(1.dp, palette.borderGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cover_toc_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FormatListNumbered,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "فہرست",
                        fontFamily = UrduNaskhFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = palette.primaryInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun TableOfContentsPageView(
    totalPages: Int,
    onSelectPageIndex: (Int) -> Unit
) {
    val palette = LocalBookPalette.current

    BookPageFrame(
        pageNumber = 2,
        totalPages = totalPages,
        runningHeader = "فہرستِ مضامین",
        showRunningHeader = true,
        showCornerOrnaments = true
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "فہرستِ مضامین",
                fontFamily = UrduNastaliqFont,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 54.sp,
                color = palette.primaryInk,
                textAlign = TextAlign.Center
            )
            Text(
                text = "کسی بھی باب کو کھولنے کے لیے اس پر کلک کریں",
                fontFamily = UrduNaskhFont,
                fontSize = 12.sp,
                color = palette.secondaryInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            OrnamentalDivider()
            Spacer(modifier = Modifier.height(10.dp))

            BookContent.pages.forEachIndexed { index, bookPage ->
                Surface(
                    color = if (index == 1) palette.pageSurface else palette.pageBackground,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectPageIndex(index) }
                        .testTag("toc_item_${bookPage.pageNumber}")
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
                                .background(palette.pageSurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = bookPage.pageNumber.toUrduDigits(),
                                fontFamily = UrduNaskhFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = palette.accent
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = bookPage.tocTitle,
                            fontFamily = UrduNastaliqFont,
                            fontSize = 17.sp,
                            lineHeight = 34.sp,
                            color = palette.primaryInk,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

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
                        color = palette.borderGold.copy(alpha = 0.22f),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FamilyTreePageView(
    chapter: BookPage.FamilyTreeChapter,
    totalPages: Int,
    fontSizeSp: Float,
    scriptStyle: UrduScriptStyle
) {
    val palette = LocalBookPalette.current
    val bodyFont = scriptFont(scriptStyle)
    val bodyLineHeight = bodyLineHeight(fontSizeSp, scriptStyle)

    BookPageFrame(
        pageNumber = chapter.pageNumber,
        totalPages = totalPages,
        runningHeader = chapter.runningHeader,
        showRunningHeader = true
    ) {
        ChapterHeader(babNumber = chapter.babNumber, title = chapter.title)

        // Biographical Profile Card
        Surface(
            color = palette.pageSurface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(0.8.dp, palette.borderGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                chapter.bioFields.forEachIndexed { idx, field ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${field.label}:",
                            fontFamily = UrduNaskhFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = (fontSizeSp - 2f).coerceAtLeast(13f).sp,
                            color = palette.accent,
                            modifier = Modifier.width(105.dp)
                        )
                        Text(
                            text = field.value,
                            fontFamily = bodyFont,
                            fontSize = fontSizeSp.sp,
                            lineHeight = bodyLineHeight.sp,
                            color = palette.primaryInk,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (idx < chapter.bioFields.lastIndex) {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = palette.borderGold.copy(alpha = 0.22f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = chapter.birthNote,
            fontFamily = bodyFont,
            fontSize = fontSizeSp.sp,
            lineHeight = bodyLineHeight.sp,
            color = palette.primaryInk
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Lineage Groups
        chapter.lineageGroups.forEach { group ->
            Surface(
                color = palette.pageSurface.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(0.7.dp, palette.borderGold.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = group.heading,
                        fontFamily = UrduNastaliqFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = (fontSizeSp + 2f).sp,
                        lineHeight = ((fontSizeSp + 2f) * 2.0f).sp,
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        // Vertical genealogical line on the RTL start side
                        Box(
                            modifier = Modifier
                                .padding(vertical = 6.dp)
                                .width(2.5.dp)
                                .fillMaxHeight()
                                .background(palette.borderGold.copy(alpha = 0.6f), RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            group.members.forEach { member ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = member.number,
                                            fontFamily = UrduNaskhFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = fontSizeSp.sp,
                                            color = palette.accent
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = member.name,
                                            fontFamily = bodyFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = fontSizeSp.sp,
                                            lineHeight = bodyLineHeight.sp,
                                            color = palette.primaryInk
                                        )
                                    }
                                    if (!member.note.isNullOrBlank()) {
                                        Text(
                                            text = member.note,
                                            fontFamily = UrduNaskhFont,
                                            fontSize = (fontSizeSp - 2.5f).coerceAtLeast(13f).sp,
                                            lineHeight = ((fontSizeSp - 2.5f).coerceAtLeast(13f) * 1.6f).sp,
                                            color = palette.secondaryInk,
                                            modifier = Modifier.padding(start = 24.dp, top = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryChapterPageView(
    chapter: BookPage.StoryChapter,
    totalPages: Int,
    fontSizeSp: Float,
    scriptStyle: UrduScriptStyle
) {
    val palette = LocalBookPalette.current
    val bodyFont = scriptFont(scriptStyle)
    val bodyLineHeight = bodyLineHeight(fontSizeSp, scriptStyle)

    BookPageFrame(
        pageNumber = chapter.pageNumber,
        totalPages = totalPages,
        runningHeader = chapter.runningHeader,
        showRunningHeader = true
    ) {
        ChapterHeader(babNumber = chapter.babNumber, title = chapter.title)

        chapter.sections.forEachIndexed { sectionIndex, section ->
            if (!section.subheading.isNullOrBlank()) {
                if (sectionIndex > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OrnamentalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Surface(
                    color = palette.pageSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.7.dp, palette.borderGold.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = section.subheading,
                        fontFamily = UrduNastaliqFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = (fontSizeSp + 2f).sp,
                        lineHeight = ((fontSizeSp + 2f) * 2.0f).sp,
                        color = palette.accent,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            section.paragraphs.forEach { paragraph ->
                Text(
                    text = paragraph,
                    fontFamily = bodyFont,
                    fontSize = fontSizeSp.sp,
                    lineHeight = bodyLineHeight.sp,
                    color = palette.primaryInk,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun KhatamShudPageView(
    totalPages: Int,
    onReturnToCover: () -> Unit,
    onReturnToToc: () -> Unit
) {
    val palette = LocalBookPalette.current

    BookPageFrame(
        pageNumber = totalPages,
        totalPages = totalPages,
        runningHeader = "",
        showRunningHeader = false,
        showCornerOrnaments = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OrnamentalDivider()
            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "ختم شد",
                fontFamily = UrduNastaliqFont,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                lineHeight = 76.sp,
                color = palette.accent,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = BookContent.BOOK_TITLE,
                fontFamily = UrduNastaliqFont,
                fontSize = 20.sp,
                lineHeight = 40.sp,
                color = palette.secondaryInk,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))
            OrnamentalDivider()
            Spacer(modifier = Modifier.height(22.dp))

            Surface(
                color = palette.pageSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.9.dp, palette.borderGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(0.88f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${BookContent.WRITER_LABEL}: ${BookContent.WRITER_NAME}",
                        fontFamily = UrduNastaliqFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 40.sp,
                        color = palette.primaryInk,
                        textAlign = TextAlign.Center
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = palette.borderGold.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth(0.6f)
                    )
                    Text(
                        text = "${BookContent.HELPER_LABEL}: ${BookContent.HELPER_NAME}",
                        fontFamily = UrduNastaliqFont,
                        fontSize = 18.sp,
                        lineHeight = 36.sp,
                        color = palette.secondaryInk,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                Button(
                    onClick = onReturnToCover,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = if (palette.isDark) palette.pageBackground else PaperBg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("return_cover_button")
                ) {
                    Text(
                        text = "واپس سرورق",
                        fontFamily = UrduNaskhFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                OutlinedButton(
                    onClick = onReturnToToc,
                    border = BorderStroke(1.dp, palette.borderGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("return_toc_button")
                ) {
                    Text(
                        text = "فہرستِ مضامین",
                        fontFamily = UrduNaskhFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = palette.primaryInk
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterHeader(
    babNumber: String,
    title: String
) {
    val palette = LocalBookPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = palette.accent.copy(alpha = 0.12f),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(0.8.dp, palette.borderGold.copy(alpha = 0.5f))
        ) {
            Text(
                text = babNumber,
                fontFamily = UrduNaskhFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = palette.accent,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            fontFamily = UrduNastaliqFont,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            lineHeight = 52.sp,
            color = palette.primaryInk,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        OrnamentalDivider()
    }
}

private fun scriptFont(style: UrduScriptStyle): FontFamily =
    when (style) {
        UrduScriptStyle.NASTALIQ -> UrduNastaliqFont
        UrduScriptStyle.NASKH -> UrduNaskhFont
    }

private fun bodyLineHeight(fontSizeSp: Float, style: UrduScriptStyle): Float =
    when (style) {
        UrduScriptStyle.NASTALIQ -> fontSizeSp * 2.08f
        UrduScriptStyle.NASKH -> fontSizeSp * 1.72f
    }
