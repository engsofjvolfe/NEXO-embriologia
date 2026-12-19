package org.nexo.motor.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class ResultScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setContent(
        onExportCsv: () -> Unit = {},
        onExportPdf: () -> Unit = {},
        onShare: () -> Unit = {},
        onBackToNavigation: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            ResultScreen(
                errorCount = 4,
                skipCount = 1,
                pauseCount = 2,
                onExportCsv = onExportCsv,
                onExportPdf = onExportPdf,
                onShare = onShare,
                onBackToNavigation = onBackToNavigation,
            )
        }
    }

    // Passos repetidos pela janela de escolha de formato (decisions/0054) em vários testes --
    // extraídos aqui pra não copiar a mesma sequência de toque/checagem em cada um.
    private fun openExportDialog() {
        composeTestRule.onNodeWithText("Exportar").performClick()
    }

    private fun confirmExportDialog() {
        composeTestRule.onNodeWithText("Confirmar").performClick()
    }

    private fun assertExportDialogClosed() {
        composeTestRule.onNodeWithText("Exportar relatório").assertDoesNotExist()
    }

    @Test
    fun `mostra os tres numeros do registro`() {
        setContent()

        composeTestRule.onNodeWithText("Erros: 4").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pulos: 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pausas: 2").assertIsDisplayed()
    }

    // decisions/0054: "Exportar" não escreve nada sozinho -- só abre a janela de escolha de
    // formato, com CSV já marcado por padrão. A asserção confere o estado real do botão de
    // opção (RadioButton), única forma de provar qual formato está de fato selecionado.
    @Test
    fun `Exportar abre a janela de escolha de formato, com CSV marcado por padrao`() {
        setContent()

        openExportDialog()

        composeTestRule.onNodeWithText("Exportar relatório").assertIsDisplayed()
        composeTestRule.onNodeWithText("CSV (planilha)").assertIsDisplayed()
        composeTestRule.onNodeWithText("PDF (documento)").assertIsDisplayed()
        composeTestRule.onNodeWithText("CSV (planilha)").assertIsSelected()
        composeTestRule.onNodeWithText("PDF (documento)").assertIsNotSelected()
    }

    @Test
    fun `Exportar, confirmar sem trocar o formato, chama onExportCsv (padrao)`() {
        var csvCalled = false
        var pdfCalled = false
        setContent(onExportCsv = { csvCalled = true }, onExportPdf = { pdfCalled = true })

        openExportDialog()
        confirmExportDialog()

        assertTrue(csvCalled)
        assertFalse(pdfCalled)
        assertExportDialogClosed()
    }

    @Test
    fun `Exportar, escolher PDF e confirmar, chama onExportPdf`() {
        var csvCalled = false
        var pdfCalled = false
        setContent(onExportCsv = { csvCalled = true }, onExportPdf = { pdfCalled = true })

        openExportDialog()
        composeTestRule.onNodeWithText("PDF (documento)").performClick()
        confirmExportDialog()

        assertTrue(pdfCalled)
        assertFalse(csvCalled)
        assertExportDialogClosed()
    }

    @Test
    fun `Cancelar fecha a janela sem chamar nenhuma exportacao`() {
        var csvCalled = false
        var pdfCalled = false
        setContent(onExportCsv = { csvCalled = true }, onExportPdf = { pdfCalled = true })

        openExportDialog()
        composeTestRule.onNodeWithText("Cancelar").performClick()

        assertFalse(csvCalled)
        assertFalse(pdfCalled)
        assertExportDialogClosed()
    }

    @Test
    fun `Compartilhar chama onShare direto, sem janela`() {
        var called = false
        setContent(onShare = { called = true })

        composeTestRule.onNodeWithText("Compartilhar").performClick()

        assertTrue(called)
        assertExportDialogClosed()
    }

    @Test
    fun `Voltar a navegacao chama onBackToNavigation`() {
        var called = false
        setContent(onBackToNavigation = { called = true })

        composeTestRule.onNodeWithText("Voltar à navegação").performClick()

        assertTrue(called)
    }
}
