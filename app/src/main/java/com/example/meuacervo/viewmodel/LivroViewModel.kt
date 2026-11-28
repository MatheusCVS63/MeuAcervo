package com.example.meuacervo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.meuacervo.data.AppDatabase
import com.example.meuacervo.data.LivroRepository
import com.example.meuacervo.model.Livro
import com.example.meuacervo.util.ImagemUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/*
MEUACERVO - ViewModel dos livros

O ViewModel guarda o estado da tela e sobrevive a mudanças de
configuração, como girar o celular. As telas não acessam o banco
diretamente: elas pedem ao ViewModel, que usa o repositório.

Usamos AndroidViewModel porque precisamos do Application
para criar o banco de dados.
 */

class LivroViewModel(application: Application) : AndroidViewModel(application) {

    // Repositório criado a partir do banco de dados
    private val repository = LivroRepository(
        AppDatabase.getInstance(application).livroDao()
    )

    // -------------------------------------------------
    // ESTADO 1 - Carregamento inicial
    // -------------------------------------------------

    // true enquanto o primeiro resultado do banco não chegou
    private val _carregando = MutableStateFlow(true)
    val carregando: StateFlow<Boolean> = _carregando.asStateFlow()

    // -------------------------------------------------
    // ESTADO 2 - Lista de livros (vinda do banco)
    // -------------------------------------------------

    // O Flow do Room é convertido em StateFlow para a interface observar.
    // Cada alteração na tabela gera uma nova lista automaticamente.
    val livros: StateFlow<List<Livro>> = repository.livros
        .onEach { _carregando.value = false }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // -------------------------------------------------
    // OPERAÇÕES DO CRUD
    // -------------------------------------------------

    /*
    Salva o livro: se o id é 0 é um cadastro novo (INSERT),
    caso contrário é uma edição (UPDATE).

    capaAnterior é o caminho da capa que o livro tinha antes da edição.
    Se a capa foi trocada, o arquivo antigo é apagado.
    */
    fun salvar(livro: Livro, capaAnterior: String?, aoConcluir: () -> Unit) {

        viewModelScope.launch {

            if (livro.id == 0L) {
                repository.inserir(livro)
            } else {
                repository.atualizar(livro)
            }

            if (capaAnterior != null && capaAnterior != livro.capaPath) {
                ImagemUtils.apagarArquivo(capaAnterior)
            }

            aoConcluir()
        }
    }

    // Exclui o livro e também o arquivo da capa
    fun excluir(livro: Livro, aoConcluir: () -> Unit) {

        viewModelScope.launch {

            repository.excluir(livro)
            ImagemUtils.apagarArquivo(livro.capaPath)

            aoConcluir()
        }
    }
}
