package org.nexo.motor.app.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.nexo.motor.core.connectivity.ConnectionState
import org.nexo.motor.core.connectivity.Radio
import org.nexo.motor.core.content.ContentEvent
import org.nexo.motor.core.content.ContentInstance
import org.nexo.motor.core.content.ContentTheme
import org.nexo.motor.core.content.Frame
import org.nexo.motor.core.hierarchy.Ordering
import org.nexo.motor.core.report.EventConfiguration
import org.nexo.motor.core.report.PendingReport
import org.nexo.motor.core.report.SessionConfiguration
import org.nexo.motor.core.session.SessionEvent
import org.nexo.motor.core.session.SessionState
import org.nexo.motor.core.session.loadSessionState
import java.io.File

/**
 * Prova a ligação entre leitura de peça, `session`, `content` e a tela (decisions/0020, 0022, 0023,
 * 0024, 0026, 0044) -- nunca as regras que já são testadas dentro de `core/session` em si. Forma
 * exata de `SessionState`, dos tipos de `content` e do construtor de `SessionViewModel`:
 * decisions/0026 e decisions/0027. Ferramenta: kotlin-test-junit, sem Robolectric (decisions/0025,
 * ponto 3) -- nenhum tipo usado aqui depende de classe do Android.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUpMainDispatcher() {
        kotlinx.coroutines.Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDownMainDispatcher() {
        kotlinx.coroutines.Dispatchers.resetMain()
    }

    // reserva um caminho único e apaga o arquivo em seguida -- loadSessionState(file) só devolve
    // null quando o arquivo não existe (nenhuma sessão salva ainda); um arquivo vazio, mas
    // existente, não é a mesma coisa, e não representa nenhum cenário real (o caminho decidido por
    // `app`, context.filesDir, nunca chega a existir antes da primeira gravação)
    private fun tempStateFile(): File =
        File.createTempFile("session-state-test", ".json").apply {
            delete()
            deleteOnExit()
        }

    private fun sampleContent(): ContentInstance {
        val evento1 = domainEvent(
            name = "Evento 1",
            ordering = Ordering.Ordered(1),
            zeroMarkImage = "zero-1.png",
            frames = listOf(
                Frame(tagId = "AA", image = "frame-1a.png", confirmationText = "confirma 1a", summaryFragment = "fragmento 1a"),
                Frame(tagId = "BB", image = "frame-1b.png", confirmationText = "confirma 1b", summaryFragment = "fragmento 1b"),
            ),
        )
        val evento2 = domainEvent(
            name = "Evento 2",
            ordering = Ordering.Ordered(2),
            zeroMarkImage = "zero-2.png",
            frames = listOf(
                Frame(tagId = "CC", image = "frame-2a.png", confirmationText = "confirma 2a", summaryFragment = "fragmento 2a"),
            ),
        )
        val tema = domainTheme(name = "Tema", ordering = Ordering.Ordered(1), events = listOf(evento1, evento2))
        return domainInstance(
            name = "Instância de teste",
            themes = listOf(tema),
            retentionPeriod = "P1Y",
            collectionPurpose = "Acompanhar o progresso e gerar o relatório individual",
        )
    }

    private fun sampleConfiguration(idleThresholdMillis: Long = 60_000L): SessionConfiguration =
        SessionConfiguration(
            eventNames = listOf("Evento 1", "Evento 2"),
            startingPosition = 1,
            idleThresholdMillis = idleThresholdMillis,
            events = listOf(
                EventConfiguration(eventName = "Evento 1", skipEnabled = true, hintThreshold = 3, studyThreshold = 5),
                EventConfiguration(eventName = "Evento 2", skipEnabled = true, hintThreshold = 3, studyThreshold = 5),
            ),
        )

    private fun sampleInitialState(): SessionState =
        SessionState(
            expectedEventName = "Evento 1",
            expectedPosition = 1,
            paused = false,
            log = emptyList(),
        )

    private fun newViewModel(
        content: ContentInstance = sampleContent(),
        configuration: SessionConfiguration = sampleConfiguration(),
        stateFile: File = tempStateFile(),
        now: () -> Long = System::currentTimeMillis,
    ): SessionViewModel = SessionViewModel(
        instance = content,
        configuration = configuration,
        initialState = sampleInitialState(),
        pausedStateFile = stateFile,
        now = now,
    )

    // decisions/0056: o relatório da sessão é o registro entregue por onExitConfirmed -- o único
    // jeito de ler, de fora do ViewModel, o que a sessão registrou.
    private fun reportDeliveredOnExit(viewModel: SessionViewModel): PendingReport {
        var report: PendingReport? = null
        viewModel.onExitConfirmed(writeReport = { report = it })
        return checkNotNull(report)
    }

    @Test
    fun `estado inicial mostra a referencia antes da primeira tentativa -- EI-SES-04`() {
        val viewModel = newViewModel()

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.Reference>(screen)
        assertEquals("zero-1.png", screen.referenceImage)
        assertFalse(viewModel.uiState.value.exitConfirmationRequested)
    }

    @Test
    fun `reconhecer a tela de referencia avanca para aguardando tentativa -- EI-RET-01`() {
        val viewModel = newViewModel()

        viewModel.onScreenAcknowledged()

        assertIs<SessionScreen.AwaitingAttempt>(viewModel.uiState.value.screen)
    }

    @Test
    fun `peca correta repassada pelo tag_id esperado vira confirmacao de acerto -- EI-VAL-02`() {
        val viewModel = newViewModel()
        viewModel.onScreenAcknowledged()

        viewModel.onPieceRead("AA")

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AttemptAccepted>(screen)
        assertEquals("confirma 1a", screen.confirmationText)
    }

    @Test
    fun `peca que nao corresponde a posicao esperada vira negativa -- EI-VAL-01, EI-RET-02`() {
        val viewModel = newViewModel()
        viewModel.onScreenAcknowledged()

        viewModel.onPieceRead("ZZ")

        assertIs<SessionScreen.AttemptRejected>(viewModel.uiState.value.screen)
    }

    @Test
    fun `mudanca de estado de conexao chega ate a tela sem alterar a tela de jogo -- pacote connectivity`() {
        val viewModel = newViewModel()
        viewModel.onScreenAcknowledged()

        viewModel.onConnectionStateChanged(ConnectionState.CONNECTED)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertEquals(ConnectionState.CONNECTED, screen.connectionState)
    }

    @Test
    fun `NFC desligado chega ate a tela quando nao ha acessorio Bluetooth em jogo -- decisions0044`() {
        val viewModel = newViewModel()
        viewModel.onScreenAcknowledged()

        viewModel.onRadioStateChanged(Radio.NFC, false)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertEquals(Radio.NFC, screen.disabledRadio)
    }

    @Test
    fun `Bluetooth desligado substitui o indicador de conexao quando ha acessorio em jogo -- decisions0044`() {
        val viewModel = newViewModel()
        viewModel.onScreenAcknowledged()
        viewModel.onConnectionStateChanged(ConnectionState.CONNECTED)

        viewModel.onRadioStateChanged(Radio.BLUETOOTH, false)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertEquals(ConnectionState.CONNECTED, screen.connectionState)
        assertEquals(Radio.BLUETOOTH, screen.disabledRadio)
    }

    @Test
    fun `Bluetooth desligado sozinho, sem acessorio em jogo, nao gera aviso -- NFC e o caminho em uso, decisions0044`() {
        val viewModel = newViewModel()
        viewModel.onScreenAcknowledged()

        viewModel.onRadioStateChanged(Radio.BLUETOOTH, false)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertNull(screen.disabledRadio, "sem acessorio em jogo, o estado do Bluetooth eh irrelevante -- nao deve aparecer aviso")
    }

    @Test
    fun `NFC desligado sozinho, com acessorio em jogo, nao gera aviso -- Bluetooth e o caminho em uso, decisions0044`() {
        val viewModel = newViewModel()
        viewModel.onScreenAcknowledged()
        viewModel.onConnectionStateChanged(ConnectionState.CONNECTED)

        viewModel.onRadioStateChanged(Radio.NFC, false)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertNull(screen.disabledRadio, "com acessorio em jogo, o estado do NFC eh irrelevante -- nao deve aparecer aviso")
    }

    @Test
    fun `os dois radios desligados com acessorio em jogo prioriza o aviso de Bluetooth -- decisions0044`() {
        val viewModel = newViewModel()
        viewModel.onScreenAcknowledged()
        viewModel.onConnectionStateChanged(ConnectionState.SCANNING)

        viewModel.onRadioStateChanged(Radio.NFC, false)
        viewModel.onRadioStateChanged(Radio.BLUETOOTH, false)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertEquals(Radio.BLUETOOTH, screen.disabledRadio)
    }

    @Test
    fun `os dois radios desligados sem acessorio em jogo prioriza o aviso de NFC -- decisions0044`() {
        val viewModel = newViewModel()
        viewModel.onScreenAcknowledged()

        viewModel.onRadioStateChanged(Radio.BLUETOOTH, false)
        viewModel.onRadioStateChanged(Radio.NFC, false)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertEquals(Radio.NFC, screen.disabledRadio)
    }

    @Test
    fun `religar o radio limpa o aviso -- decisions0044`() {
        val viewModel = newViewModel()
        viewModel.onScreenAcknowledged()
        viewModel.onRadioStateChanged(Radio.NFC, false)

        viewModel.onRadioStateChanged(Radio.NFC, true)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertNull(screen.disabledRadio)
    }

    @Test
    fun `pedido de saida sinaliza confirmacao sem trocar a tela em jogo -- EI-PAU-03`() {
        val viewModel = newViewModel()
        viewModel.onScreenAcknowledged()

        viewModel.onExitRequested()

        assertTrue(viewModel.uiState.value.exitConfirmationRequested)
        assertIs<SessionScreen.AwaitingAttempt>(viewModel.uiState.value.screen)
    }

    @Test
    fun `cancelar a saida desliga o sinalizador de confirmacao -- EI-PAU-03`() {
        val viewModel = newViewModel()
        viewModel.onExitRequested()

        viewModel.onExitCancelled()

        assertFalse(viewModel.uiState.value.exitConfirmationRequested)
    }

    // Pausa antes de sair, pra existir estado retomável em disco de verdade -- dentro da função de
    // escrita, esse estado ainda precisa existir; depois da saída, não.
    @Test
    fun `confirmar a saida entrega o relatorio antes de apagar o estado retomavel -- EI-PAU-04, decisions0023`() {
        val stateFile = tempStateFile()
        val viewModel = newViewModel(stateFile = stateFile)
        viewModel.onPauseRequested()
        var stateExistedWhenReportArrived: Boolean? = null

        viewModel.onExitConfirmed(writeReport = {
            stateExistedWhenReportArrived = loadSessionState(stateFile) != null
        })

        assertEquals(true, stateExistedWhenReportArrived, "o relatorio precisa chegar antes de o estado retomavel ser apagado")
        assertNull(loadSessionState(stateFile), "estado retomavel precisa estar apagado depois da saida confirmada")
    }

    @Test
    fun `ociosidade alem do limiar configurado guarda o estado em disco -- EI-PAU-01, EI-PAU-06, decisions0024`() = runTest(dispatcher) {
        val stateFile = tempStateFile()
        val idleThresholdMillis = 5_000L
        val viewModel = newViewModel(configuration = sampleConfiguration(idleThresholdMillis = idleThresholdMillis), stateFile = stateFile)

        dispatcher.scheduler.advanceTimeBy(idleThresholdMillis + 1)
        dispatcher.scheduler.runCurrent()

        val savedState = loadSessionState(stateFile)
        assertTrue(savedState != null, "sessao ociosa precisa ter o estado gravado em disco")
        assertTrue(savedState!!.paused, "ociosidade tem o mesmo efeito de pausa -- Documento de Conceito, seção 12")
        assertTrue(savedState.log.any { it is org.nexo.motor.core.session.SessionEvent.WentIdle }, "o gatilho precisa ficar registrado no log, distinto de uma pausa explícita")
    }

    @Test
    fun `tentativa nova reinicia o relogio de ociosidade -- EI-PAU-06`() = runTest(dispatcher) {
        val stateFile = tempStateFile()
        val idleThresholdMillis = 5_000L
        val viewModel = newViewModel(configuration = sampleConfiguration(idleThresholdMillis = idleThresholdMillis), stateFile = stateFile)
        viewModel.onScreenAcknowledged()

        dispatcher.scheduler.advanceTimeBy(idleThresholdMillis - 1)
        viewModel.onPieceRead("AA")
        dispatcher.scheduler.advanceTimeBy(idleThresholdMillis - 1)
        dispatcher.scheduler.runCurrent()

        assertNull(loadSessionState(stateFile), "uma tentativa recente nao pode deixar a sessao cair em ociosidade")
    }

    @Test
    fun `pedido de pausa manual guarda o estado em disco imediatamente -- EI-PAU-01, Documento de Conceito seção 12`() = runTest(dispatcher) {
        val stateFile = tempStateFile()
        val viewModel = newViewModel(stateFile = stateFile)
        viewModel.onScreenAcknowledged()

        viewModel.onPauseRequested()

        val savedState = loadSessionState(stateFile)
        assertTrue(savedState != null, "pausa manual precisa ter o estado gravado em disco, igual a ociosidade -- EI-PAU-01")
        assertTrue(savedState!!.paused, "pausa manual marca a sessão como pausada, mesmo efeito da ociosidade")
        assertTrue(
            savedState.log.any { it is org.nexo.motor.core.session.SessionEvent.Paused },
            "o gatilho precisa ficar registrado no log como Paused, distinto de WentIdle (ociosidade automática)",
        )
    }

    @Test
    fun `nome do evento em curso reflete a posicao real da sessao -- DA-RET-01`() {
        val viewModel = newViewModel()

        assertEquals("Evento 1", viewModel.currentEventName())

        viewModel.onScreenAcknowledged() // Reference -> AwaitingAttempt
        viewModel.onPieceRead("AA") // acerta posição 1 -> AttemptAccepted
        viewModel.onScreenAcknowledged() // -> AwaitingAttempt
        viewModel.onPieceRead("BB") // acerta a última posição do Evento 1 -> AttemptAccepted
        viewModel.onScreenAcknowledged() // evento completo, sem perda -> EventSummary
        viewModel.onContinueRequested() // avança pro próximo evento da cadeia

        assertEquals("Evento 2", viewModel.currentEventName())
    }

    // decisions/0056: o registro entregue na saída carrega cada erro, acerto, pulo e pausa da
    // sessão, como acontecimento próprio e na ordem em que aconteceram -- contar cada tipo é
    // assunto de core/report (ReportTest.kt), não deste teste.
    @Test
    fun `o registro entregue na saida carrega cada erro, pulo e pausa da sessao -- EI-ERR-02, EI-REG-01, EI-PAU-01`() {
        val viewModel = newViewModel()
        viewModel.onScreenAcknowledged() // Reference -> AwaitingAttempt

        viewModel.onPieceRead("ZZ") // erro 1 -> AttemptRejected
        viewModel.onScreenAcknowledged() // -> AwaitingAttempt
        viewModel.onPieceRead("ZZ") // erro 2 -> AttemptRejected
        viewModel.onScreenAcknowledged() // -> AwaitingAttempt
        viewModel.onPieceRead("AA") // acerta posição 1 -> AttemptAccepted
        viewModel.onScreenAcknowledged() // -> AwaitingAttempt
        viewModel.onSkipRequested() // pula a última posição do Evento 1 -- evento termina com perda
        viewModel.onPauseRequested() // pausa manual

        val report = reportDeliveredOnExit(viewModel)
        assertEquals(
            listOf(
                SessionEvent.AttemptRejected::class,
                SessionEvent.AttemptRejected::class,
                SessionEvent.AttemptAccepted::class,
                SessionEvent.PositionSkipped::class,
                SessionEvent.Paused::class,
            ),
            report.log.map { it::class },
        )
    }

    @Test
    fun `a ociosidade fica no registro entregue na saida, distinta da pausa manual -- EI-PAU-01`() = runTest(dispatcher) {
        val idleThresholdMillis = 5_000L
        val viewModel = newViewModel(configuration = sampleConfiguration(idleThresholdMillis = idleThresholdMillis))
        viewModel.onScreenAcknowledged()

        dispatcher.scheduler.advanceTimeBy(idleThresholdMillis + 1)
        dispatcher.scheduler.runCurrent()

        val report = reportDeliveredOnExit(viewModel)
        assertEquals(
            listOf(SessionEvent.WentIdle::class),
            report.log.map { it::class },
            "ociosidade fica no registro como acontecimento próprio, nunca como pausa manual",
        )
    }

    @Test
    fun `pausa manual cancela o relogio de ociosidade -- decisions0024, ponto 4`() = runTest(dispatcher) {
        val stateFile = tempStateFile()
        val idleThresholdMillis = 5_000L
        val viewModel = newViewModel(configuration = sampleConfiguration(idleThresholdMillis = idleThresholdMillis), stateFile = stateFile)
        viewModel.onScreenAcknowledged()

        viewModel.onPauseRequested()
        dispatcher.scheduler.advanceTimeBy(idleThresholdMillis + 1)
        dispatcher.scheduler.runCurrent()

        val savedState = loadSessionState(stateFile)
        assertTrue(
            savedState!!.log.none { it is org.nexo.motor.core.session.SessionEvent.WentIdle },
            "o relogio de ociosidade precisa estar cancelado apos a pausa manual, senao regravaria por cima com WentIdle",
        )
    }

    // decisions/0056 e EI-REG-01: o relatório entregue na saída é o registro da própria sessão --
    // nome da instância jogada, configuração recebida no início, e cada acontecimento com o evento,
    // a posição e o horário em que ocorreu, na ordem. Relógio fixo, com um horário diferente a cada
    // leitura, pra provar que cada acontecimento leva o horário do próprio momento -- nunca um
    // valor fixo, nem o horário de outro acontecimento.
    @Test
    fun `a saida entrega o registro da sessao com instancia, configuracao, evento, posicao e horario -- decisions0056, EI-REG-01`() {
        val content = sampleContent()
        val configuration = sampleConfiguration()
        val horarios = ArrayDeque(listOf(1_111L, 2_222L))
        val viewModel = newViewModel(content = content, configuration = configuration, now = { horarios.removeFirst() })
        viewModel.onScreenAcknowledged() // Reference -> AwaitingAttempt
        viewModel.onPieceRead("ZZ") // erro na posição 1 do Evento 1 -> AttemptRejected
        viewModel.onScreenAcknowledged() // -> AwaitingAttempt
        viewModel.onPieceRead("AA") // acerta a posição 1 do Evento 1 -> AttemptAccepted

        val report = reportDeliveredOnExit(viewModel)

        assertEquals(content.name, report.instanceName)
        assertEquals(configuration, report.configuration)
        assertEquals(
            listOf(
                SessionEvent.AttemptRejected(eventName = "Evento 1", position = 1, timestamp = 1_111L),
                SessionEvent.AttemptAccepted(eventName = "Evento 1", position = 1, timestamp = 2_222L),
            ),
            report.log,
        )
    }
}
