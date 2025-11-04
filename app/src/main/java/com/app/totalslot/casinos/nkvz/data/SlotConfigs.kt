package com.app.totalslot.casinos.nkvz.data

import com.app.totalslot.casinos.nkvz.model.SlotConfig
import com.app.totalslot.casinos.nkvz.ui.theme.*
import androidx.compose.ui.graphics.Color

object SlotConfigs {
    val classicSlot = SlotConfig(
        id = 1,
        name = "Classic",
        backgroundColor = DarkBlue,
        symbols = listOf("🍒", "🍋", "🍊", "🍇", "⭐", "💎", "7️⃣"),
        buttonColor = RoyalBlue,
        reelColor = NavyBlue
    )
    
    val oceanSlot = SlotConfig(
        id = 2,
        name = "Ocean",
        backgroundColor = DeepBlue,
        symbols = listOf("🐠", "🐙", "🦈", "🐚", "⚓", "🌊", "💰"),
        buttonColor = ElectricBlue,
        reelColor = Color(0xFF003366)
    )
    
    val spaceSlot = SlotConfig(
        id = 3,
        name = "Space",
        backgroundColor = Color(0xFF000B1F),
        symbols = listOf("🚀", "🌟", "🪐", "👽", "🛸", "🌙", "💫"),
        buttonColor = SkyBlue,
        reelColor = Color(0xFF001233)
    )
    
    fun getAllSlots() = listOf(classicSlot, oceanSlot, spaceSlot)
}

