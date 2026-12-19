package org.nexo.motor.app.ui

import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.nexo.motor.app.connectivity.requiredBluetoothPermissions
import org.nexo.motor.core.content.storeContentPackage
import org.nexo.motor.core.session.SessionState
import org.nexo.motor.core.session.saveSessionState
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class MotorAppTest {

    // createAndroidComposeRule (em vez de createComposeRule) só pra expor composeTestRule.activity
    // -- necessário pra simular o retorno do pedido de permissão via ShadowActivity
    // (decisions0053, abaixo); mesmo host (ComponentActivity), nenhuma mudança de comportamento
    // nos testes já existentes.
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    // O arquivo do DataStore da escolha de consentimento lembrada sobrevive de um método de teste
    // pro outro dentro da mesma sandbox do Robolectric (mesma armadilha já documentada em
    // ConsentPreferenceTest.kt) -- sem isso, a ordem em que os testes rodam decide se a tela de
    // Consentimento aparece ou não, quebrando testes que não têm nada a ver com essa escolha.
    @Before
    fun limparEscolhaDeConsentimentoLembrada() = runBlocking {
        saveConsentChoice(RuntimeEnvironment.getApplication(), null)
    }

    // Mesma armadilha da escolha de consentimento, acima, só que com a concessão de permissão de
    // Bluetooth (shadowOf(application).grantPermissions, usado por alguns testes decisions0053):
    // sobrevive de um método de teste pro outro dentro da mesma sandbox do Robolectric. Sem este
    // reset, a ordem de execução decide se hasBluetoothPermissions() já começa concedida ou não,
    // quebrando testes que dependem de começar sem permissão.
    @Before
    fun negarPermissaoDeBluetoothPorPadrao() {
        shadowOf(RuntimeEnvironment.getApplication()).denyPermissions(*requiredBluetoothPermissions())
    }

    // decisions/0048: a lista de Navegação lê `listStoredContentInstances` de verdade -- os testes
    // que clicam direto em "Evento 1" (todos herdados de quando a lista vinha de
    // `ConteudoInicial.kt`, dado de exemplo fixo) precisam de um pacote de conteúdo real guardado
    // antes, nunca mais do exemplo estático. Pacote construído com o esquema real
    // (`pacote-de-conteudo.schema.json`), via ContentPackageTestFixtures.kt (compartilhado com
    // ImportPickedContentPackageTest.kt), não um atalho que só a implementação aceitaria.
    //
    // Dois eventos encadeados (ordered, posições 1 e 2) dentro do mesmo tema -- reproduz, com
    // conteúdo real, o mesmo cenário de dois eventos que antes vinha do exemplo estático
    // (ConteudoInicial.kt): "Evento 1" com quatro fotogramas (mostra a escolha "Começar em",
    // EI-SES-02) e "Evento 2" com um só, dentro do alcance contíguo da mesma sessão (EI-NAV-03).
    @Before
    fun guardarPacoteDeConteudoDeExemplo() {
        val context = RuntimeEnvironment.getApplication()
        contentPackagesDirectory(context).deleteRecursively()
        storeContentPackage(
            contentPackageZip(
                contentPackageManifest(
                    events = listOf(
                        TestEventSpec(name = "Evento 1", frameCount = 4, ordering = "ordered", position = 1),
                        TestEventSpec(name = "Evento 2", frameCount = 1, ordering = "ordered", position = 2),
                    ),
                ),
            ),
            contentPackagesDirectory(context),
        )
    }

    private fun pausedSessionFile(): File =
        File(RuntimeEnvironment.getApplication().filesDir, PAUSED_SESSION_FILE_NAME)

    // decisions/0045: sem escolha de consentimento lembrada (caso padrão de todos os testes que só
    // querem chegar no jogo), "Iniciar sessão" passa por AppScreen.Consent antes de AppScreen.Game.
    private fun abrirConfiguracaoEIniciarSessao() {
        composeTestRule.onNodeWithText("Evento 1").performClick()
        composeTestRule.onNodeWithText("Iniciar sessão").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Li e concordo").performClick()
        composeTestRule.onNodeWithText("Continuar").performClick()
    }

    @Test
    fun `EI-NAV-02 - sem sessao pausada, abre na tela de navegacao`() {
        pausedSessionFile().delete()

        composeTestRule.setContent { MotorApp() }

        composeTestRule.onNodeWithText("Buscar").assertIsDisplayed()
    }

    @Test
    fun `EI-NAV-01 - com sessao pausada, abre na tela de sessao pausada com o evento certo`() {
        val file = pausedSessionFile()
        saveSessionState(
            SessionState(expectedEventName = "Evento salvo", expectedPosition = 2, paused = true, log = emptyList()),
            file,
        )

        composeTestRule.setContent { MotorApp() }

        composeTestRule.onNodeWithText("Evento salvo").assertIsDisplayed()

        file.delete()
    }

    @Test
    fun `Sair da sessao apaga o arquivo de sessao pausada e volta pra navegacao`() {
        val file = pausedSessionFile()
        saveSessionState(
            SessionState(expectedEventName = "Evento salvo", expectedPosition = 2, paused = true, log = emptyList()),
            file,
        )

        composeTestRule.setContent { MotorApp() }
        composeTestRule.onNodeWithText("Sair da sessão").performClick()

        composeTestRule.onNodeWithText("Buscar").assertIsDisplayed()
        assertFalse(file.exists())
    }

    @Test
    fun `Retomar nao apaga o arquivo de sessao pausada e volta pra tela de jogo`() {
        val file = pausedSessionFile()
        saveSessionState(
            SessionState(expectedEventName = "Evento salvo", expectedPosition = 2, paused = true, log = emptyList()),
            file,
        )

        composeTestRule.setContent { MotorApp() }
        composeTestRule.onNodeWithText("Retomar").performClick()

        composeTestRule.onNodeWithText("Sair").assertIsDisplayed()
        assertTrue(file.exists())

        file.delete()
    }

    @Test
    fun `encadeamento real - navegacao ate configuracao e inicio de sessao`() {
        pausedSessionFile().delete()

        composeTestRule.setContent { MotorApp() }

        abrirConfiguracaoEIniciarSessao()

        composeTestRule.onNodeWithText("Sair").assertIsDisplayed()
    }

    // Sair, até o ponto de mostrar a confirmação -- nunca clicando confirmar de verdade. Confirmar
    // dispara a escrita real do relatório (onExitConfirmed, decisions/0023), que inclui o PDF
    // (ReportPdfRenderer.kt) -- Robolectric não simula PdfDocument de verdade (mesmo limite já
    // registrado em decisions/0025, nota de acompanhamento, e findings.md#2026-08-17), então
    // clicar o botão de confirmar derruba o teste com "document is closed!" vindo de dentro do
    // próprio android.graphics.pdf.PdfDocument. A versão anterior deste teste completava o fluxo
    // inteiro (chegava no Resultado, voltava pra Navegação) só porque, antes desta tarefa, nenhum
    // relatório de verdade era escrito -- agora que é, esse trecho passa a exigir aparelho ou
    // emulador de verdade (achado em findings.md, 2026-12-16; pendência em tasks.md).
    @Test
    fun `sair da tela de jogo mostra a confirmacao, sem apagar nada antes de confirmar`() {
        pausedSessionFile().delete()

        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoEIniciarSessao()

        composeTestRule.onNodeWithText("Sair").performClick()

        composeTestRule.onNodeWithTag(EXIT_CONFIRM_BUTTON_TAG).assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancelar").assertIsDisplayed()
    }

    @Test
    fun `pausar na tela de jogo leva a sessao pausada`() {
        pausedSessionFile().delete()

        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoEIniciarSessao()

        composeTestRule.onNodeWithContentDescription("Pausar").performClick()

        composeTestRule.onNodeWithText("Retomar").assertIsDisplayed()
    }

    @Test
    fun `EI-SES-02 - evento de exemplo com mais de uma posicao mostra a escolha Comecar em`() {
        pausedSessionFile().delete()

        composeTestRule.setContent { MotorApp() }
        composeTestRule.onNodeWithText("Evento 1").performClick()

        composeTestRule.onNodeWithText("Começar em:").assertIsDisplayed()
    }

    @Test
    fun `decisions0043 - largura compacta usa leiaute de celular na Configuracao`() {
        pausedSessionFile().delete()

        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoEIniciarSessaoSemIniciar()

        // CompactLayout mostra o bloco de configuração completo de cada evento do alcance da
        // sessão, sem esconder nenhum atrás de seleção -- diferente do leiaute de tablet, que só
        // mostra o bloco do evento selecionado (ver teste de tablet, abaixo). O conteúdo de
        // exemplo (ConteudoInicial.kt) tem dois eventos, então "Pular disponível" aparecendo duas
        // vezes -- uma por evento -- é o sinal de que estamos no leiaute celular, não no de
        // tablet, onde apareceria só uma vez.
        composeTestRule.onAllNodesWithText("Pular disponível").assertCountEquals(2)
    }

    @Config(qualifiers = "w840dp-h480dp")
    @Test
    fun `decisions0043 - largura media ou maior usa leiaute de tablet na Configuracao`() {
        pausedSessionFile().delete()

        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoEIniciarSessaoSemIniciar()

        // TabletLayout desenha o nome de cada evento como item de lista clicável, mas só desenha
        // o bloco de configuração completo (com "Pular disponível") do evento selecionado -- só
        // um evento pré-selecionado (o primeiro), então só um "Pular disponível" aparece, mesmo
        // com dois eventos no conteúdo de exemplo -- ver SessionConfigurationScreen.kt.
        composeTestRule.onNodeWithText("Evento 2").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Pular disponível").assertCountEquals(1)
    }

    private fun abrirConfiguracaoEIniciarSessaoSemIniciar() {
        composeTestRule.onNodeWithText("Evento 1").performClick()
    }

    @Test
    fun `decisions0045 - EI-REG-03 - iniciar sessao sem escolha lembrada mostra o Consentimento antes do jogo`() {
        pausedSessionFile().delete()

        composeTestRule.setContent { MotorApp() }
        composeTestRule.onNodeWithText("Evento 1").performClick()
        composeTestRule.onNodeWithText("Iniciar sessão").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Li e concordo").assertIsDisplayed()
    }

    // decisions/0051: EI-REG-09 -- finalidade (collection_purpose) e prazo (retention_period,
    // convertido por retentionPeriodText) reais da instância, nunca mais o texto de exemplo fixo
    // que `conteudoInicialDeTextoDeConsentimento()` mostrava antes. Valores diferentes do padrão
    // da fixture (findings.md, 2026-12-17, achado do revisor-testes) -- se `consentTextFor`
    // ignorasse `instance` e devolvesse sempre o texto do padrão, este teste pegaria o erro.
    @Test
    fun `decisions0051 - tela de Consentimento mostra a finalidade e o prazo reais da instancia`() {
        pausedSessionFile().delete()
        storeContentPackage(
            contentPackageZip(
                contentPackageManifest(
                    events = listOf(
                        TestEventSpec(name = "Evento 1", frameCount = 4, ordering = "ordered", position = 1),
                        TestEventSpec(name = "Evento 2", frameCount = 1, ordering = "ordered", position = 2),
                    ),
                    retentionPeriod = "P6M",
                    collectionPurpose = "pesquisa de uso de peças físicas",
                ),
            ),
            contentPackagesDirectory(RuntimeEnvironment.getApplication()),
        )

        composeTestRule.setContent { MotorApp() }
        composeTestRule.onNodeWithText("Evento 1").performClick()
        composeTestRule.onNodeWithText("Iniciar sessão").performScrollTo().performClick()

        composeTestRule.onNodeWithText("pesquisa de uso de peças físicas Os dados que identificam quem joga ficam guardados por 6 meses.")
            .assertIsDisplayed()
    }

    @Test
    fun `decisions0045 - tocar em Importar conteudo na navegacao leva a essa tela, e Voltar retorna`() {
        pausedSessionFile().delete()

        composeTestRule.setContent { MotorApp() }
        composeTestRule.onNodeWithText("Importar conteúdo").performClick()

        composeTestRule.onNodeWithText("Selecionar arquivo (.zip)").assertIsDisplayed()

        composeTestRule.onNodeWithText("Voltar").performClick()

        composeTestRule.onNodeWithText("Buscar").assertIsDisplayed()
    }

    // decisions/0045, item 3: com escolha já lembrada, "Iniciar sessão" pula direto pro jogo, sem
    // passar por AppScreen.Consent -- metade da regra que "decisions0045 - EI-REG-03..." acima não
    // cobre (aquele teste só prova o caso sem escolha lembrada).
    @Test
    fun `decisions0045 - com escolha lembrada, iniciar sessao pula direto pro jogo, sem Consentimento`() {
        pausedSessionFile().delete()
        runBlocking { saveConsentChoice(RuntimeEnvironment.getApplication(), RememberedConsent(given = true)) }

        composeTestRule.setContent { MotorApp() }
        composeTestRule.onNodeWithText("Evento 1").performClick()
        composeTestRule.onNodeWithText("Iniciar sessão").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Sair").assertIsDisplayed()
    }

    // decisions/0045, item 3: o lembrete da tela de Configuração leva de volta pro Consentimento a
    // qualquer momento -- a outra metade da regra que o teste acima não cobre.
    @Test
    fun `decisions0045 - tocar no lembrete de consentimento na Configuracao volta pro Consentimento`() {
        pausedSessionFile().delete()
        runBlocking { saveConsentChoice(RuntimeEnvironment.getApplication(), RememberedConsent(given = true)) }
        // decisions/0051, findings.md 2026-12-17: valores diferentes do padrão da fixture, pra
        // este caminho (lembrete, dentro de AppScreen.Configuration) também provar que o texto vem
        // do dado real de `selection.instance`, nunca de pendingSessionStart (nulo aqui) nem de
        // uma coincidência com o texto fixo de antes.
        storeContentPackage(
            contentPackageZip(
                contentPackageManifest(
                    events = listOf(
                        TestEventSpec(name = "Evento 1", frameCount = 4, ordering = "ordered", position = 1),
                        TestEventSpec(name = "Evento 2", frameCount = 1, ordering = "ordered", position = 2),
                    ),
                    retentionPeriod = "P6M",
                    collectionPurpose = "pesquisa de uso de peças físicas",
                ),
            ),
            contentPackagesDirectory(RuntimeEnvironment.getApplication()),
        )

        composeTestRule.setContent { MotorApp() }
        composeTestRule.onNodeWithText("Evento 1").performClick()
        composeTestRule.onNodeWithText("Identificação: ativada — toque pra rever o consentimento")
            .performScrollTo()
            .performClick()

        composeTestRule.onNodeWithText("Li e concordo").assertIsDisplayed()
        composeTestRule.onNodeWithText("pesquisa de uso de peças físicas Os dados que identificam quem joga ficam guardados por 6 meses.")
            .assertIsDisplayed()
    }

    // decisions/0053: permissão já concedida (grantPermissions simula isso sob Robolectric, mesmo
    // padrão já usado em BleAccessoryServiceTest.kt) -- onGameSessionActivated chama direto, sem
    // pedir nada de novo.
    @Test
    fun `decisions0053 - permissao de Bluetooth ja concedida ativa a sessao real ao entrar na tela de jogo`() {
        pausedSessionFile().delete()
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(*requiredBluetoothPermissions())
        var activated = false

        composeTestRule.setContent {
            MotorApp(onGameSessionActivated = { _, _, _ -> activated = true })
        }
        abrirConfiguracaoEIniciarSessao()
        composeTestRule.waitForIdle()

        assertTrue(activated)
    }

    // Sem permissão e sem recusa anterior (shouldShowBluetoothPermissionRationale padrão, que
    // devolve falso): dispara o pedido do sistema direto, sem explicação -- não ativa a sessão
    // (ninguém respondeu ao pedido ainda) nem mostra o aviso (ele só aparece depois de uma recusa).
    // Confere também que o pedido real foi mesmo disparado (lastRequestedPermission, via
    // ShadowActivity) -- sem essa checagem, um "else" vazio (bug: nenhum pedido disparado) passaria
    // pelas mesmas duas asserções abaixo.
    @Test
    fun `decisions0053 - sem permissao e sem recusa anterior, nao ativa a sessao nem mostra aviso`() {
        pausedSessionFile().delete()
        var activated = false

        composeTestRule.setContent {
            MotorApp(onGameSessionActivated = { _, _, _ -> activated = true })
        }
        abrirConfiguracaoEIniciarSessao()
        composeTestRule.waitForIdle()

        assertFalse(activated)
        composeTestRule.onNodeWithText("Permitir Bluetooth").assertDoesNotExist()
        assertEquals(
            requiredBluetoothPermissions().toList(),
            shadowOf(composeTestRule.activity).lastRequestedPermission?.requestedPermissions?.toList(),
        )
    }

    // Sem permissão e com recusa anterior (shouldShowBluetoothPermissionRationale = { true }) --
    // o aviso aparece de verdade dentro do MotorApp() real, não só isolado em SessionGameScreenTest.
    @Test
    fun `decisions0053 - sem permissao e com recusa anterior, MotorApp mostra o aviso na tela de jogo`() {
        pausedSessionFile().delete()
        var activated = false

        composeTestRule.setContent {
            MotorApp(
                onGameSessionActivated = { _, _, _ -> activated = true },
                shouldShowBluetoothPermissionRationale = { true },
            )
        }
        abrirConfiguracaoEIniciarSessao()

        composeTestRule.onNodeWithText("Permitir Bluetooth").assertIsDisplayed()
        assertFalse(activated)
    }

    // Resultado do pedido (decisions/0053, Decisão, ponto 3, último item) -- até aqui nenhum teste
    // simulava o retorno do próprio pedido do sistema, só os três estados de antes dele. Devolvido
    // via ShadowActivity.onRequestPermissionsResult, que a ActivityResultRegistry real (hospedada
    // pela própria ComponentActivity) encaminha pro callback de bluetoothPermissionLauncher.
    @Test
    fun `decisions0053 - resultado do pedido concedido ativa a sessao`() {
        pausedSessionFile().delete()
        var activated = false

        composeTestRule.setContent {
            MotorApp(onGameSessionActivated = { _, _, _ -> activated = true })
        }
        abrirConfiguracaoEIniciarSessao()
        responderPedidoDePermissaoDeBluetooth(concedida = true)

        assertTrue(activated)
    }

    @Test
    fun `decisions0053 - resultado do pedido recusado nao ativa a sessao`() {
        pausedSessionFile().delete()
        var activated = false

        composeTestRule.setContent {
            MotorApp(onGameSessionActivated = { _, _, _ -> activated = true })
        }
        abrirConfiguracaoEIniciarSessao()
        responderPedidoDePermissaoDeBluetooth(concedida = false)

        assertFalse(activated)
    }

    private fun responderPedidoDePermissaoDeBluetooth(concedida: Boolean) {
        // DisposableEffect(activeSession) (MotorApp.kt), que dispara o pedido, só termina de rodar
        // depois de um ciclo de recomposição a mais do que o próprio clique em "Continuar" -- sem
        // este waitForIdle(), lastRequestedPermission ainda lê null (achado ao escrever este teste).
        composeTestRule.waitForIdle()
        val lastRequest = checkNotNull(shadowOf(composeTestRule.activity).lastRequestedPermission)
        val grantResult = if (concedida) PackageManager.PERMISSION_GRANTED else PackageManager.PERMISSION_DENIED
        composeTestRule.activity.onRequestPermissionsResult(
            lastRequest.requestCode,
            lastRequest.requestedPermissions,
            IntArray(lastRequest.requestedPermissions.size) { grantResult },
        )
        composeTestRule.waitForIdle()
    }

    // Guarda activatedSession (MotorApp.kt): sem ela, trocar de sessão antes de o pedido de
    // permissão responder chamaria onGameSessionDeactivated numa sessão que nunca chegou a chamar
    // onGameSessionActivated -- MainActivity nunca teria chamado bindService, então unbindService
    // (dentro de onGameSessionDeactivated) derrubaria o aplicativo de verdade. Pausar e sair da
    // sessão pausada (em vez de confirmar a saída de dentro do jogo) evita a escrita do relatório
    // em PDF, que Robolectric não simula (mesmo limite de findings.md#2026-12-16, tasks.md).
    @Test
    fun `decisions0053 - trocar de sessao com permissao pendente nao chama onGameSessionDeactivated`() {
        pausedSessionFile().delete()
        var deactivated = false

        composeTestRule.setContent {
            MotorApp(onGameSessionDeactivated = { deactivated = true })
        }
        abrirConfiguracaoEIniciarSessao()
        pausarESairParaNavegacao()
        abrirConfiguracaoEIniciarSessao()
        composeTestRule.waitForIdle()

        assertFalse(deactivated)
    }

    // Contraste da guarda acima: sessão já ativada (permissão concedida) chama
    // onGameSessionDeactivated de verdade ao trocar de sessão -- sem este teste, o teste da guarda
    // seria vácuo (nunca provaria que onGameSessionDeactivated é chamado em algum caso real).
    @Test
    fun `decisions0053 - trocar de sessao ja ativada chama onGameSessionDeactivated`() {
        pausedSessionFile().delete()
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(*requiredBluetoothPermissions())
        var deactivated = false

        composeTestRule.setContent {
            MotorApp(onGameSessionDeactivated = { deactivated = true })
        }
        abrirConfiguracaoEIniciarSessao()
        pausarESairParaNavegacao()
        abrirConfiguracaoEIniciarSessao()
        composeTestRule.waitForIdle()

        assertTrue(deactivated)
    }

    private fun pausarESairParaNavegacao() {
        composeTestRule.onNodeWithContentDescription("Pausar").performClick()
        composeTestRule.onNodeWithText("Sair da sessão").performClick()
    }
}
