package com.example.meuacervo.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.meuacervo.model.Livro
import com.example.meuacervo.model.StatusLeitura
import com.example.meuacervo.ui.theme.MeuAcervoTheme

/*
MEUACERVO - TELA DA BIBLIOTECA (início)

Responsabilidades:
1. Listar os livros salvos no banco (LazyColumn).
2. Filtrar por situação de leitura (abas) e por texto.
3. Mostrar carregando, lista vazia ou nenhum resultado.
4. Abrir os detalhes de um livro.

O botão + (cadastro) fica no Scaffold do MeuAcervoApp, assim a
mensagem de sucesso (Snackbar) empurra o botão para cima em vez
de ficar por cima dele.

A tela NÃO acessa o banco. Ela recebe a lista pronta e avisa
quando algo acontece pela função onLivroClick
(state hoisting, como no MatchPlay).
*/

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibliotecaScreen(
    livros: List<Livro>,
    carregando: Boolean,
    onLivroClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {

    //============================================
    // Parte 1 - Estados da tela
    //============================================

    // Aba selecionada: 0 = Todos, 1 = Quero ler, 2 = Lendo, 3 = Lido
    var abaSelecionada by rememberSaveable { mutableIntStateOf(0) }

    // Texto digitado na pesquisa
    var pesquisa by rememberSaveable { mutableStateOf("") }

    // Nomes das abas: "Todos" + as descrições do enum
    val nomesAbas = listOf("Todos") + StatusLeitura.entries.map { it.descricao }

    //============================================
    // Parte 2 - Filtro da lista
    //============================================

    val livrosFiltrados = livros.filter { livro ->

        // Aba 0 aceita todos; as demais comparam com o enum
        val statusCombina = abaSelecionada == 0 ||
                livro.status == StatusLeitura.entries[abaSelecionada - 1]

        // Pesquisa por título ou autor, ignorando maiúsculas
        val textoCombina = pesquisa.isBlank() ||
                livro.titulo.contains(pesquisa.trim(), ignoreCase = true) ||
                livro.autor.contains(pesquisa.trim(), ignoreCase = true)

        statusCombina && textoCombina
    }

    //============================================
    // Parte 3 - Interface
    //============================================

    Box(modifier = modifier.fillMaxSize()) {

        Column(modifier = Modifier.fillMaxSize()) {

            Text(
                text = "MeuAcervo",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
            )

            Text(
                text = "${livros.size} livro(s) na sua biblioteca",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            // Campo de pesquisa
            OutlinedTextField(
                value = pesquisa,
                onValueChange = { pesquisa = it },
                label = { Text("Pesquisar por título ou autor") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            // Abas de filtro por situação de leitura
            PrimaryTabRow(selectedTabIndex = abaSelecionada) {

                nomesAbas.forEachIndexed { indice, nome ->

                    Tab(
                        selected = abaSelecionada == indice,
                        onClick = { abaSelecionada = indice },
                        text = { Text(text = nome, maxLines = 1) }
                    )
                }
            }

            // Conteúdo muda conforme a situação dos dados
            when {

                // Aguardando a primeira resposta do banco
                carregando -> {
                    MensagemCentral {
                        CircularProgressIndicator()
                    }
                }

                // Banco vazio
                livros.isEmpty() -> {
                    MensagemCentral {
                        Text(
                            text = "Sua biblioteca está vazia.\n" +
                                    "Toque no botão + para cadastrar o primeiro livro.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                // Existem livros, mas o filtro não encontrou nenhum
                livrosFiltrados.isEmpty() -> {
                    MensagemCentral {
                        Text(
                            text = "Nenhum livro encontrado com esse filtro.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                // Lista de livros
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),

                        // Espaço extra no fim para o botão + não cobrir o último item
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 16.dp,
                            end = 16.dp,
                            bottom = 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        items(
                            items = livrosFiltrados,
                            key = { livro -> livro.id }
                        ) { livro ->

                            LivroItem(
                                livro = livro,
                                onClick = { onLivroClick(livro.id) }
                            )
                        }
                    }
                }
            }
        }

    }
}


/*
Centraliza uma mensagem (texto ou indicador de carregamento)
na área disponível da tela.
*/
@Composable
private fun MensagemCentral(conteudo: @Composable () -> Unit) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        conteudo()
    }
}


/*
Cartão de um livro na lista: capa, título, autor,
situação e nota.
*/
@Composable
private fun LivroItem(
    livro: Livro,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            CapaLivro(
                caminho = livro.capaPath,
                modifier = Modifier
                    .width(64.dp)
                    .height(90.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {

                Text(
                    text = livro.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = livro.autor,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = livro.status.descricao,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                // Mostra as estrelas apenas quando existe nota
                if (livro.nota > 0) {
                    Estrelas(nota = livro.nota, tamanho = 16.dp)
                }
            }
        }
    }
}


/*
PREVIEW - permite ver a tela no Android Studio
com alguns livros de exemplo.
*/
@Preview(showBackground = true)
@Composable
private fun BibliotecaScreenPreview() {

    val exemplos = listOf(
        Livro(
            id = 1,
            titulo = "Dom Casmurro",
            autor = "Machado de Assis",
            status = StatusLeitura.LIDO,
            nota = 5
        ),
        Livro(
            id = 2,
            titulo = "O Hobbit",
            autor = "J. R. R. Tolkien",
            status = StatusLeitura.LENDO
        )
    )

    MeuAcervoTheme {
        BibliotecaScreen(
            livros = exemplos,
            carregando = false,
            onLivroClick = { }
        )
    }
}
