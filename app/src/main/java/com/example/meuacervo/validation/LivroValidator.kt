package com.example.meuacervo.validation

import java.util.Calendar

/*
MEUACERVO - Validação do formulário de livro

Mesmo padrão do PerfilValidator do MatchPlay.
Cada função retorna:

String -> mensagem explicando o erro
null   -> nenhum erro encontrado

Ano e páginas chegam como texto (o que o usuário digitou),
pois o campo pode estar vazio ou conter letras.
 */

object LivroValidator {

    // Menor ano aceito para a publicação de um livro
    private const val ANO_MINIMO = 1000

    // Maior quantidade de páginas aceita
    private const val PAGINAS_MAXIMO = 10000

    /* VALIDAÇÃO 1 - TÍTULO (obrigatório, mínimo 2 caracteres) */
    fun validarTitulo(titulo: String): String? {

        val tituloLimpo = titulo.trim()

        if (tituloLimpo.isEmpty()) {
            return "Informe o título do livro"
        }

        if (tituloLimpo.length < 2) {
            return "O título precisa ter pelo menos 2 caracteres"
        }

        return null
    }

    /* VALIDAÇÃO 2 - AUTOR (obrigatório) */
    fun validarAutor(autor: String): String? {

        if (autor.trim().isEmpty()) {
            return "Informe o autor do livro"
        }

        return null
    }

    /*
    VALIDAÇÃO 3 - ANO DE PUBLICAÇÃO (opcional)
    Se for preenchido, precisa ser um número entre 1000 e o próximo ano
    */
    fun validarAno(ano: String): String? {

        val anoLimpo = ano.trim()

        // Campo opcional: vazio é aceito
        if (anoLimpo.isEmpty()) {
            return null
        }

        val numero = anoLimpo.toIntOrNull()
            ?: return "Digite apenas números no ano"

        val anoAtual = Calendar.getInstance().get(Calendar.YEAR)

        if (numero < ANO_MINIMO || numero > anoAtual + 1) {
            return "Informe um ano entre $ANO_MINIMO e ${anoAtual + 1}"
        }

        return null
    }

    /*
    VALIDAÇÃO 4 - PÁGINAS (opcional)
    Se for preenchido, precisa ser um número maior que zero
    */
    fun validarPaginas(paginas: String): String? {

        val paginasLimpo = paginas.trim()

        if (paginasLimpo.isEmpty()) {
            return null
        }

        val numero = paginasLimpo.toIntOrNull()
            ?: return "Digite apenas números nas páginas"

        if (numero < 1 || numero > PAGINAS_MAXIMO) {
            return "Informe entre 1 e $PAGINAS_MAXIMO páginas"
        }

        return null
    }

    /* VALIDAÇÃO GERAL - true somente se todos os campos forem válidos */
    fun formularioValido(
        titulo: String,
        autor: String,
        ano: String,
        paginas: String
    ): Boolean {
        return validarTitulo(titulo) == null &&
                validarAutor(autor) == null &&
                validarAno(ano) == null &&
                validarPaginas(paginas) == null
    }
}
