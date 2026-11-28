package com.example.meuacervo.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/*
MEUACERVO - Modelo de dados do livro

Esta data class representa um livro da biblioteca pessoal.
Ela também é uma ENTIDADE do Room: cada objeto Livro vira uma
linha da tabela "livros" no banco SQLite do aparelho.

O id é gerado automaticamente pelo banco. Ao criar um livro novo
usamos id = 0 e o Room define o número verdadeiro ao salvar.
 */

@Entity(tableName = "livros")
data class Livro(

    // Identificador único do livro (chave primária)
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Campos obrigatórios
    val titulo: String,
    val autor: String,

    // Campos opcionais: usamos Int? porque podem ficar vazios (null)
    val anoPublicacao: Int? = null,
    val paginas: Int? = null,

    // Situação de leitura (enum StatusLeitura)
    val status: StatusLeitura = StatusLeitura.QUERO_LER,

    // Nota de 0 a 5 (0 significa sem nota)
    val nota: Int = 0,

    // Comentários do leitor
    val anotacoes: String = "",

    // Caminho do arquivo da capa na memória interna do app
    // (null quando o livro não possui capa)
    val capaPath: String? = null
)
