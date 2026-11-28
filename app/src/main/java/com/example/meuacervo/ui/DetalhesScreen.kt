package com.example.meuacervo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.meuacervo.model.Livro
import com.example.meuacervo.model.StatusLeitura
import com.example.meuacervo.ui.theme.MeuAcervoTheme
import com.example.meuacervo.util.Compartilhar

/*
MEUACERVO - TELA DE DETALHES

Recebe o livro que foi escolhido na lista (encontrado pelo id
enviado na navegação) e permite:
- Editar (abre o formulário com o mesmo id)
- Compartilhar (Intent ACTION_SEND)
- Excluir (com confirmação em AlertDialog)
*/

@Composable
fun DetalhesScreen(
    livro: Livro?,
    carregando: Boolean,
    onVoltar: () -> Unit,
    onEditar: (Long) -> Unit,
    onExcluir: (Livro) -> Unit,
    onMensagem: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    // Controla a exibição do diálogo de confirmação
    var mostrarConfirmacao by rememberSaveable { mutableStateOf(false) }

    // Livro ainda não disponível: carregando ou não encontrado
    if (livro == null) {

        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            if (carregando) {
                CircularProgressIndicator()
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Livro não encontrado.")
                    TextButton(onClick = onVoltar) {
                        Text("Voltar")
                    }
                }
            }
        }

        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Cabeçalho com botão de voltar
        Row(verticalAlignment = Alignment.CenterVertically) {

            IconButton(onClick = onVoltar) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar"
                )
            }

            Text(
                text = "Detalhes",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        // Capa e informações principais
        Row {

            CapaLivro(
                caminho = livro.capaPath,
                modifier = Modifier
                    .width(130.dp)
                    .height(190.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    text = livro.titulo,
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = livro.autor,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = livro.status.descricao,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                // Ano e páginas só aparecem se foram preenchidos
                if (livro.anoPublicacao != null) {
                    Text("Publicado em ${livro.anoPublicacao}")
                }

                if (livro.paginas != null) {
                    Text("${livro.paginas} páginas")
                }

                if (livro.nota > 0) {
                    Estrelas(nota = livro.nota, tamanho = 24.dp)
                }
            }
        }

        HorizontalDivider()

        // Anotações
        Text(
            text = "Anotações",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = livro.anotacoes.ifBlank { "Nenhuma anotação cadastrada." },
            style = MaterialTheme.typography.bodyLarge
        )

        HorizontalDivider()

        // Botão principal: editar
        Button(
            onClick = { onEditar(livro.id) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null
            )
            Text(
                text = "Editar",
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // Compartilhar
        OutlinedButton(
            onClick = {
                val abriu = Compartilhar.enviar(context, livro)

                if (!abriu) {
                    onMensagem("Nenhum aplicativo disponível para compartilhar.")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = null
            )
            Text(
                text = "Compartilhar",
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // Excluir (pede confirmação antes)
        OutlinedButton(
            onClick = { mostrarConfirmacao = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
            Text(
                text = "Excluir",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }

    // Diálogo de confirmação: evita perder o livro por um clique acidental
    if (mostrarConfirmacao) {

        AlertDialog(
            onDismissRequest = { mostrarConfirmacao = false },

            title = { Text("Excluir livro?") },

            text = {
                Text("\"${livro.titulo}\" será removido da sua biblioteca. Essa ação não pode ser desfeita.")
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarConfirmacao = false
                        onExcluir(livro)
                    }
                ) {
                    Text("Excluir")
                }
            },

            dismissButton = {
                TextButton(onClick = { mostrarConfirmacao = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}


/*
PREVIEW - tela de detalhes com um livro de exemplo
*/
@Preview(showBackground = true)
@Composable
private fun DetalhesScreenPreview() {

    val exemplo = Livro(
        id = 1,
        titulo = "Dom Casmurro",
        autor = "Machado de Assis",
        anoPublicacao = 1899,
        paginas = 256,
        status = StatusLeitura.LIDO,
        nota = 5,
        anotacoes = "Ótimo romance sobre ciúme e dúvida."
    )

    MeuAcervoTheme {
        DetalhesScreen(
            livro = exemplo,
            carregando = false,
            onVoltar = { },
            onEditar = { },
            onExcluir = { },
            onMensagem = { }
        )
    }
}
