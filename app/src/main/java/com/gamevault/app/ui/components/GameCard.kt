package com.gamevault.app.ui.components
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gamevault.app.domain.model.Game
@Composable fun GameCard(game:Game,onOpen:()->Unit){Card(Modifier.fillMaxWidth().clickable(onClick=onOpen)){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(76.dp).background(Color(game.color),RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center){Icon(Icons.Default.SportsEsports,null,Modifier.size(38.dp))};Spacer(Modifier.width(12.dp));Column{Text(game.name,style=MaterialTheme.typography.titleMedium);Text("${game.platform} • ${game.genre}");Text("Note ${game.rating}/5 • ${game.price} €",color=MaterialTheme.colorScheme.secondary)}}}}
