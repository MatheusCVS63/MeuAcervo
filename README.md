# MeuAcervo

Aplicativo Android para organizar a biblioteca pessoal de livros.
Trabalho final da disciplina **Fundamentos do Desenvolvimento Mobile** (UNINTER, 2026).

O usuário cadastra seus livros (título, autor, ano, páginas, situação de leitura,
nota, anotações e capa), consulta a lista, vê os detalhes de cada livro e
acompanha um resumo da leitura. Os dados continuam salvos depois de fechar o app.

## Funcionalidades

- Cadastrar, consultar, editar e excluir livros (exclusão com confirmação).
- Validação do formulário: título e autor obrigatórios; ano e páginas numéricos.
- Filtro por situação de leitura (abas) e pesquisa por título ou autor.
- Resumo com quantidade de livros por situação, páginas lidas e nota média.
- Opcionais: capa pela câmera ou galeria e compartilhamento do livro com outros apps.

## Ferramentas

- Android Studio, Kotlin e Jetpack Compose (Material 3)
- Navigation Compose (navegação entre telas)
- ViewModel (estado das telas)
- Room / SQLite (armazenamento no aparelho)

## Como abrir e executar

1. Instale o [Android Studio](https://developer.android.com/studio).
2. Baixe ou clone este repositório.
3. No Android Studio, use **File > Open** e selecione a pasta `MeuAcervo`.
4. Aguarde a sincronização do Gradle. Na primeira vez, as dependências são baixadas.
5. Escolha um emulador ou um celular com Android 7.0 ou superior.
6. Clique em **Run 'app'**.

## Como testar

1. Toque em **+**, tente salvar com os campos vazios e veja as mensagens de erro.
2. Preencha título e autor e salve. O livro aparece na lista.
3. Toque no livro para ver os detalhes; teste **Editar** e **Excluir**.
4. Feche o app completamente e abra de novo: os livros continuam na lista.

Os testes de unidade do validador rodam com `gradlew test`.

## Permissões

- `CAMERA`: usada somente para fotografar a capa. É pedida ao tocar em "Tirar foto",
  depois de um aviso explicando a finalidade. Se for recusada, a galeria continua disponível.

Não há login, senhas ou chaves. Os dados ficam apenas no aparelho.
