package com.app.totalslot.casinos.nkvz.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.totalslot.casinos.nkvz.model.GameState
import com.app.totalslot.casinos.nkvz.model.SlotConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel : ViewModel() {
    
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()
    
    private val _reelAnimations = MutableStateFlow(listOf(0, 0, 0))
    val reelAnimations: StateFlow<List<Int>> = _reelAnimations.asStateFlow()
    
    fun play(config: SlotConfig) {
        if (_gameState.value.isRolling || _gameState.value.balance < _gameState.value.wager) {
            if (_gameState.value.balance < _gameState.value.wager) {
                _gameState.value = _gameState.value.copy(message = "Not enough balance!")
            }
            return
        }

        viewModelScope.launch {
            _gameState.value = _gameState.value.copy(
                isRolling = true,
                balance = _gameState.value.balance - _gameState.value.wager,
                message = "Rolling...",
                lastWin = 0
            )
            
            animateReels(config)
            
            val results = List(3) { config.symbols.random() }
            _gameState.value = _gameState.value.copy(currentReels = results)
            
            delay(500)
            
            val winAmount = calculateWin(results, _gameState.value.wager)
            
            if (winAmount > 0) {
                _gameState.value = _gameState.value.copy(
                    balance = _gameState.value.balance + winAmount,
                    lastWin = winAmount,
                    message = "Win: $winAmount!",
                    isRolling = false
                )
            } else {
                _gameState.value = _gameState.value.copy(
                    message = "No luck",
                    isRolling = false,
                    lastWin = 0
                )
            }
        }
    }
    
    private suspend fun animateReels(config: SlotConfig) {
        val rollDurations = listOf(1500L, 2000L, 2500L)
        
        rollDurations.forEachIndexed { index, duration ->
            viewModelScope.launch {
                val startTime = System.currentTimeMillis()
                while (System.currentTimeMillis() - startTime < duration) {
                    val randomSymbols = _gameState.value.currentReels.toMutableList()
                    randomSymbols[index] = config.symbols.random()
                    _gameState.value = _gameState.value.copy(currentReels = randomSymbols)
                    delay(100)
                }
            }
        }
        
        delay(2500)
    }
    
    private fun calculateWin(reels: List<String>, wager: Int): Int {
        return when {
            reels[0] == reels[1] && reels[1] == reels[2] -> wager * 10
            reels[0] == reels[1] || reels[1] == reels[2] || reels[0] == reels[2] -> wager * 3
            else -> 0
        }
    }
    
    fun adjustWager(amount: Int) {
        val newWager = (_gameState.value.wager + amount).coerceIn(10, 100)
        _gameState.value = _gameState.value.copy(wager = newWager)
    }
    
    fun resetReels() {
        _gameState.value = _gameState.value.copy(
            currentReels = listOf("❓", "❓", "❓"),
            message = "",
            lastWin = 0
        )
    }
    
    fun resetGame() {
        _gameState.value = GameState()
    }
}