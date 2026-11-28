package com.example.meuacervo.ui

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.meuacervo.model.Livro
import com.example.meuacervo.model.StatusLeitura
import com.example.meuacervo.util.ImagemUtils
import com.example.meuacervo.util.PermissionUtils
import com.example.meuacervo.validation.LivroValidator

/*
MEUACERVO - TELA DE CADASTRO / EDIÇÃO

Serve para dois casos:
- livroId = -1  -> cadastrar um livro novo
- livroId != -1 -> editar o livro que possui esse id

Responsabilidades:
1. Apresentar o formulário e guardar o estado dos campos.
2. Validar com o LivroValidator e mostrar mensagens de erro.
3. Escolher a capa pela câmera (com permissão) ou pela galeria.
4. Montar o objeto Livro e entregá-lo para ser salvo.
*/

@Composable
fun CadastroScreen(
    livroId: Long,
    livros: List<Livro>,
    carregando: Boolean,
    onSalvar: (livro: Livro, capaAnterior: String?) -> Unit,
    onVoltar: () -> Unit,
    onMensagem: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    val editando = livroId != -1L

    // Procura na lista o livro que será editado (null se for cadastro novo)
    val livroExistente = livros.firstOrNull { it.id == livroId }

    // Ao editar, só mostramos o formulário depois que o livro chegar do banco
    if (editando && livroExistente == null) {

        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            if (carregando) {
                CircularProgressIndicator()
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Livro não encontrado.")
                    TextButton(onClick = onVoltar) {
                        Text("Voltar")
                    }
                }
            }
        }

    } else {

        FormularioLivro(
            livroExistente = livroExistente,
            onSalvar = onSalvar,
            onVoltar = onVoltar,
            onMensagem = onMensagem,
            modifier = modifier
        )
    }
}


