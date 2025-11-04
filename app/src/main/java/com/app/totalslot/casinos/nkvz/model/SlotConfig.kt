package com.app.totalslot.casinos.nkvz.model

import androidx.compose.ui.graphics.Color

data class SlotConfig(
    val id: Int,
    val name: String,
    val backgroundColor: Color,
    val symbols: List<String>,
    val buttonColor: Color,
    val reelColor: Color
)

data class GameState(
    val balance: Int = 1000,
    val wager: Int = 10,
    val currentReels: List<String> = listOf("❓", "❓", "❓"),
    val isRolling: Boolean = false,
    val lastWin: Int = 0,
    val message: String = ""
)

