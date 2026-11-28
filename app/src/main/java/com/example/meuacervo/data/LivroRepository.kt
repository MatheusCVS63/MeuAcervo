package com.example.meuacervo.data

import com.example.meuacervo.model.Livro
import kotlinx.coroutines.flow.Flow

/*
MEUACERVO - Repository

Camada intermediária entre o ViewModel e o banco de dados.
O ViewModel não precisa saber que existe Room ou SQLite:
ele conversa apenas com o repositório.
 */

class LivroRepository(private val livroDao: LivroDao) {

    // Lista observável de livros
    val livros: Flow<List<Livro>> = livroDao.listar()

    // Insere um livro novo e devolve o id criado
    suspend fun inserir(livro: Livro): Long {
        return livroDao.inserir(livro)
    }

    // Atualiza um livro existente
    suspend fun atualizar(livro: Livro) {
        livroDao.atualizar(livro)
    }

    // Remove um livro
    suspend fun excluir(livro: Livro) {
        livroDao.excluir(livro)
    }
}
