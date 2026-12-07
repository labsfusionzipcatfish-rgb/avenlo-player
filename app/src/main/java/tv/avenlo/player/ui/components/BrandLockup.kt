package tv.avenlo.player.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.tv.material3.Text
import tv.avenlo.player.R
import tv.avenlo.player.ui.theme.AccentCyan
import tv.avenlo.player.ui.theme.AvenloTheme

/**
 * Avenlo logo lockup (brand mark + italic wordmark), drawn from the official artwork. Picks the white
 * logo on dark themes and the dark-green logo on light themes, judged from the theme's text colour.
 * [markSize] keeps the old call-site contract: it sets the logo height.
 */
@Composable
fun BrandLockup(
    modifier: Modifier = Modifier,
    markSize: Int = 36,
    @Suppress("UNUSED_PARAMETER") textSize: Int = 26,
) {
    val colors = AvenloTheme.colors
    val onDark = colors.textPrimary.luminance() > 0.5f
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(
            if (onDark) R.drawable.avenlo_logo_white else R.drawable.avenlo_logo_dark,
        ),
        contentDescription = stringResource(R.string.app_name),
        modifier = modifier.height((markSize * 1.15f).dp),
        contentScale = androidx.compose.ui.layout.ContentScale.FillHeight,
    )
}
