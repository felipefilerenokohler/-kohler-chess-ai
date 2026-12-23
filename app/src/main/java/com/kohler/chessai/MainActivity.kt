package com.kohler.chessai

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF10131B)
                ) {
                    ChessHome(
                        onSpeak = { speak(it) }
                    )
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("pt", "BR"))
            ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kohler-chess")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
private fun ChessHome(onSpeak: (String) -> Unit) {
    val selected = remember { mutableStateOf<Int?>(null) }
    val board = remember {
        mutableStateOf(
            listOf(
                "♜","♞","♝","♛","♚","♝","♞","♜",
                "♟","♟","♟","♟","♟","♟","♟","♟",
                "","","","","","","","",
                "","","","","","","","",
                "","","","","","","","",
                "","","","","","","","",
                "♙","♙","♙","♙","♙","♙","♙","♙",
                "♖","♘","♗","♕","♔","♗","♘","♖"
            )
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "KOHLER CHESS AI",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Seu treinador de xadrez",
            color = Color(0xFFB7C0D0),
            fontSize = 14.sp
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF202838)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(10.dp)) {
                for (row in 0 until 8) {
                    Row {
                        for (col in 0 until 8) {
                            val index = row * 8 + col
                            val light = (row + col) % 2 == 0
                            val isSelected = selected.value == index
                            val squareColor = when {
                                isSelected -> Color(0xFFE6C35C)
                                light -> Color(0xFFE6E1D5)
                                else -> Color(0xFF71866F)
                            }
                            Surface(
                                modifier = Modifier
                                    .size(39.dp)
                                    .padding(1.dp)
                                    .clickable {
                                        selected.value = if (selected.value == index) null else index
                                    },
                                color = squareColor
                            ) {
                                BoxPiece(board.value[index])
                            }
                        }
                    }
                }
            }
        }

        Text(
            "Toque em uma casa para selecioná-la. A movimentação legal e a análise do motor serão adicionadas nas próximas etapas.",
            color = Color(0xFFB7C0D0),
            fontSize = 12.sp
        )

        Button(
            onClick = {
                onSpeak("Olá! Eu sou o Kohler Chess AI. Vamos estudar xadrez juntos.")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🔊 Testar voz em português")
        }

        Button(
            onClick = {
                onSpeak("A análise Stockfish ainda está sendo integrada. Esta versão inicial ainda não calcula a melhor jogada.")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Analisar posição")
        }

        Spacer(Modifier.weight(1f))
        Text(
            "VERSÃO INICIAL • 0.1.0",
            color = Color(0xFF778397),
            fontSize = 11.sp
        )
    }
}

@Composable
private fun BoxPiece(piece: String) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Text(
            piece,
            fontSize = 27.sp,
            color = if (piece in listOf("♙","♖","♘","♗","♕","♔")) Color.White else Color(0xFF171A20)
        )
    }
}
