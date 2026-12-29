package org.nexo.motor.app.ui

import android.content.Context
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import kotlinx.coroutines.runBlocking
import org.nexo.motor.app.report.pendingReportFile
import org.nexo.motor.core.content.storeContentPackage

// Preparo e passos do aplicativo inteiro -- MotorApp() de verdade, com ou sem a MainActivity por
// trás --, usados por mais de um arquivo de teste (MotorAppTest.kt, MainActivityMotorAppTest.kt), num
// lugar só.

/**
 * A escolha de consentimento lembrada, a sessão pausada e a cópia escondida do relatório
 * (decisions/0055) moram na área privada do aplicativo e sobrevivem de um teste pro outro dentro da
 * mesma sandbox do Robolectric (mesma armadilha já documentada em ConsentPreferenceTest.kt) -- sem
 * apagar os três antes de cada teste, a ordem em que os testes rodam decidiria se o aplicativo abre
 * na Navegação, na Sessão pausada ou no Resultado, e se o Consentimento aparece.
 */
internal fun apagarEstadoGuardadoDoAplicativo(context: Context) {
    runBlocking { saveConsentChoice(context, null) }
    pausedSessionFile(context).delete()
    pendingReportFile(context).delete()
}

/** O pacote de conteúdo do manifesto pedido, guardado como o único do aparelho (decisions/0046). */
internal fun guardarSoEstePacoteDeConteudo(context: Context, manifest: String) {
    contentPackagesDirectory(context).deleteRecursively()
    storeContentPackage(contentPackageZip(manifest), contentPackagesDirectory(context))
}

internal fun SemanticsNodeInteractionsProvider.abrirConfiguracaoDoEvento(nomeDoEvento: String) {
    onNodeWithText(nomeDoEvento).performClick()
}

internal fun SemanticsNodeInteractionsProvider.pedirInicioDaSessao() {
    onNodeWithText("Iniciar sessão").performScrollTo().performClick()
}

// decisions/0045: sem escolha de consentimento lembrada, "Iniciar sessão" passa pelo Consentimento
// antes do jogo. Com `tempoDeOciosidadeEmSegundos`, preenche antes o campo "Tempo de ociosidade" da
// Configuração (EI-NAV-05; unidade em decisions/0049).
internal fun SemanticsNodeInteractionsProvider.iniciarSessaoDoEventoPeloConsentimento(
    nomeDoEvento: String,
    tempoDeOciosidadeEmSegundos: Long? = null,
) {
    abrirConfiguracaoDoEvento(nomeDoEvento)
    tempoDeOciosidadeEmSegundos?.let {
        onNodeWithText("Tempo de ociosidade").performScrollTo().performTextInput(it.toString())
    }
    pedirInicioDaSessao()
    onNodeWithText("Li e concordo").performClick()
    onNodeWithText("Continuar").performClick()
}

// DisposableEffect(activeSession) (MotorApp.kt), que liga a leitura e dispara o pedido de permissão,
// só termina de rodar depois de um ciclo de recomposição a mais do que o próprio clique em
// "Continuar" -- sem esperar por ele, o que a sessão fez ao começar (as ligações de leitura, o pedido
// de permissão) ainda não aparece.
internal fun ComposeTestRule.iniciarSessaoDoEventoEEsperarAsLigacoes(nomeDoEvento: String) {
    iniciarSessaoDoEventoPeloConsentimento(nomeDoEvento)
    waitForIdle()
}

internal fun SemanticsNodeInteractionsProvider.confirmarSaidaDaTelaDeJogo() {
    onNodeWithText("Sair").performClick()
    onNodeWithTag(EXIT_CONFIRM_BUTTON_TAG).performClick()
}
