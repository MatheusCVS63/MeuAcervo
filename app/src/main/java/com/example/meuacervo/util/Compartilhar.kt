package com.example.meuacervo.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import com.example.meuacervo.model.Livro
import com.example.meuacervo.model.StatusLeitura

/*
MEUACERVO - Compartilhamento de livros

Usa uma Intent (ACTION_SEND) para entregar um texto a outros
aplicativos instalados (WhatsApp, e-mail, mensagens...).
O sistema abre o seletor e o usuário escolhe o destino.
 */

object Compartilhar {

    // Monta o texto que será enviado
    fun montarTexto(livro: Livro): String {

        val texto = StringBuilder()

        texto.append("📚 ${livro.titulo}\n")
        texto.append("Autor: ${livro.autor}\n")

        // Só inclui as informações que foram preenchidas
        livro.anoPublicacao?.let { texto.append("Ano: $it\n") }
        livro.paginas?.let { texto.append("Páginas: $it\n") }

        texto.append("Situação: ${livro.status.descricao}\n")

        if (livro.status == StatusLeitura.LIDO && livro.nota > 0) {
            texto.append("Minha nota: ${livro.nota}/5\n")
        }

        texto.append("\nEnviado pelo MeuAcervo")

        return texto.toString()
    }

    /*
    Abre o seletor de aplicativos.
    Retorna true se foi possível abrir e false se não existe
    nenhum aplicativo capaz de receber o texto.
    */
    fun enviar(context: Context, livro: Livro): Boolean {

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, livro.titulo)
            putExtra(Intent.EXTRA_TEXT, montarTexto(livro))
        }

        return try {
            context.startActivity(Intent.createChooser(intent, "Compartilhar livro"))
            true
        } catch (e: ActivityNotFoundException) {
            false
        }
    }
}
