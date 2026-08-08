package com.tang.prm.feature.people.contacts.overlay

import androidx.compose.runtime.Composable
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.IntimacyTier
import com.tang.prm.ui.animation.composites.HolographicCardOverlay
import com.tang.prm.ui.theme.LocalIntimacyColors
import com.tang.prm.ui.animation.composites.HolographicConfig
import com.tang.prm.ui.theme.tokens.LocalMotionToken

@Composable
internal fun ContactCardOverlay(
    contact: Contact,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    onClose: () -> Unit,
    onContactClick: () -> Unit
) {
    val motion = LocalMotionToken.current
    val rarity = IntimacyTier.of(contact.intimacyScore)
    val rarityColor = LocalIntimacyColors.current.forTier(rarity)

    HolographicCardOverlay(
        isFlipped = isFlipped,
        onFlip = onFlip,
        onClose = onClose,
        config = HolographicConfig.default.copy(
            borderColor = rarityColor,
            borderAlpha = motion.alphaHalf,
            enablePulse = true,
            enableFloat = true,
            enableScanLine = true,
            enableShimmer = false,
            scanLineColor = rarityColor,
            shimmerColor = rarityColor
        ),
        frontContent = {
            ContactCardFront(
                contact = contact,
                rarity = rarity,
                onFlip = onFlip,
                shadowElevation = 20f, // Phase3-Custom: 20f 浮点阴影档位
            )
        },
        backContent = {
            ContactCardBack(
                contact = contact,
                rarity = rarity,
                onContactClick = onContactClick,
                onClose = onClose,
                shadowElevation = 20f, // Phase3-Custom: 20f 浮点阴影档位
            )
        }
    )
}
