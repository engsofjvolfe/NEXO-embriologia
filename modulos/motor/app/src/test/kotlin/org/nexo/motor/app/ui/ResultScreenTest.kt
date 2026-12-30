package org.nexo.motor.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.nexo.motor.core.report.ReportFormat
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowDialog
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class ResultScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setContent(
        onExportFormatSelected: (ReportFormat) -> Unit = {},
        onShare: () -> Unit = {},
        onExitWithoutExportingConfirmed: () -> Unit = {},
        onBackToNavigation: () -> Unit = {},
        availableFormats: List<ReportFormat> = ReportFormat.entries,
    ) {
        composeTestRule.setContent {
            ResultScreen(
                errorCount = 4,
                skipCount = 1,
                pauseCount = 2,
                onExportFormatSelected = onExportFormatSelected,
                onShare = onShare,
                onExitWithoutExportingConfirmed = onExitWithoutExportingConfirmed,
                onBackToNavigation = onBackToNavigation,
                availableFormats = availableFormats,
            )
        }
    }

    @Test
    fun `mostra os tres numeros do registro`() {
        setContent()

        composeTestRule.onNodeWithText("Erros: 4").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pulos: 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pausas: 2").assertIsDisplayed()
    }

    @Test
    fun `Exportar abre janela com a lista de formatos vinda de dado`() {
        setContent()

        composeTestRule.onNodeWithTag(EXPORT_BUTTON_TAG).performClick()

        composeTestRule.onNodeWithText(ReportFormat.CSV.label).assertIsDisplayed()
        composeTestRule.onNodeWithText(ReportFormat.PDF.label).assertIsDisplayed()
    }

    // CSV já vem marcado por padrão (primeiro item de availableFormats) -- Confirmar direto, sem
    // tocar em nenhum botão de marcar, já basta pra provar o valor padrão.
    @Test
    fun `Confirmar com CSV ja marcado por padrao chama onExportFormatSelected com CSV`() {
        var selected: ReportFormat? = null
        setContent(onExportFormatSelected = { selected = it })

        composeTestRule.exportarNoFormatoPreMarcado()

        assertEquals(ReportFormat.CSV, selected)
    }

    @Test
    fun `marcar PDF e Confirmar chama onExportFormatSelected com PDF`() {
        var selected: ReportFormat? = null
        setContent(onExportFormatSelected = { selected = it })

        composeTestRule.onNodeWithTag(EXPORT_BUTTON_TAG).performClick()
        composeTestRule.onNodeWithText(ReportFormat.PDF.label).performClick()
        composeTestRule.onNodeWithTag(CONFIRM_EXPORT_BUTTON_TAG).performClick()

        assertEquals(ReportFormat.PDF, selected)
    }

    // decisions/0054, Nota de acompanhamento: o formato pré-marcado é "o primeiro item de
    // availableFormats", nunca "CSV" fixo -- lista com PDF primeiro prova que o valor padrão
    // segue a ordem recebida, não um nome de formato específico escrito no Composable.
    @Test
    fun `formato pre-marcado e o primeiro item de availableFormats, nunca CSV fixo`() {
        var selected: ReportFormat? = null
        setContent(
            onExportFormatSelected = { selected = it },
            availableFormats = listOf(ReportFormat.PDF, ReportFormat.CSV),
        )

        composeTestRule.exportarNoFormatoPreMarcado()

        assertEquals(ReportFormat.PDF, selected)
    }

    // decisions/0054, ponto 2: a lista vem de "availableFormats" (dado), nunca escrita à mão
    // dentro da janela -- uma lista restrita a um só formato prova que a janela mostra o que
    // recebe, não um par fixo "CSV"/"PDF" dentro do próprio Composable.
    @Test
    fun `janela mostra so os formatos recebidos em availableFormats, nunca um par fixo`() {
        setContent(availableFormats = listOf(ReportFormat.PDF))

        composeTestRule.onNodeWithTag(EXPORT_BUTTON_TAG).performClick()

        composeTestRule.onNodeWithText(ReportFormat.PDF.label).assertIsDisplayed()
        composeTestRule.onNodeWithText(ReportFormat.CSV.label).assertDoesNotExist()
    }

    // decisions/0054, ponto 2: marcar um formato é só escolha visual -- nenhum arquivo é escrito
    // de verdade até o toque em "Confirmar", mesmo ponto central da mudança de desenho desta ADR.
    @Test
    fun `marcar um formato sem tocar em Confirmar nao chama onExportFormatSelected`() {
        var called = false
        setContent(onExportFormatSelected = { called = true })

        composeTestRule.onNodeWithTag(EXPORT_BUTTON_TAG).performClick()
        composeTestRule.onNodeWithText(ReportFormat.PDF.label).performClick()

        assertTrue(!called)
    }

    // decisions/0054, ponto 4: "avisa, nunca trava" -- cancelar a janela sem escolher nenhum
    // formato não pode contar como "já exportou" (senão travaria tudo com um único toque fora da
    // janela, nunca uma ação deliberada sobre o relatório).
    @Test
    fun `Cancelar na janela de formato fecha sem exportar nada`() {
        var called = false
        setContent(onExportFormatSelected = { called = true })

        composeTestRule.onNodeWithTag(EXPORT_BUTTON_TAG).performClick()
        composeTestRule.onNodeWithText("Cancelar").performClick()

        assertTrue(!called)
        composeTestRule.onNodeWithText(ReportFormat.CSV.label).assertDoesNotExist()
        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).performClick()
        composeTestRule.onNodeWithText(EXIT_WITHOUT_EXPORTING_WARNING_TEXT)
            .assertIsDisplayed()
    }

    @Test
    fun `Compartilhar chama onShare`() {
        var called = false
        setContent(onShare = { called = true })

        composeTestRule.onNodeWithTag(SHARE_BUTTON_TAG).performClick()

        assertTrue(called)
    }

    @Test
    fun `Voltar a navegacao sem ter exportado nem compartilhado mostra aviso em vez de sair direto`() {
        var called = false
        setContent(onBackToNavigation = { called = true })

        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).performClick()

        assertTrue(!called)
        composeTestRule.onNodeWithText(EXIT_WITHOUT_EXPORTING_WARNING_TEXT)
            .assertIsDisplayed()
    }

    // Destaque visual ("exportar" em evidência, "sair sem exportar" discreto, decisions/0054
    // ponto 4) não é checado por teste de tela, mesmo limite já registrado em architecture.md
    // ("nunca aparência visual... isso já foi validado no protótipo navegável e na avaliação
    // heurística") -- este teste prova só o comportamento: o botão secundário sai de verdade, e
    // quem chama fica sabendo da confirmação antes da volta à Navegação (decisions/0055, decisão
    // 4b: é ali que a cópia escondida de um Resultado reaberto é apagada).
    @Test
    fun `aviso de saida - Sair sem exportar avisa a confirmacao e depois volta a navegacao`() {
        val confirmouSairSemExportar = "confirmou sair sem exportar"
        val voltouANavegacao = "voltou à navegação"
        val chamadas = mutableListOf<String>()
        setContent(
            onExitWithoutExportingConfirmed = { chamadas += confirmouSairSemExportar },
            onBackToNavigation = { chamadas += voltouANavegacao },
        )

        composeTestRule.sairSemExportar()

        assertEquals(listOf(confirmouSairSemExportar, voltouANavegacao), chamadas)
    }

    // decisions/0054, ponto 4: "avisa, nunca trava" -- fechar o aviso sem escolher nenhuma das
    // duas opções (botão de voltar do aparelho, toque fora) só cancela o aviso em si, nunca conta
    // como "já exportou" nem sai da tela sozinho.
    @Test
    fun `fechar o aviso de saida sem escolher nenhuma opcao nao sai nem exporta`() {
        var exported = false
        var exitWithoutExportingConfirmed = false
        var exitedToNavigation = false
        setContent(
            onExportFormatSelected = { exported = true },
            onExitWithoutExportingConfirmed = { exitWithoutExportingConfirmed = true },
            onBackToNavigation = { exitedToNavigation = true },
        )

        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).performClick()
        composeTestRule.onNodeWithText(EXIT_WITHOUT_EXPORTING_WARNING_TEXT)
            .assertIsDisplayed()

        // Fecha o diálogo de verdade com o botão de voltar do aparelho, sem passar por nenhum dos
        // dois botões -- onBackPressed() é o método que o próprio Dialog do Android chama quando
        // o botão de voltar é pressionado, acionando onDismissRequest por esse mesmo caminho.
        ShadowDialog.getLatestDialog().onBackPressed()
        composeTestRule.waitForIdle()

        assertTrue(!exported)
        assertTrue(!exitWithoutExportingConfirmed)
        assertTrue(!exitedToNavigation)
        composeTestRule.onNodeWithText(EXIT_WITHOUT_EXPORTING_WARNING_TEXT)
            .assertDoesNotExist()

        // O aviso continua "em aberto" -- tocar em "Voltar à navegação" de novo mostra o aviso de
        // novo, em vez de agir direto (o que só devia acontecer depois de exportar/compartilhar).
        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).performClick()
        composeTestRule.onNodeWithText(EXIT_WITHOUT_EXPORTING_WARNING_TEXT)
            .assertIsDisplayed()
    }

    @Test
    fun `escolher exportar no aviso de saida abre a janela de formato`() {
        setContent()

        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).performClick()
        composeTestRule.onNodeWithTag(EXPORT_FROM_WARNING_BUTTON_TAG).performClick()

        composeTestRule.onNodeWithText(ReportFormat.CSV.label).assertIsDisplayed()
        composeTestRule.onNodeWithText(ReportFormat.PDF.label).assertIsDisplayed()
    }

    // Já tendo exportado, "Voltar à navegação" age direto (decisions/0054, ponto 4) -- sem aviso,
    // não existe confirmação de sair sem exportar pra entregar a quem chama.
    @Test
    fun `depois de exportar, Voltar a navegacao age direto sem aviso nem confirmacao de sair sem exportar`() {
        var exitWithoutExportingConfirmed = false
        var called = false
        setContent(
            onExitWithoutExportingConfirmed = { exitWithoutExportingConfirmed = true },
            onBackToNavigation = { called = true },
        )

        composeTestRule.exportarNoFormatoPreMarcado()
        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).performClick()

        assertTrue(called)
        assertTrue(!exitWithoutExportingConfirmed)
    }

    @Test
    fun `depois de compartilhar, Voltar a navegacao age direto sem aviso`() {
        var called = false
        setContent(onBackToNavigation = { called = true })

        composeTestRule.onNodeWithTag(SHARE_BUTTON_TAG).performClick()
        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).performClick()

        assertTrue(called)
    }
}
