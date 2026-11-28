package com.example.meuacervo

import com.example.meuacervo.validation.LivroValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/*
MEUACERVO - Testes de unidade do LivroValidator

Executam no computador (sem emulador).
Para rodar: botão direito nesta classe > Run 'LivroValidatorTest'
ou, no terminal: gradlew test
*/

class LivroValidatorTest {

    @Test
    fun tituloVazioOuCurtoEhInvalido() {
        assertEquals("Informe o título do livro", LivroValidator.validarTitulo("   "))
        assertEquals(
            "O título precisa ter pelo menos 2 caracteres",
            LivroValidator.validarTitulo("A")
        )
        assertNull(LivroValidator.validarTitulo("Duna"))
    }

    @Test
    fun autorEhObrigatorio() {
        assertNotNull(LivroValidator.validarAutor(""))
        assertNull(LivroValidator.validarAutor("Frank Herbert"))
    }

    @Test
    fun anoPrecisaEstarNoIntervalo() {
        // Campo opcional: vazio é aceito
        assertNull(LivroValidator.validarAno(""))
        assertNull(LivroValidator.validarAno("1899"))
        assertNotNull(LivroValidator.validarAno("999"))
        assertNotNull(LivroValidator.validarAno("3000"))
    }

    @Test
    fun paginasPrecisamSerMaioresQueZero() {
        assertNull(LivroValidator.validarPaginas(""))
        assertNull(LivroValidator.validarPaginas("256"))
        assertNotNull(LivroValidator.validarPaginas("0"))
    }

    @Test
    fun formularioCompleto() {
        assertTrue(LivroValidator.formularioValido("Duna", "Frank Herbert", "1965", "412"))
        assertFalse(LivroValidator.formularioValido("", "Frank Herbert", "", ""))
    }
}