@Composable
private fun FormularioLivro(
    livroExistente: Livro?,
    onSalvar: (livro: Livro, capaAnterior: String?) -> Unit,
    onVoltar: () -> Unit,
    onMensagem: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    //============================================
    // Parte 1 - Estados do formulário
    //============================================

    /*
    Valor inicial de cada campo:
    - na edição: os dados do livro que está sendo editado
    - no cadastro novo: vazio
    rememberSaveable mantém o texto ao girar o celular.
    */

    var titulo by rememberSaveable {
        mutableStateOf(livroExistente?.titulo ?: "")
    }

    var autor by rememberSaveable {
        mutableStateOf(livroExistente?.autor ?: "")
    }

    // Ano e páginas são guardados como texto, pois o usuário digita
    var ano by rememberSaveable {
        mutableStateOf(livroExistente?.anoPublicacao?.toString() ?: "")
    }

    var paginas by rememberSaveable {
        mutableStateOf(livroExistente?.paginas?.toString() ?: "")
    }

    var status by rememberSaveable {
        mutableStateOf(livroExistente?.status ?: StatusLeitura.QUERO_LER)
    }

    var nota by rememberSaveable {
        mutableIntStateOf(livroExistente?.nota ?: 0)
    }

    var anotacoes by rememberSaveable {
        mutableStateOf(livroExistente?.anotacoes ?: "")
    }

    // Caminho da capa que está sendo exibida no formulário
    var capaPath by rememberSaveable {
        mutableStateOf(livroExistente?.capaPath)
    }

    // Arquivo reservado para a foto que a câmera está tirando
    var arquivoFoto by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    // Controla quando os erros devem aparecer
    var tentouEnviar by rememberSaveable { mutableStateOf(false) }

    // Controla o diálogo que explica a permissão da câmera
    var mostrarExplicacaoCamera by rememberSaveable { mutableStateOf(false) }

    // Capa que o livro já tinha antes desta edição
    val capaOriginal = livroExistente?.capaPath

    // Verifica se o aparelho possui câmera
    val temCamera = context.packageManager
        .hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)

    //============================================
    // Parte 2 - Validação
    //============================================

    val erroTitulo = if (tentouEnviar) LivroValidator.validarTitulo(titulo) else null
    val erroAutor = if (tentouEnviar) LivroValidator.validarAutor(autor) else null
    val erroAno = if (tentouEnviar) LivroValidator.validarAno(ano) else null
    val erroPaginas = if (tentouEnviar) LivroValidator.validarPaginas(paginas) else null

    //============================================
    // Parte 3 - Capa (galeria, câmera e permissão)
    //============================================

    /*
    Troca a capa exibida. Se a capa atual foi escolhida nesta mesma
    edição (não é a original do banco), o arquivo antigo é apagado
    para não acumular imagens sem uso.
    */
    fun trocarCapa(novoCaminho: String?) {

        if (capaPath != null && capaPath != capaOriginal) {
            ImagemUtils.apagarArquivo(capaPath)
        }

        capaPath = novoCaminho
    }

    // Saída sem salvar: descarta a capa nova que não será usada
    fun cancelar() {

        if (capaPath != null && capaPath != capaOriginal) {
            ImagemUtils.apagarArquivo(capaPath)
        }

        onVoltar()
    }

    // Botão voltar do sistema também cancela o formulário
    BackHandler { cancelar() }

    /*
    No Compose não existe onActivityResult. No lugar dele usamos
    rememberLauncherForActivityResult: abrimos a outra tela com
    launch(...) e recebemos a resposta no bloco { }.
    */

    // GALERIA: seletor de fotos do sistema (não precisa de permissão)
    val lancadorGaleria = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        // uri é null quando o usuário fecha o seletor sem escolher
        if (uri != null) {

            // Copia a imagem para a pasta do app
            val novoCaminho = ImagemUtils.copiarDaGaleria(context, uri)

            if (novoCaminho != null) {
                trocarCapa(novoCaminho)
            } else {
                onMensagem("Não foi possível carregar a imagem escolhida.")
            }
        }
    }

    // CÂMERA: recebe o retorno do aplicativo da câmera
    val lancadorCamera = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->

        val caminho = arquivoFoto

        if (resultado.resultCode == Activity.RESULT_OK && caminho != null) {
            // A câmera gravou a foto no arquivo que reservamos
            trocarCapa(caminho)
        } else {
            // O usuário cancelou: apaga o arquivo vazio que foi reservado
            ImagemUtils.apagarArquivo(caminho)
        }

        arquivoFoto = null
    }

    // Cria o arquivo e chama a intent da câmera (como no HelloCamera)
    fun abrirCamera() {

        // Cria o caminho do arquivo onde a câmera vai salvar a foto
        val arquivo = ImagemUtils.criarArquivoCapa(context)
        arquivoFoto = arquivo.absolutePath

        // Chama a intent informando o arquivo para salvar a foto
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, ImagemUtils.uriParaCamera(context, arquivo))

        try {
            lancadorCamera.launch(intent)
        } catch (e: ActivityNotFoundException) {
            arquivo.delete()
            arquivoFoto = null
            onMensagem("Nenhum aplicativo de câmera foi encontrado.")
        }
    }

    // PERMISSÃO: resultado do pedido feito ao usuário
    val lancadorPermissao = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedida ->

        if (concedida) {
            abrirCamera()
        } else {
            // O app continua funcionando: a galeria segue disponível
            onMensagem(
                "Permissão da câmera negada. " +
                        "Você ainda pode escolher uma imagem da galeria."
            )
        }
    }

    // Decide se pede a permissão ou abre a câmera direto
    fun aoClicarEmTirarFoto() {

        // Valida a permissão para Câmera (PermissionUtils da aula 5)
        val jaPermitido = PermissionUtils.validate(
            context,
            arrayOf(Manifest.permission.CAMERA)
        )

        if (jaPermitido) {
            abrirCamera()
        } else {
            // Antes de pedir, explicamos para que a câmera será usada
            mostrarExplicacaoCamera = true
        }
    }

    //============================================
    // Parte 4 - Interface
    //============================================

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Cabeçalho com botão de voltar
        Row(verticalAlignment = Alignment.CenterVertically) {

            IconButton(onClick = { cancelar() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar"
                )
            }

            Text(
                text = if (livroExistente == null) "Novo livro" else "Editar livro",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        // ---------- CAPA ----------

        Text(
            text = "Capa",
            style = MaterialTheme.typography.titleMedium
        )

        CapaLivro(
            caminho = capaPath,
            modifier = Modifier
                .width(120.dp)
                .height(170.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            OutlinedButton(
                onClick = { aoClicarEmTirarFoto() },
                enabled = temCamera
            ) {
                Text("Tirar foto")
            }

            OutlinedButton(
                onClick = {
                    lancadorGaleria.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                }
            ) {
                Text("Galeria")
            }

            // O botão de remover só aparece quando existe capa
            if (capaPath != null) {
                TextButton(onClick = { trocarCapa(null) }) {
                    Text("Remover")
                }
            }
        }

        if (!temCamera) {
            Text(
                text = "Este aparelho não possui câmera. Use a galeria.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        HorizontalDivider()

        // ---------- TÍTULO ----------

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título *") },
            singleLine = true,
            isError = erroTitulo != null,
            supportingText = {
                if (erroTitulo != null) {
                    Text(erroTitulo)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        // ---------- AUTOR ----------

        OutlinedTextField(
            value = autor,
            onValueChange = { autor = it },
            label = { Text("Autor *") },
            singleLine = true,
            isError = erroAutor != null,
            supportingText = {
                if (erroAutor != null) {
                    Text(erroAutor)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        // ---------- ANO E PÁGINAS (lado a lado) ----------

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            OutlinedTextField(
                value = ano,

                // Aceita somente dígitos e no máximo 4 caracteres
                onValueChange = { texto ->
                    ano = texto.filter { it.isDigit() }.take(4)
                },

                label = { Text("Ano") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = erroAno != null,
                supportingText = {
                    if (erroAno != null) {
                        Text(erroAno)
                    }
                },
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = paginas,

                onValueChange = { texto ->
                    paginas = texto.filter { it.isDigit() }.take(5)
                },

                label = { Text("Páginas") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = erroPaginas != null,
                supportingText = {
                    if (erroPaginas != null) {
                        Text(erroPaginas)
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }

        // ---------- SITUAÇÃO DE LEITURA ----------

        Text(
            text = "Situação de leitura",
            style = MaterialTheme.typography.titleMedium
        )

        // Grupo de seleção exclusiva (RadioButton), como no MatchPlay
        Column(modifier = Modifier.selectableGroup()) {

            StatusLeitura.entries.forEach { opcao ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = status == opcao,
                            onClick = { status = opcao },
                            role = Role.RadioButton
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    RadioButton(
                        selected = status == opcao,
                        onClick = null
                    )

                    Text(
                        text = opcao.descricao,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }

        // ---------- NOTA (somente para livros lidos) ----------

        if (status == StatusLeitura.LIDO) {

            Text(
                text = "Sua nota",
                style = MaterialTheme.typography.titleMedium
            )

            Estrelas(
                nota = nota,
                tamanho = 32.dp,
                onNotaChange = { novaNota -> nota = novaNota }
            )
        }

        // ---------- ANOTAÇÕES ----------

        OutlinedTextField(
            value = anotacoes,
            onValueChange = { anotacoes = it },
            label = { Text("Anotações") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        // ---------- BOTÃO SALVAR ----------

        // Aviso perto do botão: os erros podem estar no topo, fora da tela
        val existeErro = erroTitulo != null || erroAutor != null ||
                erroAno != null || erroPaginas != null

        if (existeErro) {
            Text(
                text = "Corrija os campos destacados antes de salvar.",
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {

                tentouEnviar = true

                val formularioEstaValido = LivroValidator.formularioValido(
                    titulo = titulo,
                    autor = autor,
                    ano = ano,
                    paginas = paginas
                )

                if (formularioEstaValido) {

                    val livro = Livro(
                        // 0 = livro novo; senão mantém o id para o UPDATE
                        id = livroExistente?.id ?: 0L,
                        titulo = titulo.trim(),
                        autor = autor.trim(),
                        anoPublicacao = ano.trim().toIntOrNull(),
                        paginas = paginas.trim().toIntOrNull(),
                        status = status,

                        // A nota só vale para livros já lidos
                        nota = if (status == StatusLeitura.LIDO) nota else 0,

                        anotacoes = anotacoes.trim(),
                        capaPath = capaPath
                    )

                    onSalvar(livro, capaOriginal)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (livroExistente == null) "Salvar livro" else "Salvar alterações"
            )
        }
    }

    //============================================
    // Parte 5 - Diálogo de explicação da permissão
    //============================================

    if (mostrarExplicacaoCamera) {

        AlertDialog(
            onDismissRequest = { mostrarExplicacaoCamera = false },

            title = { Text("Permissão da câmera") },

            text = {
                Text(
                    "O MeuAcervo usa a câmera somente para fotografar a capa " +
                            "do livro. A foto fica guardada apenas no seu aparelho."
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarExplicacaoCamera = false
                        lancadorPermissao.launch(Manifest.permission.CAMERA)
                    }
                ) {
                    Text("Continuar")
                }
            },

            dismissButton = {
                TextButton(onClick = { mostrarExplicacaoCamera = false }) {
                    Text("Agora não")
                }
            }
        )
    }
}
