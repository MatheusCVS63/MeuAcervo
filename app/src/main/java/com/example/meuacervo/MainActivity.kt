package com.example.meuacervo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.meuacervo.ui.MeuAcervoApp
import com.example.meuacervo.ui.theme.MeuAcervoTheme

/*
MEUACERVO - MainActivity

A MainActivity apenas inicializa o aplicativo.
Toda a lógica e as telas ficam nos outros pacotes
(model, data, viewmodel, ui...).
*/

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Permite utilizar toda a área da tela
        enableEdgeToEdge()

        // Define a interface com Jetpack Compose
        setContent {

            // Aplica o tema visual e abre o coordenador de telas
            MeuAcervoTheme {
                MeuAcervoApp()
            }
        }
    }
}
