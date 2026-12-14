package app.yande.re.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Shared shape / spacing tokens so the top bar, search capsule, pagination
 * controls, cards and bottom navigation all speak the same visual language.
 */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(AppRadius.ExtraSmall),
    small = RoundedCornerShape(AppRadius.Control),
    medium = RoundedCornerShape(AppRadius.Medium),
    large = RoundedCornerShape(AppRadius.Card),
    extraLarge = RoundedCornerShape(AppRadius.ExtraLarge)
)

object AppRadius {
    val ExtraSmall = 8.dp
    /** Pagination buttons, rating toggle pills, chips. */
    val Control = 16.dp
    val Medium = 20.dp
    /** Post cards: large grouped rounding, Metrolist-style. */
    val Card = 24.dp
    val ExtraLarge = 32.dp
    /** Fully-rounded search capsule (half of the search height). */
    val Search = 24.dp
}

object AppSpacing {
    val ExtraSmall = 4.dp
    val Small = 8.dp
    val Medium = 12.dp
    val Large = 16.dp
    val ExtraLarge = 24.dp
}

/** Compact header geometry: keeps the feed high on screen. */
object AppHeader {
    val TopBarHeight = 52.dp
    val SearchHeight = 48.dp
    val ControlHeight = 36.dp
    val ControlSize = 32.dp
}

/**
 * Feed grid padding / gutters, shared by every layout mode. The 12dp top
 * inset gives the first row clean breathing room under the header (no
 * clipped/half-visible strip at the top of the grid).
 */
object AppFeed {
    val Padding = 12.dp
    val Spacing = 12.dp
    val SingleColumnSpacing = 16.dp
}
