package com.example.meuacervo.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/*
MEUACERVO - Funções auxiliares para as capas dos livros

Baseado no exemplo HelloCamera da aula 5 (ImageUtils).

As imagens (da câmera ou da galeria) ficam na pasta privada
do aplicativo. No banco guardamos somente o caminho do arquivo,
e não a imagem inteira.

Sendo um object (singleton), as funções são chamadas assim:
ImagemUtils.criarArquivoCapa(context)
 */

object ImagemUtils {

    // Cria um arquivo vazio na pasta "capas" da memória interna do app.
    // Só o próprio app tem acesso a essa pasta.
    // Cada capa recebe um nome diferente (usa a hora atual).
    fun criarArquivoCapa(context: Context): File {

        val pasta = File(context.filesDir, "capas")

        if (!pasta.exists()) {
            pasta.mkdirs()
        }

        return File(pasta, "capa_${System.currentTimeMillis()}.jpg")
    }

    // Gera o endereço (Uri) que a câmera usará para gravar a foto
    fun uriParaCamera(context: Context, arquivo: File): Uri {
        return FileProvider.getUriForFile(
            context,
            context.packageName + ".provider",
            arquivo
        )
    }

    /*
    Copia a imagem escolhida na galeria para a pasta do app.
    Retorna o caminho do novo arquivo ou null se algo der errado.
    */
    fun copiarDaGaleria(context: Context, uri: Uri): String? {

        return try {
            val destino = criarArquivoCapa(context)

            val entrada = context.contentResolver.openInputStream(uri)
                ?: return null

            // use {} fecha os arquivos automaticamente no final
            entrada.use {
                destino.outputStream().use { saida ->
                    entrada.copyTo(saida)
                }
            }

            destino.absolutePath

        } catch (e: Exception) {
            null
        }
    }

    // Apaga o arquivo da capa (se existir)
    fun apagarArquivo(caminho: String?) {
        if (caminho != null) {
            File(caminho).delete()
        }
    }

    /*
    Lê a imagem do arquivo já redimensionada.
    As câmeras tiram fotos com muitos pixels; sem redimensionar,
    a lista de livros gastaria muita memória.
    Retorna null se o arquivo não existir.
    */
    fun carregarImagem(caminho: String): Bitmap? {

        val arquivo = File(caminho)

        if (!arquivo.exists()) {
            return null
        }

        return resize(arquivo, 600, 800)
    }

    // Faz o resize da imagem (mesmo código da aula 5)
    fun resize(file: File, reqWidth: Int, reqHeight: Int): Bitmap? {

        // Verifica as dimensões do arquivo
        val options = BitmapFactory.Options()
        options.inJustDecodeBounds = true
        BitmapFactory.decodeFile(file.absolutePath, options)

        // Calcula o fator de redução
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)

        // Lê a imagem já reduzida
        options.inJustDecodeBounds = false
        return BitmapFactory.decodeFile(file.absolutePath, options)
    }

    // Calcula o fator de escala
    fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {

        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {

            val halfHeight = height / 2
            val halfWidth = width / 2

            while (halfHeight / inSampleSize >= reqHeight &&
                halfWidth / inSampleSize >= reqWidth
            ) {
                inSampleSize *= 2
            }
        }

        return inSampleSize
    }
}
