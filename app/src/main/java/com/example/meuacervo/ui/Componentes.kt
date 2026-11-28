package com.example.meuacervo.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.meuacervo.ui.theme.Dourado
import com.example.meuacervo.util.ImagemUtils

/*
MEUACERVO - Componentes reutilizados em várias telas

Aqui ficam pedaços de interface que aparecem mais de uma vez:
- CapaLivro: mostra a foto da capa (ou um ícone se não houver)
- Estrelas: mostra ou permite escolher a nota do livro
 */


/*
CAPA DO LIVRO

Recebe o caminho do arquivo salvo no banco e mostra a imagem
já redimensionada (ImagemUtils.resize, como na aula 5).
Se não existir capa, aparece um livro desenhado.
*/
@Composable
fun CapaLivro(
    caminho: String?,
    modifier: Modifier = Modifier
) {

    // remember(caminho): só lê o arquivo de novo quando o caminho muda
    val imagem = remember(caminho) {
        if (caminho == null) {
            null
        } else {
            ImagemUtils.carregarImagem(caminho)?.asImageBitmap()
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer),

        contentAlignment = Alignment.Center
    ) {

        if (imagem != null) {
            Image(
                bitmap = imagem,
                contentDescription = "Capa do livro",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        } else {
            Text(
                text = "📖",
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}


/*
ESTRELAS DA NOTA

Se onNotaChange for informado, as estrelas são clicáveis
(usadas no formulário). Se for null, apenas exibem a nota
(usadas na lista e nos detalhes).
Clicar na estrela da nota atual remove a nota (volta para 0).
*/
@Composable
fun Estrelas(
    nota: Int,
    modifier: Modifier = Modifier,
    tamanho: Dp = 20.dp,
    onNotaChange: ((Int) -> Unit)? = null
) {

    Row(modifier = modifier) {

        for (posicao in 1..5) {

            // Estrelas até a nota ficam douradas, as demais ficam cinza
            val cor = if (posicao <= nota) {
                Dourado
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }

            if (onNotaChange == null) {

                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = cor,
                    modifier = Modifier.size(tamanho)
                )

            } else {

                IconButton(
                    onClick = {
                        // Clicar na nota atual limpa a avaliação
                        onNotaChange(if (posicao == nota) 0 else posicao)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Dar nota $posicao",
                        tint = cor,
                        modifier = Modifier.size(tamanho)
                    )
                }
            }
        }
    }
}
