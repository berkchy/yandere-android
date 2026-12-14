package app.yande.re.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import app.yande.re.R
import app.yande.re.ui.theme.AppHeader
import app.yande.re.ui.theme.AppRadius
import app.yande.re.ui.theme.AppSpacing

/**
 * Shared top bar for every primary tab (Explore, Favorites). One fixed
 * geometry — logo mark, title, height, surface tone and start padding —
 * so the header never jumps or resizes when switching tabs; only the
 * title and trailing [actions] differ per screen.
 */
@Composable
fun AppHeaderBar(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(AppHeader.TopBarHeight)
                .padding(horizontal = AppSpacing.Medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.ExtraSmall)
        ) {
            Image(
                painter = painterResource(R.drawable.app_logo),
                contentDescription = "App logo",
                modifier = Modifier.size(26.dp).clip(RoundedCornerShape(AppRadius.ExtraSmall)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(AppSpacing.ExtraSmall))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            actions()
        }
    }
}
