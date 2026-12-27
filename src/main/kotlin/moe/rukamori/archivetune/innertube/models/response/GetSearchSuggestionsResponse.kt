/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.innertube.models.response

import kotlinx.serialization.Serializable
import moe.rukamori.archivetune.innertube.models.SearchSuggestions
import moe.rukamori.archivetune.innertube.models.SearchSuggestionsSectionRenderer
import moe.rukamori.archivetune.innertube.pages.SearchSuggestionPage

/**
 * YouTube Music answers in one of two layouts, chosen per visitor and kept for that visitor: one
 * section of queries then one of items, or a single shelf that mixes both.
 */
@Serializable
data class GetSearchSuggestionsResponse(
    val contents: List<Content>? = null,
) {
    @Serializable
    data class Content(
        val searchSuggestionsSectionRenderer: SearchSuggestionsSectionRenderer? = null,
        val sectionListRenderer: SuggestionSectionList? = null,
    )

    @Serializable
    data class SuggestionSectionList(
        val contents: List<Section>? = null,
    ) {
        @Serializable
        data class Section(
            // Same rows as the other layout, under another name.
            val musicShelfRenderer: SearchSuggestionsSectionRenderer? = null,
        )
    }

    fun toSearchSuggestions(): SearchSuggestions {
        val rows =
            contents.orEmpty().flatMap { content ->
                content.searchSuggestionsSectionRenderer?.contents.orEmpty() +
                    content.sectionListRenderer
                        ?.contents
                        .orEmpty()
                        .flatMap { it.musicShelfRenderer?.contents.orEmpty() }
            }
        return SearchSuggestions(
            queries =
                rows
                    .mapNotNull { row ->
                        row.searchSuggestionRenderer
                            ?.suggestion
                            ?.runs
                            ?.joinToString(separator = "") { it.text }
                    }.filter { it.isNotBlank() },
            recommendedItems =
                rows.mapNotNull { row ->
                    row.musicResponsiveListItemRenderer?.let(SearchSuggestionPage::fromMusicResponsiveListItemRenderer)
                },
        )
    }
}
