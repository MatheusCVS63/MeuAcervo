package com.example.meuacervo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.meuacervo.model.Livro
import com.example.meuacervo.model.StatusLeitura
import com.example.meuacervo.ui.theme.MeuAcervoTheme

/*
MEUACERVO - TELA DE RESUMO

Calcula estatísticas a partir da lista de livros salva no banco
usando funções de coleções do Kotlin: count, filter, sumOf,
map e average.

A tela se atualiza sozinha: ao cadastrar, editar ou excluir um
livro, a lista muda e os números são recalculados.
*/

@Composable
fun ResumoScreen(
    livros: List<Livro>,
    carregando: Boolean,
    modifier: Modifier = Modifier
) {

    //============================================
    // Parte 1 - Cálculo das estatísticas
    //============================================

    val total = livros.size

    // Quantidade de livros em cada situação
    val quantidadeQueroLer = livros.count { it.status == StatusLeitura.QUERO_LER }
    val quantidadeLendo = livros.count { it.status == StatusLeitura.LENDO }
    val quantidadeLidos = livros.count { it.status == StatusLeitura.LIDO }

    // Soma das páginas dos livros lidos (páginas vazias contam como zero)
    val paginasLidas = livros
        .filter { it.status == StatusLeitura.LIDO }
        .sumOf { it.paginas ?: 0 }

    // Média apenas dos livros que receberam nota
    val notas = livros.filter { it.nota > 0 }.map { it.nota }
    val notaMedia = if (notas.isEmpty()) 0.0 else notas.average()

    // Fração de livros já lidos, usada na barra de progresso
    val progresso = if (total == 0) 0f else quantidadeLidos.toFloat() / total

    //============================================
    // Parte 2 - Interface
    //============================================

    if (carregando) {

        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

    } else {

        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Resumo da leitura",
                style = MaterialTheme.typography.headlineMedium
            )

            if (total == 0) {

                Text(
                    text = "Ainda não há livros cadastrados. " +
                            "Cadastre livros para acompanhar suas estatísticas.",
                    style = MaterialTheme.typography.bodyLarge
                )

            } else {

                // Progresso geral
                Card(modifier = Modifier.fillMaxWidth()) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Você leu $quantidadeLidos de $total livro(s)",
                            style = MaterialTheme.typography.titleMedium
                        )

                        LinearProgressIndicator(
                            progress = { progresso },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Quantidade por situação
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    CartaoNumero(
                        titulo = StatusLeitura.QUERO_LER.descricao,
                        valor = quantidadeQueroLer.toString(),
                        modifier = Modifier.weight(1f)
                    )

                    CartaoNumero(
                        titulo = StatusLeitura.LENDO.descricao,
                        valor = quantidadeLendo.toString(),
                        modifier = Modifier.weight(1f)
                    )

                    CartaoNumero(
                        titulo = StatusLeitura.LIDO.descricao,
                        valor = quantidadeLidos.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    CartaoNumero(
                        titulo = "Páginas lidas",
                        valor = paginasLidas.toString(),
                        modifier = Modifier.weight(1f)
                    )

                    CartaoNumero(
                        titulo = "Nota média",
                        valor = if (notas.isEmpty()) "-" else "%.1f".format(notaMedia),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}


/*
Cartão pequeno com um número em destaque e uma legenda.
*/
@Composable
private fun CartaoNumero(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {

    Card(modifier = modifier) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = valor,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}


/*
PREVIEW - resumo com livros de exemplo
*/
@Preview(showBackground = true)
@Composable
private fun ResumoScreenPreview() {

    val exemplos = listOf(
        Livro(
            id = 1,
            titulo = "Dom Casmurro",
            autor = "Machado de Assis",
            paginas = 256,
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
        ResumoScreen(
            livros = exemplos,
            carregando = false
        )
    }
}
