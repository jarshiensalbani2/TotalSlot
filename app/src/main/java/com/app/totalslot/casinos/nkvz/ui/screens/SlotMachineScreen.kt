package com.app.totalslot.casinos.nkvz.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.totalslot.casinos.nkvz.model.SlotConfig
import com.app.totalslot.casinos.nkvz.ui.theme.*
import com.app.totalslot.casinos.nkvz.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun SlotMachineScreen(
    config: SlotConfig,
    onBack: () -> Unit,
    viewModel: GameViewModel = viewModel()
) {
    val gameState by viewModel.gameState.collectAsState()
    
    LaunchedEffect(config.id) {
        viewModel.resetReels()
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(config.backgroundColor, config.reelColor, config.backgroundColor)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = config.buttonColor
                    )
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                
                Text(
                    text = config.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = LightBlue,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.width(48.dp))
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            GameInfoPanel(
                balance = gameState.balance,
                wager = gameState.wager,
                lastWin = gameState.lastWin,
                message = gameState.message
            )
            
            Spacer(modifier = Modifier.height(30.dp))
            
            ReelsDisplay(
                reels = gameState.currentReels,
                isRolling = gameState.isRolling,
                reelColor = config.reelColor
            )
            
            Spacer(modifier = Modifier.height(30.dp))
            
            WagerControl(
                currentWager = gameState.wager,
                onIncrease = { viewModel.adjustWager(10) },
                onDecrease = { viewModel.adjustWager(-10) },
                buttonColor = config.buttonColor,
                enabled = !gameState.isRolling
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            PlayButton(
                onClick = { viewModel.play(config) },
                enabled = !gameState.isRolling && gameState.balance >= gameState.wager,
                isRolling = gameState.isRolling,
                buttonColor = config.buttonColor
            )
            
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun GameInfoPanel(
    balance: Int,
    wager: Int,
    lastWin: Int,
    message: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkBlue.copy(alpha = 0.8f)
        ),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                InfoItem("Balance", balance.toString(), GoldAccent)
                InfoItem("Wager", wager.toString(), SkyBlue)
            }
            
            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                AnimatedContent(
                    targetState = message,
                    transitionSpec = {
                        fadeIn() + slideInVertically() with fadeOut()
                    },
                    label = "message"
                ) { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (lastWin > 0) WinGreen else LightBlue,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun InfoItem(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = SilverAccent
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp
        )
    }
}

@Composable
fun ReelsDisplay(
    reels: List<String>,
    isRolling: Boolean,
    reelColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = reelColor
        ),
        elevation = CardDefaults.cardElevation(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            reels.forEachIndexed { index, symbol ->
                ReelSlot(
                    symbol = symbol,
                    isRolling = isRolling,
                    delay = index * 200
                )
            }
        }
    }
}

@Composable
fun ReelSlot(
    symbol: String,
    isRolling: Boolean,
    delay: Int
) {
    var rotation by remember { mutableStateOf(0f) }
    
    LaunchedEffect(isRolling) {
        if (isRolling) {
            rotation = 0f
        }
    }
    
    val infiniteTransition = rememberInfiniteTransition(label = "reel")
    val animatedRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isRolling) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isRolling) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )
    
    Box(
        modifier = Modifier
            .size(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(NavyBlue)
            .scale(scale)
            .rotate(if (isRolling) animatedRotation else 0f),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            fontSize = 56.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun WagerControl(
    currentWager: Int,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    buttonColor: Color,
    enabled: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkBlue.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onDecrease,
                enabled = enabled && currentWager > 10,
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor
                ),
                shape = CircleShape,
                modifier = Modifier.size(60.dp)
            ) {
                Text("−", fontSize = 32.sp, fontWeight = FontWeight.Bold)
            }
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Wager",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverAccent
                )
                Text(
                    text = currentWager.toString(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Button(
                onClick = onIncrease,
                enabled = enabled && currentWager < 100,
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor
                ),
                shape = CircleShape,
                modifier = Modifier.size(60.dp)
            ) {
                Text("+", fontSize = 32.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PlayButton(
    onClick: () -> Unit,
    enabled: Boolean,
    isRolling: Boolean,
    buttonColor: Color
) {
    val scale by animateFloatAsState(
        targetValue = if (isRolling) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "button_scale"
    )
    
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 32.dp)
            .scale(scale),
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            disabledContainerColor = buttonColor.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(40.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 8.dp,
            pressedElevation = 4.dp
        )
    ) {
        Text(
            text = if (isRolling) "🎰 Rolling..." else "🎰 PLAY 🎰",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp
        )
    }
}

