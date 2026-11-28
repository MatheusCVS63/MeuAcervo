package com.example.meuacervo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.meuacervo.model.Livro
import kotlinx.coroutines.flow.Flow

/*
MEUACERVO - DAO (Data Access Object)

Interface com as operações que podem ser feitas na tabela "livros".
O Room gera o código de cada função automaticamente.

CRUD:
- Create -> inserir
- Read   -> listar
- Update -> atualizar
- Delete -> excluir

A função listar retorna um Flow: sempre que a tabela mudar,
a lista é enviada novamente e a tela se atualiza sozinha.
As funções suspend rodam fora da thread principal.
 */

@Dao
interface LivroDao {

    // READ - todos os livros em ordem alfabética
    @Query("SELECT * FROM livros ORDER BY titulo COLLATE NOCASE ASC")
    fun listar(): Flow<List<Livro>>

    // CREATE - devolve o id gerado pelo banco
    @Insert
    suspend fun inserir(livro: Livro): Long

    // UPDATE - localiza o livro pelo id e troca os dados
    @Update
    suspend fun atualizar(livro: Livro)

    // DELETE
    @Delete
    suspend fun excluir(livro: Livro)
}
