package com.example.navegaoquiz

import android.media.MediaPlayer
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.text.Normalizer
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navigationController = rememberNavController()
            var quizStartElapsedMs by rememberSaveable { mutableStateOf<Long?>(null) }

            NavHost(
                navController = navigationController,
                startDestination = "home",
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(350)
                    ) + fadeIn(animationSpec = tween(350))
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(350)
                    ) + fadeOut(animationSpec = tween(350))
                },
                popEnterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(300)
                    ) + fadeIn(animationSpec = tween(300))
                },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(300)
                    ) + fadeOut(animationSpec = tween(300))
                }
            ) {
                composable("home") {
                    TelaHome(
                        onClickIniciar = {
                            quizStartElapsedMs = SystemClock.elapsedRealtime()
                            navigationController.navigate("pista1")
                        }
                    )
                }

                composable("pista1") {
                    TelaPista(
                        charada = "Pista 1: Quem é o maior jogador de basquete da história?",
                        respostaCorreta = "Lebron James",
                        onClickProxima = { navigationController.navigate("pista2") },
                        onClickVoltar = { navigationController.popBackStack() },
                        imagemRes = R.drawable.duvida,
                        imagemDescricao = "Pista 1"
                    )
                }

                composable("pista2") {
                    TelaPista(
                        charada = "Pista 2: Quem é o maior pontuador da história da NBA?",
                        respostaCorreta = "LeBron James",
                        onClickProxima = { navigationController.navigate("pista3") },
                        onClickVoltar = { navigationController.popBackStack() },
                        imagemRes = R.drawable.duvida2,
                        imagemDescricao = "Pista 2"
                    )
                }

                composable("pista3") {
                    TelaPista(
                        charada = "Pista 3: Quem levou um monte de pereba até o título?",
                        respostaCorreta = "LeBron James",
                        onClickProxima = {
                            navigationController.navigate("tesouro") {
                                popUpTo("home") { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onClickVoltar = { navigationController.popBackStack() },
                        imagemRes = R.drawable.jrsmith,
                        imagemDescricao = "Pista 3",
                    )
                }

                composable("tesouro") {
                    val tempoTotalMs = remember(quizStartElapsedMs) {
                        val inicio = quizStartElapsedMs ?: SystemClock.elapsedRealtime()
                        (SystemClock.elapsedRealtime() - inicio).coerceAtLeast(0L)
                    }

                    TelaTesouro(
                        tempoTotalMs = tempoTotalMs,
                        onClickVoltarParaInicio = {
                            quizStartElapsedMs = null
                            navigationController.navigate("home") {
                                popUpTo("home") { inclusive = true }
                            }
                        },
                        onClickRecomecar = {
                            quizStartElapsedMs = null
                            navigationController.navigate("home") {
                                popUpTo("home") { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}


@Composable
fun TelaHome(onClickIniciar: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Caça ao Tesouro", fontSize = 32.sp, modifier = Modifier.padding(bottom = 16.dp))
        Button(onClick = onClickIniciar) {
            Text("Iniciar a jornada")
        }
    }
}

@Composable
fun TelaPista(
    charada: String,
    respostaCorreta: String,
    onClickProxima: () -> Unit,
    onClickVoltar: () -> Unit,
    imagemRes: Int? = null,
    imagemDescricao: String? = null
) {
    var respostaUsuario by rememberSaveable { mutableStateOf("") }
    var mostrarErro by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = charada,
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        OutlinedTextField(
            value = respostaUsuario,
            onValueChange = {
                respostaUsuario = it
                mostrarErro = false
            },
            label = { Text("Sua resposta") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (mostrarErro) {
            Text(
                text = "Resposta incorreta. Tente novamente.",
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Button(
            onClick = {
                if (respostaEstaCorreta(respostaUsuario, respostaCorreta)) {
                    onClickProxima()
                } else {
                    mostrarErro = true
                }
            },
            modifier = Modifier.padding(8.dp),
            enabled = respostaUsuario.isNotBlank()
        ) {
            Text("Próxima Pista")
        }

        Button(onClick = onClickVoltar) {
            Text("Voltar")
        }

        if (imagemRes != null) {
            Image(
                painter = painterResource(id = imagemRes),
                contentDescription = imagemDescricao,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .padding(top = 20.dp)
                    .fillMaxWidth(0.9f)
                    .heightIn(min = 220.dp, max = 320.dp)
            )
        }
    }
}

@Composable
fun TelaTesouro(
    tempoTotalMs: Long,
    onClickVoltarParaInicio: () -> Unit,
    onClickRecomecar: () -> Unit
) {
    val context = LocalContext.current

    BackHandler {
        onClickVoltarParaInicio()
    }

    DisposableEffect(Unit) {
        val mediaPlayer = MediaPlayer.create(context, R.raw.lebron)
        mediaPlayer.start()

        onDispose {
            mediaPlayer.stop()
            mediaPlayer.release()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Lebron James!", fontSize = 24.sp, modifier = Modifier.padding(16.dp))
        Text("Você encontrou o tesouro!", fontSize = 20.sp, modifier = Modifier.padding(bottom = 16.dp))
        Text("Tempo total: ${formatarTempo(tempoTotalMs)}", fontSize = 18.sp)

        Image(
            painter = painterResource(id = R.drawable.lebron),
            contentDescription = "Tesouro",
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Button(onClick = onClickRecomecar) {
            Text("Recomeçar")
        }
    }
}

private fun respostaEstaCorreta(respostaUsuario: String, respostaCorreta: String): Boolean {
    return normalizarTexto(respostaUsuario) == normalizarTexto(respostaCorreta)
}

private fun normalizarTexto(texto: String): String {
    return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
        .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        .lowercase(Locale.getDefault())
}

private fun formatarTempo(tempoMs: Long): String {
    val totalSegundos = tempoMs / 1000
    val minutos = totalSegundos / 60
    val segundos = totalSegundos % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutos, segundos)
}
