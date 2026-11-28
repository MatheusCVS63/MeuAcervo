package com.example.meuacervo.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.meuacervo.viewmodel.LivroViewModel
import kotlinx.coroutines.launch

/*
MEUACERVO - COORDENADOR DE TELAS (navegação)

Este arquivo controla qual tela o usuário está vendo.

Mapa de navegação:

  Barra inferior (sempre visível)
  ├── Biblioteca ──► Detalhes/{livroId} ──► Cadastro?livroId={id} (editar)
  │        └──────► Cadastro (novo livro)
  └── Resumo

As telas Detalhes e Cadastro escondem a barra inferior, pois
são telas de tarefa, e não destinos principais.
*/


// Nomes (rotas) de cada tela
private object Rotas {

    const val BIBLIOTECA = "biblioteca"
    const val RESUMO = "resumo"

    // As chaves {livroId} indicam argumentos recebidos pela rota
    const val DETALHES = "detalhes/{livroId}"
    const val CADASTRO = "cadastro?livroId={livroId}"

    // Funções que montam a rota com o id real
    fun detalhes(livroId: Long) = "detalhes/$livroId"
    fun cadastro(livroId: Long = -1L) = "cadastro?livroId=$livroId"
}


// Descreve cada botão da barra inferior
private data class ItemMenu(
    val rota: String,
    val titulo: String,
    val icone: ImageVector
)

private val itensMenu = listOf(
    ItemMenu(Rotas.BIBLIOTECA, "Biblioteca", Icons.Default.Home),
    ItemMenu(Rotas.RESUMO, "Resumo", Icons.Default.Star)
)


@Composable
fun MeuAcervoApp() {

    //============================================
    // Parte 1 - Controladores e estados
    //============================================

    val navController = rememberNavController()

    // ViewModels ligados à Activity: sobrevivem à rotação da tela
    val livroViewModel: LivroViewModel = viewModel()

    // Estados observados da interface
    val livros by livroViewModel.livros.collectAsState()
    val carregando by livroViewModel.carregando.collectAsState()

    // Rota da tela atual (para marcar o item do menu e esconder a barra)
    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route

    // Mensagens curtas (Snackbar) para feedback ao usuário
    val snackbarHostState = remember { SnackbarHostState() }
    val escopo = rememberCoroutineScope()

    val mostrarMensagem: (String) -> Unit = { texto ->
        escopo.launch {
            snackbarHostState.showSnackbar(texto)
        }
    }

    //============================================
    // Parte 2 - Estrutura da tela (Scaffold)
    //============================================

    Scaffold(

        snackbarHost = { SnackbarHost(snackbarHostState) },

        // Botão + aparece somente na Biblioteca.
        // Por estar no Scaffold, ele sobe quando uma mensagem aparece.
        floatingActionButton = {

            if (rotaAtual == Rotas.BIBLIOTECA) {

                FloatingActionButton(
                    onClick = {
                        navController.navigate(Rotas.cadastro())
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Cadastrar livro"
                    )
                }
            }
        },

        // A barra inferior só aparece nas duas telas principais
        bottomBar = {

            if (itensMenu.any { it.rota == rotaAtual }) {

                NavigationBar {

                    itensMenu.forEach { item ->

                        NavigationBarItem(
                            selected = rotaAtual == item.rota,

                            onClick = {
                                navController.navigate(item.rota) {

                                    // Volta até o início para não empilhar telas
                                    popUpTo(Rotas.BIBLIOTECA) {
                                        saveState = true
                                    }

                                    // Evita abrir a mesma tela duas vezes
                                    launchSingleTop = true

                                    // Restaura o estado da aba (ex.: posição da lista)
                                    restoreState = true
                                }
                            },

                            icon = {
                                Icon(
                                    imageVector = item.icone,
                                    contentDescription = item.titulo
                                )
                            },

                            label = { Text(item.titulo) }
                        )
                    }
                }
            }
        }

    ) { innerPadding ->

        //============================================
        // Parte 3 - Destinos (NavHost)
        //============================================

        NavHost(
            navController = navController,
            startDestination = Rotas.BIBLIOTECA,
            modifier = Modifier.padding(innerPadding)
        ) {

            // ---------- BIBLIOTECA ----------
            composable(Rotas.BIBLIOTECA) {

                BibliotecaScreen(
                    livros = livros,
                    carregando = carregando,

                    onLivroClick = { livroId ->
                        // Envia o id do livro para a tela de detalhes
                        navController.navigate(Rotas.detalhes(livroId))
                    }
                )
            }

            // ---------- RESUMO ----------
            composable(Rotas.RESUMO) {

                ResumoScreen(
                    livros = livros,
                    carregando = carregando
                )
            }

            // ---------- DETALHES ----------
            composable(
                route = Rotas.DETALHES,
                arguments = listOf(
                    navArgument("livroId") { type = NavType.LongType }
                )
            ) { entrada ->

                // Lê o id recebido pela rota
                val livroId = entrada.arguments?.getLong("livroId") ?: -1L

                // Procura o livro na lista que veio do banco
                val livro = livros.firstOrNull { it.id == livroId }

                DetalhesScreen(
                    livro = livro,
                    carregando = carregando,
                    onVoltar = { navController.popBackStack() },

                    onEditar = { id ->
                        navController.navigate(Rotas.cadastro(id))
                    },

                    onExcluir = { livroParaExcluir ->
                        livroViewModel.excluir(livroParaExcluir) {
                            mostrarMensagem("Livro excluído.")
                            navController.popBackStack()
                        }
                    },

                    onMensagem = mostrarMensagem
                )
            }

            // ---------- CADASTRO / EDIÇÃO ----------
            composable(
                route = Rotas.CADASTRO,
                arguments = listOf(
                    navArgument("livroId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { entrada ->

                val livroId = entrada.arguments?.getLong("livroId") ?: -1L

                CadastroScreen(
                    livroId = livroId,
                    livros = livros,
                    carregando = carregando,

                    onSalvar = { livro, capaAnterior ->
                        livroViewModel.salvar(livro, capaAnterior) {

                            val acao = if (livro.id == 0L) "cadastrado" else "atualizado"
                            mostrarMensagem("Livro $acao com sucesso!")

                            navController.popBackStack()
                        }
                    },

                    onVoltar = { navController.popBackStack() },

                    onMensagem = mostrarMensagem
                )
            }
        }
    }
}
