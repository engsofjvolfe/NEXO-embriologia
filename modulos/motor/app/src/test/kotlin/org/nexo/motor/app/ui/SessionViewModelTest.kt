package org.nexo.motor.app.ui

import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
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
import org.nexo.motor.core.content.eventNamed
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
 * 0024, 0026, 0032, 0044, 0059, 0060) -- nunca as regras que já são testadas dentro de `core/session` em si. Forma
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

    // Peça errada dos testes: etiqueta de verdade do conteúdo de exemplo (Evento 2, posição 1), no
    // formato do contrato (concept.md, tag_id) -- nunca a esperada em nenhuma posição do Evento 1,
    // onde acontecem todos os erros destes testes; EI-VAL-03: qualquer peça que não seja a esperada
    // recebe o mesmo tratamento.
    private val wrongPieceTagId = "CC"

    // Limiar curto, só pros testes do relógio de ociosidade -- numa sessão real, ele vem da
    // configuração de cada sessão (EI-PAU-06), sem valor padrão do motor.
    private val idleThresholdMillis = 5_000L

    private fun sampleConfiguration(idleThresholdMillis: Long = 60_000L, startingPosition: Int = 1): SessionConfiguration =
        SessionConfiguration(
            eventNames = listOf("Evento 1", "Evento 2"),
            startingPosition = startingPosition,
            idleThresholdMillis = idleThresholdMillis,
            events = listOf(
                EventConfiguration(eventName = "Evento 1", skipEnabled = true, hintThreshold = 3, studyThreshold = 5),
                EventConfiguration(eventName = "Evento 2", skipEnabled = true, hintThreshold = 3, studyThreshold = 5),
            ),
        )

    private fun sampleInitialState(expectedPosition: Int = 1): SessionState =
        SessionState(
            expectedEventName = "Evento 1",
            expectedPosition = expectedPosition,
            paused = false,
            log = emptyList(),
        )

    private fun newViewModel(
        content: ContentInstance = sampleContent(),
        configuration: SessionConfiguration = sampleConfiguration(),
        initialState: SessionState = sampleInitialState(),
        stateFile: File = tempStateFile(),
        now: () -> Long = System::currentTimeMillis,
    ): SessionViewModel = SessionViewModel(
        instance = content,
        configuration = configuration,
        initialState = initialState,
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

    // Caminho real até "aguardando tentativa": a sessão começa na referência, que só avança pela
    // peça lida (decisions/0032, decisão 6) -- uma peça errada vira negativa, e tocar na negativa
    // leva a "aguardando tentativa" (mesma ADR, decisão 1), ainda na posição 1.
    private fun reachAwaitingAttempt(viewModel: SessionViewModel) {
        viewModel.onPieceRead(wrongPieceTagId)
        viewModel.onScreenAcknowledged()
    }

    @Test
    fun `estado inicial mostra a referencia antes da primeira tentativa -- EI-SES-04`() {
        val viewModel = newViewModel()

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.Reference>(screen)
        assertEquals("zero-1.png", screen.referenceImage)
        assertFalse(viewModel.uiState.value.exitConfirmationRequested)
    }

    // decisions/0032, decisão 6: a referência e "aguardando tentativa" só avançam pela peça lida --
    // o toque livre das situações sem decisão real (mesma ADR, decisões 1 e 2) não vale pra elas.
    @Test
    fun `tocar com a referencia a mostra nao avanca -- decisions0032 decisao 6`() {
        val viewModel = newViewModel()
        val reference = viewModel.uiState.value.screen
        assertIs<SessionScreen.Reference>(reference)

        viewModel.onScreenAcknowledged()

        assertEquals(reference, viewModel.uiState.value.screen)
    }

    @Test
    fun `tocar com aguardando tentativa a mostra nao avanca -- decisions0032 decisao 6`() {
        val viewModel = newViewModel()
        reachAwaitingAttempt(viewModel)
        val awaiting = assertIs<SessionScreen.AwaitingAttempt>(viewModel.uiState.value.screen)

        viewModel.onScreenAcknowledged()

        assertEquals(awaiting, viewModel.uiState.value.screen)
    }

    @Test
    fun `peca correta lida com a referencia a mostra vira confirmacao de acerto -- decisions0032 decisao 6, EI-VAL-02`() {
        val viewModel = newViewModel()

        viewModel.onPieceRead("AA")

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AttemptAccepted>(screen)
        assertEquals("confirma 1a", screen.confirmationText)
    }

    // Mesmo caminho de "aguardando tentativa" (architecture.md, "Ligação com o núcleo do motor"): a
    // peça errada lida com a referência à mostra é a primeira tentativa da posição.
    @Test
    fun `peca errada lida com a referencia a mostra vira negativa e fica no registro -- decisions0032 decisao 6, EI-VAL-02, EI-REG-01`() {
        val viewModel = newViewModel()

        viewModel.onPieceRead(wrongPieceTagId)

        assertIs<SessionScreen.AttemptRejected>(viewModel.uiState.value.screen)
        val attempt = assertIs<SessionEvent.AttemptRejected>(reportDeliveredOnExit(viewModel).log.single())
        assertEquals("Evento 1", attempt.eventName)
        assertEquals(1, attempt.position)
    }

    // EI-ENC-02: ao continuar, a referência do próximo evento da cadeia é a última peça preenchida
    // do anterior (EI-SES-04, caso 3) e já aguarda a peça da primeira posição dele.
    @Test
    fun `referencia do proximo evento da cadeia mostra a ultima peca preenchida do anterior e recebe a peca da primeira posicao dele -- EI-ENC-02, EI-SES-04 caso 3, decisions0032 decisao 6`() {
        val viewModel = newViewModel()
        viewModel.onPieceRead("AA") // referência: acerta a posição 1 do Evento 1 -> AttemptAccepted
        viewModel.onScreenAcknowledged() // -> AwaitingAttempt
        viewModel.onPieceRead("BB") // acerta a última posição do Evento 1 -> AttemptAccepted
        viewModel.onScreenAcknowledged() // evento completo, sem perda -> EventSummary
        viewModel.onContinueRequested() // -> referência do Evento 2
        val reference = assertIs<SessionScreen.Reference>(viewModel.uiState.value.screen)
        assertEquals("frame-1b.png", reference.referenceImage)
        assertEquals("Evento 2", viewModel.currentEventName())

        viewModel.onPieceRead("CC")

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AttemptAccepted>(screen)
        assertEquals("confirma 2a", screen.confirmationText)
    }

    // EI-SES-03 e EI-SES-04, caso 1: começando na posição 2, a referência é o fotograma da posição 1,
    // e a posição esperada já é a 2 com a referência à mostra.
    @Test
    fun `sessao que comeca na posicao 2 mostra o fotograma anterior e aceita a peca da posicao 2 lida com a referencia a mostra -- EI-SES-03, EI-SES-04 caso 1`() {
        val viewModel = newViewModel(
            configuration = sampleConfiguration(startingPosition = 2),
            initialState = sampleInitialState(expectedPosition = 2),
        )
        val reference = assertIs<SessionScreen.Reference>(viewModel.uiState.value.screen)
        assertEquals("frame-1a.png", reference.referenceImage)

        viewModel.onPieceRead("BB")

        val screen = assertIs<SessionScreen.AttemptAccepted>(viewModel.uiState.value.screen)
        assertEquals("confirma 1b", screen.confirmationText)
    }

    @Test
    fun `peca correta repassada pelo tag_id esperado vira confirmacao de acerto -- EI-VAL-02`() {
        val viewModel = newViewModel()
        reachAwaitingAttempt(viewModel)

        viewModel.onPieceRead("AA")

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AttemptAccepted>(screen)
        assertEquals("confirma 1a", screen.confirmationText)
    }

    @Test
    fun `peca que nao corresponde a posicao esperada vira negativa -- EI-VAL-01, EI-RET-02`() {
        val viewModel = newViewModel()
        reachAwaitingAttempt(viewModel)

        viewModel.onPieceRead(wrongPieceTagId)

        assertIs<SessionScreen.AttemptRejected>(viewModel.uiState.value.screen)
    }

    @Test
    fun `mudanca de estado de conexao chega ate a tela sem alterar a tela de jogo -- pacote connectivity`() {
        val viewModel = newViewModel()
        reachAwaitingAttempt(viewModel)

        viewModel.onConnectionStateChanged(ConnectionState.CONNECTED)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertEquals(ConnectionState.CONNECTED, screen.connectionState)
    }

    @Test
    fun `NFC desligado chega ate a tela quando nao ha acessorio Bluetooth em jogo -- decisions0044`() {
        val viewModel = newViewModel()
        reachAwaitingAttempt(viewModel)

        viewModel.onRadioStateChanged(Radio.NFC, false)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertEquals(Radio.NFC, screen.disabledRadio)
    }

    @Test
    fun `Bluetooth desligado substitui o indicador de conexao quando ha acessorio em jogo -- decisions0044`() {
        val viewModel = newViewModel()
        reachAwaitingAttempt(viewModel)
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
        reachAwaitingAttempt(viewModel)

        viewModel.onRadioStateChanged(Radio.BLUETOOTH, false)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertNull(screen.disabledRadio, "sem acessorio em jogo, o estado do Bluetooth eh irrelevante -- nao deve aparecer aviso")
    }

    @Test
    fun `NFC desligado sozinho, com acessorio em jogo, nao gera aviso -- Bluetooth e o caminho em uso, decisions0044`() {
        val viewModel = newViewModel()
        reachAwaitingAttempt(viewModel)
        viewModel.onConnectionStateChanged(ConnectionState.CONNECTED)

        viewModel.onRadioStateChanged(Radio.NFC, false)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertNull(screen.disabledRadio, "com acessorio em jogo, o estado do NFC eh irrelevante -- nao deve aparecer aviso")
    }

    @Test
    fun `os dois radios desligados com acessorio em jogo prioriza o aviso de Bluetooth -- decisions0044`() {
        val viewModel = newViewModel()
        reachAwaitingAttempt(viewModel)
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
        reachAwaitingAttempt(viewModel)

        viewModel.onRadioStateChanged(Radio.BLUETOOTH, false)
        viewModel.onRadioStateChanged(Radio.NFC, false)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertEquals(Radio.NFC, screen.disabledRadio)
    }

    @Test
    fun `religar o radio limpa o aviso -- decisions0044`() {
        val viewModel = newViewModel()
        reachAwaitingAttempt(viewModel)
        viewModel.onRadioStateChanged(Radio.NFC, false)

        viewModel.onRadioStateChanged(Radio.NFC, true)

        val screen = viewModel.uiState.value.screen
        assertIs<SessionScreen.AwaitingAttempt>(screen)
        assertNull(screen.disabledRadio)
    }

    @Test
    fun `pedido de saida sinaliza confirmacao sem trocar a tela em jogo -- EI-PAU-03`() {
        val viewModel = newViewModel()
        reachAwaitingAttempt(viewModel)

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
        val viewModel = newViewModel(configuration = sampleConfiguration(idleThresholdMillis = idleThresholdMillis), stateFile = stateFile)
        reachAwaitingAttempt(viewModel)

        dispatcher.scheduler.advanceTimeBy(idleThresholdMillis - 1)
        viewModel.onPieceRead("AA")
        dispatcher.scheduler.advanceTimeBy(idleThresholdMillis - 1)
        dispatcher.scheduler.runCurrent()

        assertNull(loadSessionState(stateFile), "uma tentativa recente nao pode deixar a sessao cair em ociosidade")
    }

    // decisions/0059, decisão 3 (que substitui a decisão 2 de decisions/0024): o relógio recomeça em
    // toda tentativa registrada -- inclusive a feita com a referência à mostra, a primeira da sessão.
    @Test
    fun `peca lida com a referencia a mostra reinicia o relogio de ociosidade -- decisions0059 decisao 3`() = runTest(dispatcher) {
        val stateFile = tempStateFile()
        val viewModel = newViewModel(configuration = sampleConfiguration(idleThresholdMillis = idleThresholdMillis), stateFile = stateFile)

        dispatcher.scheduler.advanceTimeBy(idleThresholdMillis - 1)
        viewModel.onPieceRead("AA")
        dispatcher.scheduler.advanceTimeBy(idleThresholdMillis - 1)
        dispatcher.scheduler.runCurrent()

        assertNull(loadSessionState(stateFile), "a tentativa feita com a referencia a mostra nao pode deixar a sessao cair em ociosidade")
    }

    @Test
    fun `pedido de pausa manual guarda o estado em disco imediatamente -- EI-PAU-01, Documento de Conceito seção 12`() = runTest(dispatcher) {
        val stateFile = tempStateFile()
        val viewModel = newViewModel(stateFile = stateFile)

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

        viewModel.onPieceRead("AA") // referência: acerta a posição 1 -> AttemptAccepted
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

        viewModel.onPieceRead(wrongPieceTagId) // referência: erro 1 -> AttemptRejected
        viewModel.onScreenAcknowledged() // -> AwaitingAttempt
        viewModel.onPieceRead(wrongPieceTagId) // erro 2 -> AttemptRejected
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
        val viewModel = newViewModel(configuration = sampleConfiguration(idleThresholdMillis = idleThresholdMillis))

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
    fun `pausa manual cancela o relogio de ociosidade -- decisions0059 decisao 3`() = runTest(dispatcher) {
        val stateFile = tempStateFile()
        val viewModel = newViewModel(configuration = sampleConfiguration(idleThresholdMillis = idleThresholdMillis), stateFile = stateFile)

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
        viewModel.onPieceRead(wrongPieceTagId) // referência: erro na posição 1 do Evento 1 -> AttemptRejected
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

    // Peça certa da posição esperada no começo da sessão (sampleInitialState): o fotograma daquela
    // posição (EI-VAL-02), lido do próprio conteúdo de exemplo -- nunca repetido à mão.
    private val firstExpectedTagId: String = sampleInitialState().let { start ->
        sampleContent().eventNamed(start.expectedEventName).frames[start.expectedPosition - 1].tagId
    }

    // Posições do primeiro evento que faltam desde o começo da sessão (sampleInitialState), contadas
    // no próprio conteúdo de exemplo -- pular cada uma leva ao fim do evento, sem tentativa nenhuma.
    private val positionsLeftInFirstEvent: Int = sampleInitialState().let { start ->
        sampleContent().eventNamed(start.expectedEventName).frames.size - start.expectedPosition + 1
    }

    private fun skipRestOfFirstEvent(viewModel: SessionViewModel) =
        repeat(positionsLeftInFirstEvent) { viewModel.onSkipRequested() }

    private fun newViewModelWithIdleThreshold(initialState: SessionState = sampleInitialState()): SessionViewModel =
        newViewModel(configuration = sampleConfiguration(idleThresholdMillis = idleThresholdMillis), initialState = initialState)

    // Um instante além do limiar de ociosidade configurado, com tudo que estava agendado até ali já
    // executado.
    private fun advancePastIdleThreshold() {
        dispatcher.scheduler.advanceTimeBy(idleThresholdMillis + 1)
        dispatcher.scheduler.runCurrent()
    }

    // Faz `action` no meio do limiar de ociosidade e avança até um instante além do prazo contado
    // desde o começo da sessão -- se `action` recomeçasse o relógio, ele ainda não teria vencido.
    private fun runHalfwayThroughIdleThreshold(action: () -> Unit) {
        val halfway = idleThresholdMillis / 2
        dispatcher.scheduler.advanceTimeBy(halfway)
        action()
        dispatcher.scheduler.advanceTimeBy(idleThresholdMillis - halfway + 1)
        dispatcher.scheduler.runCurrent()
    }

    private fun loggedEventTypes(viewModel: SessionViewModel) = reportDeliveredOnExit(viewModel).log.map { it::class }

    // decisions/0059, decisão 1: com a sessão pausada pelo botão, nem a peça certa nem a errada
    // viram tentativa, e a situação guardada da tela de jogo não muda.
    @Test
    fun `peca lida com a sessao pausada pelo botao nao vira tentativa nem troca a tela -- decisions0059 decisao 1, RF-PAU-01`() {
        val viewModel = newViewModel()
        val screenBeforePause = viewModel.uiState.value.screen
        viewModel.onPauseRequested()

        viewModel.onPieceRead(firstExpectedTagId)
        viewModel.onPieceRead(wrongPieceTagId)

        assertEquals(screenBeforePause, viewModel.uiState.value.screen)
        assertEquals(listOf(SessionEvent.Paused::class), loggedEventTypes(viewModel))
    }

    // decisions/0059, decisão 1: a ociosidade tem o mesmo efeito da pausa (RF-PAU-01) -- a peça lida
    // depois dela também é ignorada, e também não recomeça o relógio: nenhuma segunda ociosidade.
    @Test
    fun `peca lida depois da ociosidade vencida nao vira tentativa nem troca a tela nem recomeca o relogio -- decisions0059 decisao 1, RF-PAU-01`() = runTest(dispatcher) {
        val viewModel = newViewModelWithIdleThreshold()
        val screenBeforeIdle = viewModel.uiState.value.screen
        advancePastIdleThreshold()

        viewModel.onPieceRead(firstExpectedTagId)
        advancePastIdleThreshold()

        assertEquals(screenBeforeIdle, viewModel.uiState.value.screen)
        assertEquals(listOf(SessionEvent.WentIdle::class), loggedEventTypes(viewModel))
    }

    // decisions/0059, decisão 1: a peça é ignorada qualquer que seja a situação da tela de jogo
    // guardada na pausa -- também com "aguardando tentativa", a outra que espera uma peça
    // (decisions/0032, decisão 6).
    @Test
    fun `peca lida com a sessao pausada e aguardando tentativa guardada nao vira tentativa -- decisions0059 decisao 1`() {
        val viewModel = newViewModel()
        reachAwaitingAttempt(viewModel)
        val screenBeforePause = viewModel.uiState.value.screen
        viewModel.onPauseRequested()

        viewModel.onPieceRead(firstExpectedTagId)

        assertEquals(screenBeforePause, viewModel.uiState.value.screen)
        assertEquals(listOf(SessionEvent.AttemptRejected::class, SessionEvent.Paused::class), loggedEventTypes(viewModel))
    }

    // decisions/0059, decisões 1 e 3: a peça ignorada não recomeça o relógio -- com a sessão pausada,
    // ele não conta, e nenhuma ociosidade entra no registro.
    @Test
    fun `peca lida com a sessao pausada nao recomeca o relogio de ociosidade -- decisions0059 decisoes 1 e 3`() = runTest(dispatcher) {
        val viewModel = newViewModelWithIdleThreshold()
        viewModel.onPauseRequested()

        viewModel.onPieceRead(firstExpectedTagId)
        advancePastIdleThreshold()

        assertEquals(listOf(SessionEvent.Paused::class), loggedEventTypes(viewModel))
    }

    // decisions/0059, decisão 2: retomar tira a sessão da pausa -- a peça lida volta a ser tentativa,
    // na posição em que a sessão parou, e a retomada em si não entra no registro.
    @Test
    fun `retomar tira a sessao da pausa e a peca lida volta a ser tentativa -- decisions0059 decisao 2`() {
        val viewModel = newViewModel()
        viewModel.onPauseRequested()

        viewModel.onResumeRequested()
        viewModel.onPieceRead(firstExpectedTagId)

        assertIs<SessionScreen.AttemptAccepted>(viewModel.uiState.value.screen)
        assertEquals(listOf(SessionEvent.Paused::class, SessionEvent.AttemptAccepted::class), loggedEventTypes(viewModel))
    }

    // decisions/0059, decisão 3: retomada, a sessão volta a contar o tempo sem tentativa (EI-PAU-06),
    // com o limiar inteiro a partir da retomada -- nunca o resto do prazo de antes da pausa, que o
    // tempo pausado não conta.
    @Test
    fun `retomar recomeca o relogio de ociosidade do zero -- decisions0059 decisao 3, EI-PAU-06`() = runTest(dispatcher) {
        val viewModel = newViewModelWithIdleThreshold()

        runHalfwayThroughIdleThreshold {
            viewModel.onPauseRequested()
            viewModel.onResumeRequested()
        }
        assertFalse(viewModel.uiState.value.paused, "o prazo de antes da pausa ja teria vencido aqui; o recomecado, nao")
        advancePastIdleThreshold()

        assertEquals(listOf(SessionEvent.Paused::class, SessionEvent.WentIdle::class), loggedEventTypes(viewModel))
    }

    // decisions/0059, decisão 2: com a sessão em curso, retomar não faz nada -- nem recomeça o
    // relógio, que vence no tempo contado desde o começo da sessão.
    @Test
    fun `retomar com a sessao em curso nao faz nada -- decisions0059 decisao 2`() = runTest(dispatcher) {
        val viewModel = newViewModelWithIdleThreshold()

        runHalfwayThroughIdleThreshold { viewModel.onResumeRequested() }

        assertEquals(listOf(SessionEvent.WentIdle::class), loggedEventTypes(viewModel))
    }

    // decisions/0059, decisão 2: retomar não mexe no arquivo da sessão pausada -- ele continua com o
    // retrato gravado na pausa (decisions/0010).
    @Test
    fun `retomar nao mexe no arquivo da sessao pausada -- decisions0059 decisao 2`() {
        val stateFile = tempStateFile()
        val viewModel = newViewModel(stateFile = stateFile)
        viewModel.onPauseRequested()
        val savedAtPause = assertNotNull(loadSessionState(stateFile))

        viewModel.onResumeRequested()

        assertEquals(savedAtPause, loadSessionState(stateFile))
    }

    // decisions/0059, decisão 3: o relógio só recomeça com a peça que vira tentativa de verdade e com
    // a retomada. Depois de uma tentativa, nada do que acontece no meio do limiar o recomeça -- a peça
    // lida com a negativa à mostra, que não espera peça; o toque pra seguir; o pulo de cada posição
    // até o fim do evento; o "Continuar" pro evento seguinte; o pedido de saída e o cancelamento dele.
    // A ociosidade vence no prazo contado desde a tentativa.
    @Test
    fun `peca ignorada, toque, pulo, Continuar e pedido de saida nao recomecam o relogio de ociosidade -- decisions0059 decisao 3`() = runTest(dispatcher) {
        val viewModel = newViewModelWithIdleThreshold()
        viewModel.onPieceRead(wrongPieceTagId) // tentativa: a negativa fica à mostra

        runHalfwayThroughIdleThreshold {
            viewModel.onPieceRead(firstExpectedTagId) // ignorada
            viewModel.onScreenAcknowledged() // -> aguardando tentativa
            skipRestOfFirstEvent(viewModel) // -> fim do evento, com perda
            viewModel.onContinueRequested() // -> referência do evento seguinte
            viewModel.onExitRequested()
            viewModel.onExitCancelled()
        }

        val expected: List<KClass<out SessionEvent>> =
            listOf(SessionEvent.AttemptRejected::class) +
                List(positionsLeftInFirstEvent) { SessionEvent.PositionSkipped::class } +
                SessionEvent.WentIdle::class
        assertEquals(expected, loggedEventTypes(viewModel))
    }

    // decisions/0059, decisão 3: o relógio só conta com a sessão em curso -- uma sessão que já começa
    // pausada não chega à ociosidade enquanto não for retomada.
    @Test
    fun `sessao que ja comeca pausada nao conta o tempo de ociosidade -- decisions0059 decisao 3`() = runTest(dispatcher) {
        val viewModel = newViewModelWithIdleThreshold(initialState = sampleInitialState().copy(paused = true))

        advancePastIdleThreshold()

        assertTrue(viewModel.uiState.value.paused)
        assertTrue(loggedEventTypes(viewModel).isEmpty())
    }

    // decisions/0060, decisão 2: o estado exposto diz que a sessão está pausada depois do botão de
    // pausar, e volta a dizer que não está depois de retomar.
    @Test
    fun `pausar pelo botao e retomar aparecem no estado exposto -- decisions0060 decisao 2`() {
        val viewModel = newViewModel()
        assertFalse(viewModel.uiState.value.paused)

        viewModel.onPauseRequested()
        assertTrue(viewModel.uiState.value.paused)

        viewModel.onResumeRequested()
        assertFalse(viewModel.uiState.value.paused)
    }

    // decisions/0060, decisão 2: a ociosidade vencida aparece no estado exposto como a pausa pelo
    // botão (RF-PAU-01).
    @Test
    fun `ociosidade vencida aparece no estado exposto como pausa -- decisions0060 decisao 2, RF-PAU-01`() = runTest(dispatcher) {
        val viewModel = newViewModelWithIdleThreshold()

        advancePastIdleThreshold()

        assertTrue(viewModel.uiState.value.paused)
    }

    // decisions/0060, decisão 4: a pausa não mexe na situação da tela de jogo nem num pedido de saída
    // ainda sem resposta -- retomar volta exatamente aos dois (RF-PAU-01). Com a confirmação de saída
    // aberta, só a ociosidade pausa: o botão de pausar não aparece ali (wireframe.md, Tela de jogo).
    @Test
    fun `ociosidade e retomada preservam a situacao da tela e o pedido de saida -- decisions0060 decisao 4, RF-PAU-01`() = runTest(dispatcher) {
        val viewModel = newViewModelWithIdleThreshold()
        // A situação guardada é o fim do evento, que a ociosidade também alcança (decisions/0060,
        // Consequências) -- diferente de onde a sessão começa e de "aguardando tentativa", pra que
        // voltar a qualquer uma das duas apareça como diferença.
        skipRestOfFirstEvent(viewModel)
        viewModel.onExitRequested()
        val stateBeforePause = viewModel.uiState.value
        assertIs<SessionScreen.SkipMessageShown>(stateBeforePause.screen)

        advancePastIdleThreshold()
        assertEquals(stateBeforePause.copy(paused = true), viewModel.uiState.value)

        viewModel.onResumeRequested()
        assertEquals(stateBeforePause, viewModel.uiState.value)
    }
}
