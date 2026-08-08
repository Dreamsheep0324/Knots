package com.tang.prm.feature.circle.card

import androidx.compose.runtime.Composable
import com.tang.prm.domain.model.IntimacyTier
import com.tang.prm.domain.model.Contact
import com.tang.prm.ui.animation.composites.HolographicCardOverlay
import com.tang.prm.ui.animation.composites.HolographicConfig
import com.tang.prm.ui.theme.LocalIntimacyColors

@Composable
internal fun FullscreenCardOverlay(
    contact: Contact,
    waveformType: String,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    onClose: () -> Unit,
    onRemove: () -> Unit,
    onContactClick: () -> Unit
) {
    val rarity = IntimacyTier.of(contact.intimacyScore)
    val rarityColor = LocalIntimacyColors.current.forTier(rarity)

    HolographicCardOverlay(
        isFlipped = isFlipped,
        onFlip = onFlip,
        onClose = onClose,
        config = HolographicConfig.default.copy(
            borderColor = rarityColor,
            enablePulse = true,
            enableFloat = true,
            enableScanLine = true,
            enableShimmer = true,
            scanLineColor = rarityColor,
            shimmerColor = rarityColor
        ),
        frontContent = {
            TerminalCardFrontV2(
                contact = contact,
                rarity = rarity,
                waveformType = waveformType,
                onFlip = onFlip,
                shadowElevation = 20f, // Phase3-Custom: 20f 浮点阴影档位
            )
        },
        backContent = {
            TerminalCardBackV2(
                contact = contact,
                rarity = rarity,
                onContactClick = onContactClick,
                onRemove = onRemove,
                shadowElevation = 20f, // Phase3-Custom: 20f 浮点阴影档位
            )
        }
    )
}
