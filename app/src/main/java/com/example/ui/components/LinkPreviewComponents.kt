package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LinkMetadataHelper
import com.example.ui.LumaStrings
import com.example.ui.theme.ObsidianOnSurface
import com.example.ui.theme.ObsidianOnSurfaceVariant
import com.example.ui.theme.ObsidianOutlineVariant
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceLow
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryContainer

@Composable
fun LumaBrandIcon(
    size: Dp = 40.dp,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    Image(
        painter = painterResource(id = R.drawable.lumanote_icon_liquid_glass),
        contentDescription = "LumaNote",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(shape)
            .border(1.dp, VioletPrimary.copy(alpha = 0.40f), shape)
    )
}

@Composable
fun LinkPreviewCard(
    linkUrl: String,
    linkTitle: String,
    linkDomain: String,
    strings: LumaStrings,
    showRemove: Boolean = true,
    onRemove: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resolvedDomain = linkDomain.ifBlank { LinkMetadataHelper.extractDomain(linkUrl) }.ifBlank { linkUrl }
    val resolvedTitle = linkTitle.ifBlank { resolvedDomain }
    val firstChar = resolvedDomain.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString()

    Surface(
        onClick = { LinkMetadataHelper.openUrlExternal(context, linkUrl) },
        modifier = modifier
            .fillMaxWidth()
            .testTag("link_preview_card"),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Domain / Favicon monogram badge
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(VioletPrimaryContainer.copy(alpha = 0.32f))
                    .border(1.dp, VioletPrimary.copy(alpha = 0.42f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (firstChar != null) {
                    Text(
                        text = firstChar,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = VioletPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = VioletPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = resolvedTitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = ObsidianOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Link,
                        contentDescription = null,
                        tint = VioletPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = resolvedDomain,
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // "Open in..." App Chooser button
            Surface(
                onClick = {
                    LinkMetadataHelper.openUrlWithChooser(
                        context = context,
                        url = linkUrl,
                        chooserTitle = strings.openLinkChooser
                    )
                },
                modifier = Modifier.testTag("link_open_chooser_btn"),
                shape = RoundedCornerShape(999.dp),
                color = ObsidianSurfaceLow.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = VioletPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = strings.openLinkChooser,
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianOnSurface,
                        maxLines = 1
                    )
                }
            }

            if (showRemove && onRemove != null) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("link_preview_remove_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = strings.removeLinkCd,
                        tint = ObsidianOnSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CompactCardLinkChip(
    linkUrl: String,
    linkTitle: String,
    linkDomain: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val domain = linkDomain.ifBlank { LinkMetadataHelper.extractDomain(linkUrl) }.ifBlank { linkUrl }
    val label = linkTitle.takeIf { it.isNotBlank() && it != domain } ?: domain

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { LinkMetadataHelper.openUrlExternal(context, linkUrl) }
            .testTag("card_compact_link_chip"),
        shape = RoundedCornerShape(10.dp),
        color = ObsidianSurface.copy(alpha = 0.80f),
        border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Link,
                contentDescription = null,
                tint = VioletPrimary,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ObsidianOnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
