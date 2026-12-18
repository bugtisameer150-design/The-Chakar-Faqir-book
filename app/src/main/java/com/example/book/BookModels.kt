package com.example.book

sealed class BookPage(
    val pageNumber: Int,
    val tocTitle: String,
    val runningHeader: String
) {
    data object TitlePage : BookPage(
        pageNumber = 1,
        tocTitle = "سرورق",
        runningHeader = ""
    )

    data object TableOfContentsPage : BookPage(
        pageNumber = 2,
        tocTitle = "فہرستِ مضامین",
        runningHeader = "فہرستِ مضامین"
    )

    data class FamilyTreeChapter(
        val babNumber: String,
        val title: String,
        val bioFields: List<BioField>,
        val birthNote: String,
        val lineageGroups: List<LineageGroup>
    ) : BookPage(
        pageNumber = 3,
        tocTitle = "$babNumber: $title",
        runningHeader = "$babNumber — $title"
    )

    data class StoryChapter(
        val pageNo: Int,
        val babNumber: String,
        val title: String,
        val sections: List<ChapterSection>
    ) : BookPage(
        pageNumber = pageNo,
        tocTitle = "$babNumber: $title",
        runningHeader = "$babNumber — $title"
    )

    data object KhatamShudPage : BookPage(
        pageNumber = 9,
        tocTitle = "ختم شد",
        runningHeader = ""
    )
}

data class BioField(
    val label: String,
    val value: String
)

data class LineageGroup(
    val heading: String,
    val members: List<LineageMember>
)

data class LineageMember(
    val number: String,
    val name: String,
    val note: String? = null
)

data class ChapterSection(
    val subheading: String? = null,
    val paragraphs: List<String>
)

enum class UrduScriptStyle(val urduLabel: String) {
    NASTALIQ("نستعلیق"),
    NASKH("نسخ")
}

fun Int.toUrduDigits(): String {
    val urduDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return this.toString().map { ch ->
        if (ch in '0'..'9') urduDigits[ch - '0'] else ch
    }.joinToString("")
}
