package org.nexo.motor.app.ui

import android.content.pm.PackageManager
import android.os.Looper
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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
import org.nexo.motor.app.connectivity.ConnectionStateListener
import org.nexo.motor.app.connectivity.PieceReadListener
import org.nexo.motor.app.connectivity.RadioStateListener
import org.nexo.motor.app.connectivity.denyBluetoothPermissions
import org.nexo.motor.app.connectivity.grantBluetoothPermissions
import org.nexo.motor.app.connectivity.requiredBluetoothPermissions
import org.nexo.motor.app.report.DestinationNotOpenedProvider
import org.nexo.motor.app.report.pendingReportFile
import org.nexo.motor.app.report.registrarSaidaDoPrimeiroArquivoExportado
import org.nexo.motor.core.content.eventNamed
import org.nexo.motor.core.content.listStoredContentInstances
import org.nexo.motor.core.report.EventConfiguration
import org.nexo.motor.core.report.PendingReport
import org.nexo.motor.core.report.ReportFormat
import org.nexo.motor.core.report.SessionConfiguration
import org.nexo.motor.core.report.loadPendingReport
import org.nexo.motor.core.report.savePendingReport
import org.nexo.motor.core.session.SessionEvent
import org.nexo.motor.core.session.SessionState
import org.nexo.motor.core.session.saveSessionState
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration
import kotlin.reflect.KClass
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class MotorAppTest {

    // A mesma tela de fundo genérica de createComposeRule() (ComponentActivity), aberta ao teste pra
    // ele conferir e responder o pedido de permissão de Bluetooth (ultimoPedidoDePermissao,
    // responderPedidoDePermissaoDeBluetooth, abaixo) -- decisions/0058.
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    // Motivo em apagarEstadoGuardadoDoAplicativo (AppTestSteps.kt).
    @Before
    fun apagarEstadoGuardado() = apagarEstadoGuardadoDoAplicativo(RuntimeEnvironment.getApplication())

    // Mesma armadilha do estado guardado, acima, só que com a concessão de permissão de Bluetooth
    // (grantBluetoothPermissions, usado por alguns testes abaixo): sobrevive de um método de teste
    // pro outro dentro da mesma sandbox do Robolectric. Sem este reset, a ordem de execução decide se
    // hasBluetoothPermissions() já começa concedida ou não, quebrando testes que dependem de começar
    // sem permissão.
    @Before
    fun negarPermissaoDeBluetoothPorPadrao() = denyBluetoothPermissions()

    // decisions/0048: a lista de Navegação lê `listStoredContentInstances` de verdade -- os testes
    // que clicam direto num evento (todos herdados de quando a lista vinha de `ConteudoInicial.kt`,
    // dado de exemplo fixo) precisam de um pacote de conteúdo real guardado antes, nunca mais do
    // exemplo estático. Pacote construído com o esquema real (`pacote-de-conteudo.schema.json`), via
    // ContentPackageTestFixtures.kt (compartilhado com ImportPickedContentPackageTest.kt), não um
    // atalho que só a implementação aceitaria.
    @Before
    fun guardarPacoteDeConteudoDeExemplo() = guardarSoEstePacoteDeConteudo(
        RuntimeEnvironment.getApplication(),
        contentPackageManifest(
            instanceName = nomeDaInstanciaDeExemplo,
            events = eventosDeExemplo,
            retentionPeriod = prazoDeExemplo,
            collectionPurpose = finalidadeDeExemplo,
        ),
    )

    private val nomeDaInstanciaDeExemplo = "Instância de teste"

    // Dois eventos encadeados (ordered, posições 1 e 2) dentro do mesmo tema -- reproduz, com
    // conteúdo real, o mesmo cenário de dois eventos que antes vinha do exemplo estático
    // (ConteudoInicial.kt): o primeiro com quatro fotogramas (mostra a escolha "Começar em",
    // EI-SES-02) e o segundo com um só, dentro do alcance contíguo da mesma sessão (EI-NAV-03).
    private val eventosDeExemplo = listOf(
        TestEventSpec(name = "Evento 1", frameCount = 4, ordering = "ordered", position = 1),
        TestEventSpec(name = "Evento 2", frameCount = 1, ordering = "ordered", position = 2),
    )
    private val nomeDoPrimeiroEvento = eventosDeExemplo.first().name
    private val nomeDoSegundoEvento = eventosDeExemplo[1].name

    // EI-SES-02: sem escolher "Começar em", a sessão começa na primeira posição, e cada evento
    // encadeado depois do primeiro também começa nela -- valor escrito aqui a partir da
    // Especificação, nunca lido do código da tela.
    private val primeiraPosicao = 1

    // decisions/0051, findings.md 2026-12-17: finalidade e prazo do pacote de exemplo diferentes do
    // padrão da fixture -- se consentTextFor ignorasse a instância e devolvesse o texto do padrão,
    // os testes do Consentimento pegariam o erro.
    private val finalidadeDeExemplo = "pesquisa de uso de peças físicas"
    private val prazoDeExemplo = "P6M"

    // Resposta independente dos testes do Consentimento: a frase que a tela precisa mostrar pra
    // essa finalidade e esse prazo ("P6M" lido como "6 meses").
    private val textoDeConsentimentoEsperado =
        "$finalidadeDeExemplo Os dados que identificam quem joga ficam guardados por 6 meses."

    private fun arquivoDaCopiaEscondida(): File = pendingReportFile(RuntimeEnvironment.getApplication())

    private fun arquivoDaSessaoPausada(): File = pausedSessionFile(RuntimeEnvironment.getApplication())

    private val sessaoPausadaDeExemplo =
        SessionState(expectedEventName = "Evento salvo", expectedPosition = 2, paused = true, log = emptyList())

    private fun guardarSessaoPausada(): File =
        arquivoDaSessaoPausada().also { saveSessionState(sessaoPausadaDeExemplo, it) }

    // Registro com três erros, um pulo e duas pausas (uma manual, uma por ociosidade), em dois
    // eventos -- três números diferentes entre si e diferentes de zero, pra provar que a tela
    // reaberta mostra o que o registro guardado diz, nunca zero nem um valor fixo. O nome da
    // instância só usa caracteres que a regra de nome de arquivo mantém como estão
    // (sanitizeFileNameBase), e os horários não aparecem em nenhum outro ponto do relatório -- os
    // dois conferidos no arquivo exportado, provando que ele sai deste registro.
    private val copiaEscondidaDeExemplo = PendingReport(
        instanceName = "Relatorio-guardado",
        configuration = SessionConfiguration(
            eventNames = listOf("Evento 1", "Evento 2"),
            startingPosition = 1,
            idleThresholdMillis = 60_000L,
            events = listOf(
                EventConfiguration(eventName = "Evento 1", skipEnabled = true, hintThreshold = null, studyThreshold = null),
                EventConfiguration(eventName = "Evento 2", skipEnabled = false, hintThreshold = null, studyThreshold = null),
            ),
        ),
        log = listOf(
            SessionEvent.AttemptRejected(eventName = "Evento 1", position = 1, timestamp = 1_700_000_000_101L),
            SessionEvent.AttemptRejected(eventName = "Evento 1", position = 1, timestamp = 1_700_000_000_102L),
            SessionEvent.AttemptRejected(eventName = "Evento 1", position = 1, timestamp = 1_700_000_000_103L),
            SessionEvent.AttemptAccepted(eventName = "Evento 1", position = 1, timestamp = 1_700_000_000_104L),
            SessionEvent.PositionSkipped(eventName = "Evento 1", position = 2, timestamp = 1_700_000_000_105L),
            SessionEvent.Paused(eventName = "Evento 2", position = 1, timestamp = 1_700_000_000_106L),
            SessionEvent.WentIdle(eventName = "Evento 2", position = 1, timestamp = 1_700_000_000_107L),
        ),
    )

    private fun abrirConfiguracaoDoPrimeiroEvento() = composeTestRule.abrirConfiguracaoDoEvento(nomeDoPrimeiroEvento)

    private fun pedirInicioDeSessao() = composeTestRule.pedirInicioDaSessao()

    // Caso padrão de todos os testes que só querem chegar no jogo: sem escolha de consentimento
    // lembrada, passando pelo Consentimento.
    private fun abrirConfiguracaoEIniciarSessao() =
        composeTestRule.iniciarSessaoDoEventoPeloConsentimento(nomeDoPrimeiroEvento)

    private fun confirmarSaidaDaSessao() = composeTestRule.confirmarSaidaDaTelaDeJogo()

    // Caminho mais curto até o Resultado de uma sessão real: iniciar e confirmar a saída.
    private fun iniciarETerminarSessaoPelaSaida() {
        abrirConfiguracaoEIniciarSessao()
        confirmarSaidaDaSessao()
    }

    @Test
    fun `EI-NAV-02 - sem sessao pausada, abre na tela de navegacao`() {
        composeTestRule.setContent { MotorApp() }

        composeTestRule.onNodeWithText("Buscar").assertIsDisplayed()
    }

    @Test
    fun `EI-NAV-01 - com sessao pausada, abre na tela de sessao pausada com o evento certo`() {
        guardarSessaoPausada()

        composeTestRule.setContent { MotorApp() }

        composeTestRule.onNodeWithText(sessaoPausadaDeExemplo.expectedEventName).assertIsDisplayed()
    }

    @Test
    fun `Sair da sessao apaga o arquivo de sessao pausada e volta pra navegacao`() {
        val file = guardarSessaoPausada()

        composeTestRule.setContent { MotorApp() }
        composeTestRule.onNodeWithText("Sair da sessão").performClick()

        composeTestRule.onNodeWithText("Buscar").assertIsDisplayed()
        assertFalse(file.exists())
    }

    @Test
    fun `Retomar nao apaga o arquivo de sessao pausada e volta pra tela de jogo`() {
        val file = guardarSessaoPausada()

        composeTestRule.setContent { MotorApp() }
        composeTestRule.onNodeWithText("Retomar").performClick()

        composeTestRule.onNodeWithText("Sair").assertIsDisplayed()
        assertTrue(file.exists())
    }

    @Test
    fun `encadeamento real - navegacao ate configuracao e inicio de sessao`() {
        composeTestRule.setContent { MotorApp() }

        abrirConfiguracaoEIniciarSessao()

        composeTestRule.onNodeWithText("Sair").assertIsDisplayed()
    }

    // Sair, até o ponto de mostrar a confirmação -- sem clicar confirmar, que é assunto dos testes
    // de decisions/0054 logo abaixo.
    @Test
    fun `sair da tela de jogo mostra a confirmacao, sem apagar nada antes de confirmar`() {
        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoEIniciarSessao()

        composeTestRule.onNodeWithText("Sair").performClick()

        composeTestRule.onNodeWithTag(EXIT_CONFIRM_BUTTON_TAG).assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancelar").assertIsDisplayed()
    }

    // decisions/0054 e decisions/0056: confirmar a saída só entrega o registro da sessão -- o PDF
    // de verdade (android.graphics.pdf.PdfDocument, que Robolectric não simula, ver
    // findings.md#2026-08-17) só é desenhado se a pessoa pedir "Exportar" em PDF ou
    // "Compartilhar" na tela de Resultado, nunca ao confirmar. Por isso confirmar a saída de
    // verdade não derruba o teste. Prova só a navegação (confirmar chega no Resultado) -- os
    // números de um registro real são assunto do teste decisions0056, abaixo.
    @Test
    fun `decisions0054 - confirmar a saida mostra a tela de Resultado, sem derrubar o teste`() {
        composeTestRule.setContent { MotorApp() }
        iniciarETerminarSessaoPelaSaida()

        composeTestRule.onNodeWithText("Erros: 0").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pulos: 0").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pausas: 0").assertIsDisplayed()
    }

    @Test
    fun `decisions0054 - Voltar a navegacao sem exportar nem compartilhar mostra o aviso`() {
        composeTestRule.setContent { MotorApp() }
        iniciarETerminarSessaoPelaSaida()

        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).performClick()

        composeTestRule.onNodeWithText(EXIT_WITHOUT_EXPORTING_WARNING_TEXT).assertIsDisplayed()
    }

    // Prova que confirmar a janela de formato dispara a escrita real (ReportFileWriter.kt), com o
    // registro desta sessão -- o nome de um evento dela aparece no arquivo --, não só fecha a
    // janela. Depois de exportar, "Voltar à navegação" age direto, sem aviso.
    @Test
    fun `decisions0054 - Confirmar com CSV na tela de Resultado escreve o arquivo real e libera Voltar a navegacao direto`() {
        val saida = registrarSaidaDoPrimeiroArquivoExportado()

        composeTestRule.setContent { MotorApp() }
        iniciarETerminarSessaoPelaSaida()
        composeTestRule.exportarNoFormatoPreMarcado()

        assertTrue(saida.toString(Charsets.UTF_8.name()).contains(nomeDoPrimeiroEvento))

        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).performClick()
        composeTestRule.onNodeWithText("Buscar").assertIsDisplayed()
    }

    // decisions/0055, decisão 3 (com a forma de decisions/0056): sem sessão pausada e com cópia
    // escondida guardada, a abertura do aplicativo vai direto pro Resultado, com os três números
    // contados do registro guardado.
    @Test
    fun `decisions0055 - sem sessao pausada e com copia escondida guardada, abre no Resultado com os numeros do registro`() {
        savePendingReport(arquivoDaCopiaEscondida(), copiaEscondidaDeExemplo)

        composeTestRule.setContent { MotorApp() }

        composeTestRule.onNodeWithText("Erros: 3").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pulos: 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pausas: 2").assertIsDisplayed()
    }

    // decisions/0055, decisão 3: a sessão pausada (EI-NAV-01) vem antes -- a cópia escondida só é
    // checada sem sessão pausada, e continua guardada pra uma abertura seguinte.
    @Test
    fun `decisions0055 - sessao pausada vem antes da copia escondida, que continua guardada`() {
        guardarSessaoPausada()
        savePendingReport(arquivoDaCopiaEscondida(), copiaEscondidaDeExemplo)

        composeTestRule.setContent { MotorApp() }

        composeTestRule.onNodeWithText(sessaoPausadaDeExemplo.expectedEventName).assertIsDisplayed()
        assertTrue(arquivoDaCopiaEscondida().exists())
    }

    // decisions/0055, decisão 2, e decisions/0056, decisão 3: terminar uma sessão grava sozinho,
    // sem pedido nenhum, o registro dessa sessão como cópia escondida.
    @Test
    fun `decisions0055 - terminar uma sessao guarda a copia escondida com o registro dela`() {
        composeTestRule.setContent { MotorApp() }
        iniciarETerminarSessaoPelaSaida()

        val copia = assertNotNull(loadPendingReport(arquivoDaCopiaEscondida()))
        assertEquals(nomeDaInstanciaDeExemplo, copia.instanceName)
        assertEquals(eventosDeExemplo.map { it.name }, copia.configuration.eventNames)
    }

    // decisions/0055, decisão 2: a cópia escondida mora só na área privada do aplicativo --
    // terminar uma sessão não insere nada na pasta pública (nenhuma inserção registrada pelo
    // ShadowContentResolver), e a cópia fica dentro de filesDir.
    @Test
    fun `decisions0055 - terminar uma sessao guarda a copia so na area privada, nada na pasta publica`() {
        val application = RuntimeEnvironment.getApplication()

        composeTestRule.setContent { MotorApp() }
        iniciarETerminarSessaoPelaSaida()

        assertTrue(arquivoDaCopiaEscondida().exists())
        assertEquals(application.filesDir, arquivoDaCopiaEscondida().parentFile)
        assertTrue(shadowOf(application.contentResolver).insertStatements.isEmpty())
    }

    // decisions/0055, decisão 4b: no Resultado de uma sessão que acabou de terminar, sair sem
    // exportar é a primeira vez que a pessoa vê o aviso -- a cópia continua guardada.
    @Test
    fun `decisions0055 - sair sem exportar do Resultado de uma sessao que acabou de terminar mantem a copia escondida`() {
        composeTestRule.setContent { MotorApp() }
        iniciarETerminarSessaoPelaSaida()
        composeTestRule.sairSemExportar()

        composeTestRule.onNodeWithText("Buscar").assertIsDisplayed()
        assertTrue(arquivoDaCopiaEscondida().exists())
    }

    // decisions/0055, decisão 4b: no Resultado reaberto na abertura do aplicativo, confirmar de
    // novo que quer sair sem exportar é a decisão final da pessoa -- a cópia é apagada.
    @Test
    fun `decisions0055 - no Resultado reaberto, sair sem exportar de novo apaga a copia escondida`() {
        savePendingReport(arquivoDaCopiaEscondida(), copiaEscondidaDeExemplo)

        composeTestRule.setContent { MotorApp() }
        composeTestRule.sairSemExportar()

        composeTestRule.onNodeWithText("Buscar").assertIsDisplayed()
        assertFalse(arquivoDaCopiaEscondida().exists())
    }

    // decisions/0055, decisão 4a, e decisions/0056, decisão 4: exportar no Resultado reaberto
    // escreve o arquivo montado a partir do registro guardado -- um horário que só existe nesse
    // registro aparece no arquivo -- e apaga a cópia escondida.
    @Test
    fun `decisions0055 - exportar no Resultado reaberto escreve o arquivo do registro guardado e apaga a copia escondida`() {
        savePendingReport(arquivoDaCopiaEscondida(), copiaEscondidaDeExemplo)
        val saida = registrarSaidaDoPrimeiroArquivoExportado()

        composeTestRule.setContent { MotorApp() }
        composeTestRule.exportarNoFormatoPreMarcado()

        val horarioDoRegistroGuardado = copiaEscondidaDeExemplo.log.first().timestamp.toString()
        assertTrue(saida.toString(Charsets.UTF_8.name()).contains(horarioDoRegistroGuardado))
        assertFalse(arquivoDaCopiaEscondida().exists())
    }

    // decisions/0056, decisão 4: o nome do arquivo exportado vem do nome da instância guardado no
    // registro e da extensão do formato escolhido (DISPLAY_NAME da inserção registrada pelo
    // ShadowContentResolver) -- nunca de um nome fixo.
    @Test
    fun `decisions0056 - exportar no Resultado reaberto nomeia o arquivo com a instancia do registro guardado`() {
        savePendingReport(arquivoDaCopiaEscondida(), copiaEscondidaDeExemplo)
        registrarSaidaDoPrimeiroArquivoExportado()

        composeTestRule.setContent { MotorApp() }
        composeTestRule.exportarNoFormatoPreMarcado()

        val insercao = shadowOf(RuntimeEnvironment.getApplication().contentResolver).insertStatements.single()
        assertEquals(
            "${copiaEscondidaDeExemplo.instanceName}.${ReportFormat.entries.first().extension}",
            insercao.contentValues.getAsString(MediaStore.MediaColumns.DISPLAY_NAME),
        )
    }

    // decisions/0055, decisão 4a: a cópia só é apagada depois de existir um arquivo de verdade no
    // lugar dela. DestinationNotOpenedProvider cria a entrada na pasta pública mas não abre o
    // arquivo de destino -- a escrita falha sem nenhum erro aparente, e a cópia continua
    // guardada, inclusive depois de voltar à Navegação.
    @Test
    fun `decisions0055 - exportar sem conseguir escrever o arquivo nao apaga a copia escondida`() {
        Robolectric.setupContentProvider(DestinationNotOpenedProvider::class.java, MediaStore.AUTHORITY)
        savePendingReport(arquivoDaCopiaEscondida(), copiaEscondidaDeExemplo)

        composeTestRule.setContent { MotorApp() }
        composeTestRule.exportarNoFormatoPreMarcado()
        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).performClick()

        composeTestRule.onNodeWithText("Buscar").assertIsDisplayed()
        assertTrue(arquivoDaCopiaEscondida().exists())
    }

    // decisions/0055, decisão 4a: vale também pro Resultado de uma sessão que acabou de terminar,
    // não só pro reaberto.
    @Test
    fun `decisions0055 - exportar no Resultado de uma sessao que acabou de terminar tambem apaga a copia escondida`() {
        registrarSaidaDoPrimeiroArquivoExportado()

        composeTestRule.setContent { MotorApp() }
        iniciarETerminarSessaoPelaSaida()
        assertTrue(arquivoDaCopiaEscondida().exists())

        composeTestRule.exportarNoFormatoPreMarcado()

        assertFalse(arquivoDaCopiaEscondida().exists())
    }

    // decisions/0056: o registro de uma sessão real -- não uma cópia preparada no teste -- chega
    // ao número de pausas do Resultado e à cópia escondida. A pausa, feita com a referência à
    // mostra, não depende de ouvinte de peça nenhum; retomar continua a mesma sessão, ainda em
    // memória.
    @Test
    fun `decisions0056 - a pausa de uma sessao real chega ao numero de pausas do Resultado e a copia escondida`() {
        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoEIniciarSessao()
        composeTestRule.onNodeWithContentDescription("Pausar").performClick()
        composeTestRule.onNodeWithText("Retomar").performClick()
        confirmarSaidaDaSessao()

        composeTestRule.onNodeWithText("Pausas: 1").assertIsDisplayed()
        val copia = assertNotNull(loadPendingReport(arquivoDaCopiaEscondida()))
        assertEquals(listOf(SessionEvent.Paused::class), copia.log.map { it::class })
    }

    // decisions/0032, decisão 6 (achado de findings.md, 2026-12-22): numa sessão real, a peça
    // lida com a referência à mostra -- entregue pelo ouvinte da leitura por NFC que MotorApp()
    // repassa à MainActivity (decisions/0052) -- é tentativa: a referência sai da tela, e o erro
    // chega ao Resultado e à cópia escondida. A peça lida é a da posição seguinte à esperada, do
    // próprio evento. Sem a permissão de Bluetooth (o padrão destes testes): a leitura por NFC liga
    // sem depender dela (decisions/0057).
    @Test
    fun `decisions0032 - peca lida com a referencia a mostra numa sessao real conta como tentativa`() {
        var ouvinteDePeca: PieceReadListener? = null
        abrirMotorAppRegistrandoLigacoes(aoLigarALeituraPorNfc = { peca, _ -> ouvinteDePeca = peca })
        abrirConfiguracaoEIniciarSessao()
        composeTestRule.waitForReferenceImage()

        composeTestRule.runOnIdle {
            checkNotNull(ouvinteDePeca).onPieceRead(pecaErradaNoComecoDaSessao())
        }

        composeTestRule.onNodeWithTag(REFERENCE_IMAGE_TAG).assertDoesNotExist()
        confirmarSaidaDaSessao()
        composeTestRule.onNodeWithText("Erros: 1").assertIsDisplayed()
        val copia = assertNotNull(loadPendingReport(arquivoDaCopiaEscondida()))
        assertEquals(listOf(SessionEvent.AttemptRejected::class), copia.log.map { it::class })
    }

    // Etiqueta lida do pacote guardado de verdade (guardarPacoteDeConteudoDeExemplo, acima) --
    // nunca escrita à mão a partir de como ContentPackageTestFixtures.kt numera as etiquetas.
    private fun etiquetaDo(nomeDoEvento: String, posicao: Int): String =
        listStoredContentInstances(contentPackagesDirectory(RuntimeEnvironment.getApplication()))
            .single()
            .eventNamed(nomeDoEvento)
            .frames[posicao - 1]
            .tagId

    // Peças do começo da sessão, que começa na primeira posição do primeiro evento (EI-SES-02): a
    // certa, e uma errada -- a da posição seguinte, do próprio evento (EI-VAL-03: toda peça que não é
    // a esperada recebe o mesmo tratamento).
    private fun pecaCertaNoComecoDaSessao(): String = etiquetaDo(nomeDoPrimeiroEvento, posicao = primeiraPosicao)

    private fun pecaErradaNoComecoDaSessao(): String = etiquetaDo(nomeDoPrimeiroEvento, posicao = primeiraPosicao + 1)

    // decisions/0059 e decisions/0060: pausada pelo botão ou pela ociosidade -- o mesmo efeito
    // (RF-PAU-01) --, a sessão real vai pra Sessão pausada (só ali existe "Retomar") e ignora a peça
    // lida ali; "Retomar" volta à mesma sessão, na posição em que parou. Por isso o registro fica só
    // com a pausa e o acerto da peça certa lida depois de retomar -- se a peça errada, lida na pausa,
    // contasse, a sessão voltaria na negativa, e a peça certa, lida com a negativa à mostra, não
    // viraria tentativa (decisions/0032, decisão 6).
    private fun conferirQueAPecaSoContaDepoisDeRetomar(
        tempoDeOciosidadeEmSegundos: Long?,
        pausar: (tempoDeOciosidadeEmSegundos: Long?) -> Unit,
        registroDaPausa: KClass<out SessionEvent>,
    ) {
        // Com a permissão de Bluetooth concedida, as duas leituras ligam (decisions/0057) -- e seguem
        // ligadas na pausa e no "Retomar" (decisions/0059, decisão 5).
        grantBluetoothPermissions()
        var ouvinteDePeca: PieceReadListener? = null
        val ligacoes = abrirMotorAppRegistrandoLigacoes(aoLigarALeituraPorNfc = { peca, _ -> ouvinteDePeca = peca })
        composeTestRule.iniciarSessaoDoEventoPeloConsentimento(nomeDoPrimeiroEvento, tempoDeOciosidadeEmSegundos)
        val lerPeca = { etiqueta: String ->
            composeTestRule.runOnIdle { checkNotNull(ouvinteDePeca).onPieceRead(etiqueta) }
        }

        pausar(tempoDeOciosidadeEmSegundos)
        // decisions/0060, decisão 1: pelos dois gatilhos, a mesma Sessão pausada, com o evento em curso.
        composeTestRule.onNodeWithText(nomeDoPrimeiroEvento).assertIsDisplayed()
        lerPeca(pecaErradaNoComecoDaSessao())
        composeTestRule.onNodeWithText("Retomar").performClick()
        lerPeca(pecaCertaNoComecoDaSessao())
        assertEquals(listOf(Ligacao.NFC_LIGADO, Ligacao.ACESSORIO_LIGADO), ligacoes)
        confirmarSaidaDaSessao()

        val copia = assertNotNull(loadPendingReport(arquivoDaCopiaEscondida()))
        assertEquals(listOf(registroDaPausa, SessionEvent.AttemptAccepted::class), copia.log.map { it::class })
    }

    @Test
    fun `decisions0059 - pausada pelo botao, a sessao ignora a peca lida, e depois de Retomar volta a contar`() =
        conferirQueAPecaSoContaDepoisDeRetomar(
            // Campo em branco: a sessão nunca chega sozinha à ociosidade (decisions/0049).
            tempoDeOciosidadeEmSegundos = null,
            pausar = { _ -> composeTestRule.onNodeWithContentDescription("Pausar").performClick() },
            registroDaPausa = SessionEvent.Paused::class,
        )

    // Tempo escolhido na Configuração, em segundos (decisions/0049). O relógio da linha principal do
    // Robolectric só anda quando o teste manda -- o teste deixa esse tempo vencer de uma vez.
    private val tempoDeOciosidadeEscolhidoEmSegundos = 60L

    // Um instante além do tempo de ociosidade, no relógio da linha principal, onde o relógio da sessão
    // conta (decisions/0024) -- o mesmo modo do Looper principal da armadilha de pitfalls.md,
    // 2026-09-03.
    private fun deixarVencerOTempoDeOciosidade(tempoEmSegundos: Long) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(tempoEmSegundos).plusMillis(1))
    }

    @Test
    fun `decisions0060 - pausada pela ociosidade, a sessao vai pra Sessao pausada, ignora a peca lida, e depois de Retomar volta a contar`() =
        conferirQueAPecaSoContaDepoisDeRetomar(
            tempoDeOciosidadeEmSegundos = tempoDeOciosidadeEscolhidoEmSegundos,
            pausar = { tempo -> deixarVencerOTempoDeOciosidade(checkNotNull(tempo)) },
            registroDaPausa = SessionEvent.WentIdle::class,
        )

    @Test
    fun `pausar na tela de jogo leva a sessao pausada`() {
        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoEIniciarSessao()

        composeTestRule.onNodeWithContentDescription("Pausar").performClick()

        composeTestRule.onNodeWithText("Retomar").assertIsDisplayed()
    }

    @Test
    fun `EI-SES-02 - evento de exemplo com mais de uma posicao mostra a escolha Comecar em`() {
        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoDoPrimeiroEvento()

        composeTestRule.onNodeWithText("Começar em:").assertIsDisplayed()
    }

    @Test
    fun `decisions0043 - largura compacta usa leiaute de celular na Configuracao`() {
        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoDoPrimeiroEvento()

        // CompactLayout mostra o bloco de configuração completo de cada evento do alcance da
        // sessão, sem esconder nenhum atrás de seleção -- diferente do leiaute de tablet, que só
        // mostra o bloco do evento selecionado (ver teste de tablet, abaixo). O alcance aqui cobre
        // todos os eventos do pacote de exemplo (eventosDeExemplo), então "Pular disponível"
        // aparecendo uma vez por evento é o sinal de que estamos no leiaute celular, não no de
        // tablet, onde apareceria só uma vez.
        composeTestRule.onAllNodesWithText("Pular disponível").assertCountEquals(eventosDeExemplo.size)
    }

    @Config(qualifiers = "w840dp-h480dp")
    @Test
    fun `decisions0043 - largura media ou maior usa leiaute de tablet na Configuracao`() {
        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoDoPrimeiroEvento()

        // TabletLayout desenha o nome de cada evento como item de lista clicável, mas só desenha
        // o bloco de configuração completo (com "Pular disponível") do evento selecionado -- só
        // um evento pré-selecionado (o primeiro), então só um "Pular disponível" aparece, mesmo
        // com dois eventos no conteúdo de exemplo -- ver SessionConfigurationScreen.kt.
        composeTestRule.onNodeWithText(nomeDoSegundoEvento).assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Pular disponível").assertCountEquals(1)
    }

    @Test
    fun `decisions0045 - EI-REG-03 - iniciar sessao sem escolha lembrada mostra o Consentimento antes do jogo`() {
        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoDoPrimeiroEvento()
        pedirInicioDeSessao()

        composeTestRule.onNodeWithText("Li e concordo").assertIsDisplayed()
    }

    // decisions/0051: EI-REG-09 -- finalidade (collection_purpose) e prazo (retention_period,
    // convertido por retentionPeriodText) reais da instância, nunca mais o texto de exemplo fixo
    // que `conteudoInicialDeTextoDeConsentimento()` mostrava antes. O pacote de exemplo leva
    // finalidade e prazo diferentes do padrão da fixture (finalidadeDeExemplo, prazoDeExemplo).
    @Test
    fun `decisions0051 - tela de Consentimento mostra a finalidade e o prazo reais da instancia`() {
        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoDoPrimeiroEvento()
        pedirInicioDeSessao()

        composeTestRule.onNodeWithText(textoDeConsentimentoEsperado).assertIsDisplayed()
    }

    @Test
    fun `decisions0045 - tocar em Importar conteudo na navegacao leva a essa tela, e Voltar retorna`() {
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
        runBlocking { saveConsentChoice(RuntimeEnvironment.getApplication(), RememberedConsent(given = true)) }

        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoDoPrimeiroEvento()
        pedirInicioDeSessao()

        composeTestRule.onNodeWithText("Sair").assertIsDisplayed()
    }

    // decisions/0045, item 3: o lembrete da tela de Configuração leva de volta pro Consentimento a
    // qualquer momento -- a outra metade da regra que o teste acima não cobre. decisions/0051:
    // por este caminho (lembrete, dentro de AppScreen.Configuration), o texto também vem do dado
    // real de `selection.instance`, nunca de pendingSessionStart (nulo aqui).
    @Test
    fun `decisions0045 - tocar no lembrete de consentimento na Configuracao volta pro Consentimento`() {
        runBlocking { saveConsentChoice(RuntimeEnvironment.getApplication(), RememberedConsent(given = true)) }

        composeTestRule.setContent { MotorApp() }
        abrirConfiguracaoDoPrimeiroEvento()
        composeTestRule.onNodeWithText("Identificação: ativada — toque pra rever o consentimento")
            .performScrollTo()
            .performClick()

        composeTestRule.onNodeWithText("Li e concordo").assertIsDisplayed()
        composeTestRule.onNodeWithText(textoDeConsentimentoEsperado).assertIsDisplayed()
    }

    // decisions/0057: as quatro funções de ligação de MotorApp(), registradas na ordem em que são
    // chamadas -- os testes abaixo conferem a sequência inteira contra o que a ADR decide: a
    // leitura por NFC liga assim que a sessão existe, com ou sem a permissão de Bluetooth; o
    // acessório por Bluetooth, só com ela (decisions/0053); quando a sessão deixa de existir, as
    // duas se desfazem na ordem inversa da ativação, o acessório só se tiver sido ligado.
    private enum class Ligacao { NFC_LIGADO, NFC_DESLIGADO, ACESSORIO_LIGADO, ACESSORIO_DESLIGADO }

    // Uma sessão com a permissão de Bluetooth concedida, do começo ao fim: as duas ligações e, quando
    // ela deixa de existir, as duas desfeitas, na ordem inversa.
    private val sessaoComAcessorioDoComecoAoFim = listOf(
        Ligacao.NFC_LIGADO,
        Ligacao.ACESSORIO_LIGADO,
        Ligacao.ACESSORIO_DESLIGADO,
        Ligacao.NFC_DESLIGADO,
    )

    // Os dois últimos parâmetros recebem os ouvintes que MotorApp() entrega a cada par -- pra um teste
    // ler peças na sessão real, como a antena ou o acessório fariam, ou conferir quem os recebe.
    private fun abrirMotorAppRegistrandoLigacoes(
        recusaAnteriorDaPermissao: Boolean = false,
        aoLigarALeituraPorNfc: (PieceReadListener, RadioStateListener) -> Unit = { _, _ -> },
        aoLigarOAcessorio: (PieceReadListener, ConnectionStateListener, RadioStateListener) -> Unit = { _, _, _ -> },
    ): List<Ligacao> {
        val ligacoes = mutableListOf<Ligacao>()
        composeTestRule.setContent {
            MotorApp(
                onGameSessionActivated = { peca, radio ->
                    ligacoes += Ligacao.NFC_LIGADO
                    aoLigarALeituraPorNfc(peca, radio)
                },
                onGameSessionDeactivated = { ligacoes += Ligacao.NFC_DESLIGADO },
                shouldShowBluetoothPermissionRationale = { recusaAnteriorDaPermissao },
                onBluetoothAccessoryActivated = { peca, conexao, radio ->
                    ligacoes += Ligacao.ACESSORIO_LIGADO
                    aoLigarOAcessorio(peca, conexao, radio)
                },
                onBluetoothAccessoryDeactivated = { ligacoes += Ligacao.ACESSORIO_DESLIGADO },
            )
        }
        return ligacoes
    }

    // Motivo da espera em iniciarSessaoDoEventoEEsperarAsLigacoes (AppTestSteps.kt).
    private fun iniciarSessaoEEsperarAsLigacoes() =
        composeTestRule.iniciarSessaoDoEventoEEsperarAsLigacoes(nomeDoPrimeiroEvento)

    private fun ultimoPedidoDePermissao() = shadowOf(composeTestRule.activity).lastRequestedPermission

    // decisions/0053, ponto 3, com a função de decisions/0057: permissão já concedida -- a leitura
    // por NFC e o acessório ligam direto, sem pedir nada de novo.
    @Test
    fun `decisions0057 - permissao de Bluetooth ja concedida liga a leitura por NFC e o acessorio, sem pedir nada`() {
        grantBluetoothPermissions()
        val ligacoes = abrirMotorAppRegistrandoLigacoes()

        iniciarSessaoEEsperarAsLigacoes()

        assertEquals(listOf(Ligacao.NFC_LIGADO, Ligacao.ACESSORIO_LIGADO), ligacoes)
        assertNull(ultimoPedidoDePermissao())
    }

    // Sem permissão e sem recusa anterior (shouldShowBluetoothPermissionRationale devolve falso): a
    // leitura por NFC liga na hora, e o pedido do sistema sai direto, sem explicação -- o acessório
    // não liga (ninguém respondeu ao pedido ainda) e o aviso não aparece (ele só existe depois de uma
    // recusa). O pedido real é conferido (lastRequestedPermission, via ShadowActivity) -- sem essa
    // checagem, um "else" vazio (bug: nenhum pedido disparado) passaria pelas mesmas asserções.
    @Test
    fun `decisions0057 - sem permissao e sem recusa anterior, liga a leitura por NFC e pede a permissao, sem ligar o acessorio`() {
        val ligacoes = abrirMotorAppRegistrandoLigacoes()

        iniciarSessaoEEsperarAsLigacoes()

        assertEquals(listOf(Ligacao.NFC_LIGADO), ligacoes)
        composeTestRule.onNodeWithText("Permitir Bluetooth").assertDoesNotExist()
        assertEquals(requiredBluetoothPermissions().toList(), ultimoPedidoDePermissao()?.requestedPermissions?.toList())
    }

    // Sem permissão e com recusa anterior (shouldShowBluetoothPermissionRationale devolve
    // verdadeiro): a leitura por NFC liga na hora, e o aviso aparece de verdade dentro do MotorApp()
    // real, não só isolado em SessionGameScreenTest -- o pedido em si só sai pelo botão do aviso.
    @Test
    fun `decisions0057 - sem permissao e com recusa anterior, liga a leitura por NFC e mostra o aviso, sem ligar o acessorio`() {
        val ligacoes = abrirMotorAppRegistrandoLigacoes(recusaAnteriorDaPermissao = true)

        iniciarSessaoEEsperarAsLigacoes()

        composeTestRule.onNodeWithText("Permitir Bluetooth").assertIsDisplayed()
        assertEquals(listOf(Ligacao.NFC_LIGADO), ligacoes)
        assertNull(ultimoPedidoDePermissao())
    }

    // Resultado do pedido (decisions/0053, Decisão, ponto 3, último item), devolvido via
    // ShadowActivity.onRequestPermissionsResult, que a ActivityResultRegistry real (hospedada pela
    // própria ComponentActivity) encaminha pro callback de bluetoothPermissionLauncher.
    @Test
    fun `decisions0057 - pedido concedido liga o acessorio, com a leitura por NFC ja ligada`() {
        val ligacoes = abrirMotorAppRegistrandoLigacoes()

        iniciarSessaoEEsperarAsLigacoes()
        responderPedidoDePermissaoDeBluetooth(RespostaAoPedido.CONCEDIDA)

        assertEquals(listOf(Ligacao.NFC_LIGADO, Ligacao.ACESSORIO_LIGADO), ligacoes)
    }

    @Test
    fun `decisions0057 - pedido recusado mantem so a leitura por NFC ligada`() {
        val ligacoes = abrirMotorAppRegistrandoLigacoes()

        iniciarSessaoEEsperarAsLigacoes()
        responderPedidoDePermissaoDeBluetooth(RespostaAoPedido.RECUSADA)

        assertEquals(listOf(Ligacao.NFC_LIGADO), ligacoes)
    }

    // Pedido interrompido antes de a pessoa responder: o retorno chega vazio, sem nenhuma permissão
    // concedida -- não conta como concedido (findings.md).
    @Test
    fun `decisions0053 - pedido interrompido nao liga o acessorio`() {
        val ligacoes = abrirMotorAppRegistrandoLigacoes()

        iniciarSessaoEEsperarAsLigacoes()
        responderPedidoDePermissaoDeBluetooth(RespostaAoPedido.INTERROMPIDA)

        assertEquals(listOf(Ligacao.NFC_LIGADO), ligacoes)
    }

    // decisions/0053, ponto 3, terceiro caso: depois de uma recusa anterior, o pedido só sai pelo
    // botão do aviso -- e, concedido, liga o acessório (decisions/0057, ponto 3). O aviso existe só
    // enquanto a permissão não foi concedida: concedida, ele sai da tela.
    @Test
    fun `decisions0053 - com recusa anterior, o botao do aviso dispara o pedido e, concedido, liga o acessorio e tira o aviso da tela`() {
        val ligacoes = abrirMotorAppRegistrandoLigacoes(recusaAnteriorDaPermissao = true)
        iniciarSessaoEEsperarAsLigacoes()

        composeTestRule.onNodeWithText("Permitir Bluetooth").performClick()
        assertEquals(requiredBluetoothPermissions().toList(), ultimoPedidoDePermissao()?.requestedPermissions?.toList())
        responderPedidoDePermissaoDeBluetooth(RespostaAoPedido.CONCEDIDA)

        assertEquals(listOf(Ligacao.NFC_LIGADO, Ligacao.ACESSORIO_LIGADO), ligacoes)
        composeTestRule.onNodeWithText("Permitir Bluetooth").assertDoesNotExist()
    }

    // decisions/0057, ponto 4: o acessório ligado no retorno do pedido também se desfaz quando a
    // sessão termina, antes da leitura por NFC.
    @Test
    fun `decisions0057 - acessorio ligado no retorno do pedido tambem se desfaz quando a sessao termina`() {
        val ligacoes = abrirMotorAppRegistrandoLigacoes()
        iniciarSessaoEEsperarAsLigacoes()
        responderPedidoDePermissaoDeBluetooth(RespostaAoPedido.CONCEDIDA)

        confirmarSaidaDaSessao()

        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).assertIsDisplayed()
        assertEquals(sessaoComAcessorioDoComecoAoFim, ligacoes)
    }

    // decisions/0057, ponto 1: os dois pares recebem a mesma instância de SessionViewModel como
    // ouvinte -- a da sessão em jogo, que conta a peça lida pelo acessório como tentativa
    // (EI-VAL-02), igual à lida pelo celular.
    @Test
    fun `decisions0057 - os dois pares recebem como ouvinte a mesma sessao, que conta a peca lida pelo acessorio`() {
        grantBluetoothPermissions()
        val ouvintes = mutableListOf<Any>()
        var pecaDoAcessorio: PieceReadListener? = null
        abrirMotorAppRegistrandoLigacoes(
            aoLigarALeituraPorNfc = { peca, radio -> ouvintes.addAll(listOf(peca, radio)) },
            aoLigarOAcessorio = { peca, conexao, radio ->
                ouvintes.addAll(listOf(peca, conexao, radio))
                pecaDoAcessorio = peca
            },
        )
        iniciarSessaoEEsperarAsLigacoes()

        composeTestRule.runOnIdle {
            checkNotNull(pecaDoAcessorio).onPieceRead(pecaErradaNoComecoDaSessao())
        }
        confirmarSaidaDaSessao()

        ouvintes.forEach { assertSame(ouvintes.first(), it) }
        composeTestRule.onNodeWithText("Erros: 1").assertIsDisplayed()
    }

    private enum class RespostaAoPedido { CONCEDIDA, RECUSADA, INTERROMPIDA }

    // Responde ao pedido que a sessão disparou ao começar (iniciarSessaoEEsperarAsLigacoes, antes).
    private fun responderPedidoDePermissaoDeBluetooth(resposta: RespostaAoPedido) {
        val pedido = checkNotNull(ultimoPedidoDePermissao())
        val concedida = resposta == RespostaAoPedido.CONCEDIDA
        // Concedida: o sistema marca a permissão como concedida antes de devolver o retorno.
        if (concedida) grantBluetoothPermissions()
        // Interrompida: o retorno chega vazio, sem permissão nenhuma respondida.
        val permissoesRespondidas =
            if (resposta == RespostaAoPedido.INTERROMPIDA) emptyArray<String>() else pedido.requestedPermissions
        val resultado = if (concedida) PackageManager.PERMISSION_GRANTED else PackageManager.PERMISSION_DENIED
        composeTestRule.activity.onRequestPermissionsResult(
            pedido.requestCode,
            permissoesRespondidas,
            IntArray(permissoesRespondidas.size) { resultado },
        )
        composeTestRule.waitForIdle()
    }

    // decisions/0052, ponto 3: as ligações de leitura se desfazem em toda saída da tela de jogo --
    // sair, terminar sem próximo evento, voltar à Navegação --, já na tela seguinte, sem esperar
    // outra sessão começar. Com a permissão concedida, as duas se desfazem, na ordem inversa
    // (decisions/0057, ponto 4).
    @Test
    fun `decisions0052 - confirmar a saida desfaz as ligacoes da sessao, ja no Resultado`() {
        grantBluetoothPermissions()
        val ligacoes = abrirMotorAppRegistrandoLigacoes()
        iniciarSessaoEEsperarAsLigacoes()

        confirmarSaidaDaSessao()

        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).assertIsDisplayed()
        assertEquals(sessaoComAcessorioDoComecoAoFim, ligacoes)
    }

    @Test
    fun `decisions0052 - terminar a sessao sem proximo evento desfaz as ligacoes da sessao, ja no Resultado`() {
        grantBluetoothPermissions()
        var ouvinteDePeca: PieceReadListener? = null
        val ligacoes = abrirMotorAppRegistrandoLigacoes(aoLigarALeituraPorNfc = { peca, _ -> ouvinteDePeca = peca })
        iniciarSessaoEEsperarAsLigacoes()

        jogarAteOResumoDoUltimoEvento(checkNotNull(ouvinteDePeca))
        composeTestRule.onNodeWithText("Ver resultado").performClick()

        composeTestRule.onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).assertIsDisplayed()
        assertEquals(sessaoComAcessorioDoComecoAoFim, ligacoes)
    }

    @Test
    fun `decisions0052 - Sair da sessao, na Sessao pausada, desfaz as ligacoes da sessao, ja na Navegacao`() {
        grantBluetoothPermissions()
        val ligacoes = abrirMotorAppRegistrandoLigacoes()
        iniciarSessaoEEsperarAsLigacoes()

        pausarESairParaNavegacao()

        composeTestRule.onNodeWithText("Buscar").assertIsDisplayed()
        assertEquals(sessaoComAcessorioDoComecoAoFim, ligacoes)
    }

    // A peça certa de cada posição, na ordem, lida pelo ouvinte da leitura por NFC -- cada acerto
    // confirmado por toque (decisions/0032), cada evento com próximo evento continuado pro seguinte,
    // até o resumo do último. A sessão cobre os eventos de exemplo, na ordem, cada um desde a
    // primeira posição.
    private fun jogarAteOResumoDoUltimoEvento(ouvinteDePeca: PieceReadListener) {
        eventosDeExemplo.forEachIndexed { indice, evento ->
            if (indice > 0) composeTestRule.onNodeWithText("Continuar").performClick()
            for (posicao in primeiraPosicao..evento.frameCount) {
                composeTestRule.runOnIdle { ouvinteDePeca.onPieceRead(etiquetaDo(evento.name, posicao)) }
                composeTestRule.onNodeWithTag(ACKNOWLEDGEABLE_CONTENT_TAG).performClick()
            }
        }
    }

    // Guarda accessoryActivatedSession (MotorApp.kt): a sessão que deixa de existir com o pedido de
    // permissão ainda sem resposta desliga só a leitura por NFC, nunca o acessório que ela nunca
    // chegou a ligar (por que isso derrubaria o aplicativo: comentário da guarda, em MotorApp.kt). A
    // sessão seguinte liga a leitura por NFC de novo.
    @Test
    fun `decisions0057 - sessao que termina com o pedido de permissao pendente desliga so a leitura por NFC, e a seguinte liga de novo`() {
        val ligacoes = abrirMotorAppRegistrandoLigacoes()
        iniciarSessaoEEsperarAsLigacoes()

        sairDaSessaoPausadaEIniciarOutra()

        assertEquals(listOf(Ligacao.NFC_LIGADO, Ligacao.NFC_DESLIGADO, Ligacao.NFC_LIGADO), ligacoes)
    }

    // A sessão seguinte liga as duas leituras de novo, depois de a anterior desfazer as dela
    // (decisions/0052, ponto 3; decisions/0057, ponto 4).
    @Test
    fun `decisions0057 - depois de uma sessao desfazer as duas ligacoes, a seguinte liga as duas de novo`() {
        grantBluetoothPermissions()
        val ligacoes = abrirMotorAppRegistrandoLigacoes()
        iniciarSessaoEEsperarAsLigacoes()

        sairDaSessaoPausadaEIniciarOutra()

        assertEquals(
            sessaoComAcessorioDoComecoAoFim + listOf(Ligacao.NFC_LIGADO, Ligacao.ACESSORIO_LIGADO),
            ligacoes,
        )
    }

    // Pausar e sair da sessão pausada: o caminho mais curto de volta à Navegação com uma sessão já
    // criada, sem passar pelo Resultado.
    private fun pausarESairParaNavegacao() {
        composeTestRule.onNodeWithContentDescription("Pausar").performClick()
        composeTestRule.onNodeWithText("Sair da sessão").performClick()
    }

    private fun sairDaSessaoPausadaEIniciarOutra() {
        pausarESairParaNavegacao()
        iniciarSessaoEEsperarAsLigacoes()
    }
}
