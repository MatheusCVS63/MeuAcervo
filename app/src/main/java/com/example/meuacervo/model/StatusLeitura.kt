package com.example.meuacervo.model

/*
MEUACERVO - Situação de leitura

Enum class com as três situações possíveis de um livro.
Cada valor possui um texto (descricao) para ser mostrado na tela.
O Room guarda o enum no banco como texto (o nome da constante).
 */

enum class StatusLeitura(val descricao: String) {

    QUERO_LER("Quero ler"),
    LENDO("Lendo"),
    LIDO("Lido")
}
