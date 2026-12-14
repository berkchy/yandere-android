package app.yande.re.ui

/**
 * Explore feed layouts. [STAGGERED] preserves the original adaptive
 * staggered-grid behaviour and stays the default; the others are one
 * tap away from the top-bar layout button / view menu.
 */
enum class FeedLayout(
    val storageValue: String,
    val label: String,
    val description: String
) {
    SINGLE_COLUMN(
        storageValue = "single_column",
        label = "Single column",
        description = "Large cards with metadata, one at a time"
    ),
    GRID_2_COLUMN(
        storageValue = "grid_2_column",
        label = "2-column grid",
        description = "Uniform two-column grid"
    ),
    STAGGERED(
        storageValue = "staggered",
        label = "Staggered grid",
        description = "Adaptive masonry grid (original view)"
    );

    fun next(): FeedLayout = entries[(ordinal + 1).mod(entries.size)]

    companion object {
        fun fromStorage(value: String?): FeedLayout =
            entries.firstOrNull { it.storageValue == value } ?: STAGGERED
    }
}
