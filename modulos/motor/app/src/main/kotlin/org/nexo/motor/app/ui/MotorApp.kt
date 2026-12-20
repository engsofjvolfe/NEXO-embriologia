package org.nexo.motor.app.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.window.core.layout.WindowSizeClass
import kotlinx.coroutines.launch
import org.nexo.motor.app.connectivity.ConnectionStateListener
import org.nexo.motor.app.connectivity.PieceReadListener
import org.nexo.motor.app.connectivity.RadioStateListener
import org.nexo.motor.app.connectivity.hasBluetoothPermissions
import org.nexo.motor.app.connectivity.requiredBluetoothPermissions
import org.nexo.motor.app.report.buildReportShareIntent
import org.nexo.motor.app.report.renderReportPdf
import org.nexo.motor.app.report.writeReportCsv
import org.nexo.motor.app.report.writeReportPdf
import org.nexo.motor.core.content.ContentInstance
import org.nexo.motor.core.content.ContentPackageArchive
import org.nexo.motor.core.content.listStoredContentInstances
import org.nexo.motor.core.content.retentionPeriodText
import org.nexo.motor.core.content.sanitizeFileNameBase
import org.nexo.motor.core.content.sanitizeInstanceFileName
import org.nexo.motor.core.content.storeContentPackage
import org.nexo.motor.core.report.ReportFormat
import org.nexo.motor.core.report.SessionConfiguration
import org.nexo.motor.core.session.SessionState
import org.nexo.motor.core.session.deleteSessionState
import org.nexo.motor.core.session.loadSessionState
import java.io.File

// decisions/0046: diretório privado do aplicativo onde cada pacote de conteúdo já importado fica
// guardado, um arquivo por instância -- core/content só sabe "guardar num diretório", decidir
// que diretório é esse (área privada, decisions/0046 Contexto) é responsabilidade daqui.
private const val CONTENT_PACKAGES_DIRECTORY_NAME = "pacotes-de-conteudo"

internal fun contentPackagesDirectory(context: Context): File =
    File(context.filesDir, CONTENT_PACKAGES_DIRECTORY_NAME)

// decisions/0050: abre e fecha o pacote guardado (decisions/0046) a cada leitura de imagem, nunca
// mantém o arquivo aberto entre uma leitura e outra.
private fun readStoredFrameImage(context: Context, instanceName: String, path: String): ByteArray =
    ContentPackageArchive(File(contentPackagesDirectory(context), sanitizeInstanceFileName(instanceName)))
        .use { it.readImage(path) }

// decisions/0054: conteúdo do relatório já montado (core/report.buildReportCsv/
// buildReportPdfLines, chamado de dentro de SessionViewModel.onExitConfirmed) -- guardado aqui em
// memória, nunca escrito em arquivo sozinho; só vira arquivo de verdade quando a pessoa pede
// "Exportar" ou "Compartilhar" na tela de Resultado.
private data class ReportContent(val instanceName: String, val csv: String, val pdfLines: List<String>)

// Nome de arquivo do relatório, único lugar que combina o nome base (sanitizado) com a extensão
// de um formato -- `ReportFormat.extension`, nunca escrita de novo aqui; reaproveitado pelas duas
// funções abaixo, que antes repetiam essa montagem cada uma por conta própria.
private fun reportFileName(content: ReportContent, format: ReportFormat): String =
    "${sanitizeFileNameBase(content.instanceName)}.${format.extension}"

// decisions/0054, ponto 2: escreve só o formato escolhido -- a única ação que grava arquivo de
// verdade por trás do botão "Exportar", disparada só por esse pedido explícito.
private fun exportReportFormat(context: Context, content: ReportContent, format: ReportFormat) {
    when (format) {
        ReportFormat.CSV -> writeReportCsv(context, reportFileName(content, format), content.csv) {}
        ReportFormat.PDF -> writeReportPdf(context, reportFileName(content, format), renderReportPdf(content.pdfLines)) {}
    }
}

// decisions/0054, ponto 3 (igual a decisions/0019, decisão 4): monta os dois formatos na hora,
// entrega direto pra outro aplicativo -- escreve os dois arquivos pra obter o Uri de cada um
// (exigido por ACTION_SEND_MULTIPLE), encadeado porque o caminho anterior ao Android 10 só
// devolve o Uri de forma assíncrona (MediaScannerConnection.scanFile).
private fun shareReport(context: Context, content: ReportContent) {
    writeReportCsv(context, reportFileName(content, ReportFormat.CSV), content.csv) { csvUri ->
        writeReportPdf(context, reportFileName(content, ReportFormat.PDF), renderReportPdf(content.pdfLines)) { pdfUri ->
            context.startActivity(buildReportShareIntent(csvUri, pdfUri))
        }
    }
}

// O seletor de arquivo (ACTION_OPEN_DOCUMENT, DA-IMP-04) devolve um Uri de conteúdo, nunca um File
// direto -- core só sabe trabalhar com java.io.File (decisions/0046, decisão 2), então o conteúdo
// do Uri escolhido precisa ser copiado pra um arquivo temporário antes de chamar storeContentPackage.
internal fun importPickedContentPackage(context: Context, uri: Uri): ImportScreenResult {
    val arquivoTemporario = File.createTempFile("pacote-de-conteudo-", ".zip", context.cacheDir)
    context.contentResolver.openInputStream(uri)?.use { entrada ->
        arquivoTemporario.outputStream().use { saida -> entrada.copyTo(saida) }
    }

    val resultado = storeContentPackage(arquivoTemporario, contentPackagesDirectory(context))
    arquivoTemporario.delete()

    return if (resultado.instance != null) {
        ImportScreenResult.Accepted
    } else {
        ImportScreenResult.Rejected(resultado.violations.map { it.toDisplayText() })
    }
}

/**
 * Ponto de entrada real das telas do motor -- decide, ao abrir, entre sessão pausada
 * (EI-NAV-01) e navegação normal (EI-NAV-02), e encadeia as nove telas de navegação com a tela
 * de jogo. Mecanismo decidido em decisions/0040. Encadeamento de pausar/sair confere com o
 * protótipo navegável já validado (decisions/0036): pausar leva à tela de Sessão pausada
 * (DA-RET-01), sair confirmado leva ao Resultado (DA-RET-14, EI-PAU-04), nunca direto à
 * Navegação. Gatilho de Consentimento e de Importar conteúdo: decisions/0045.
 *
 * A Navegação lê `listStoredContentInstances` de verdade (decisions/0046, decisions/0048); tocar
 * num evento real resolve a seleção de verdade e monta uma sessão real (decisions/0048) -- só o
 * caminho de retomada de sessão pausada continua dependendo de `conteudoInicialDeEstadoDeJogo()`
 * (`src/debug/ConteudoInicial.kt` em build de depuração, `src/release/ConteudoInicial.kt`, sempre
 * vazio, em build de produção -- decisions/0042), pendência própria registrada em
 * tasks.md/findings.md.
 */
private sealed interface AppScreen {
    data class Paused(val eventName: String) : AppScreen
    data object Navigation : AppScreen

    // `selection` é a instância/tema/evento reais escolhidos na Navegação (decisions/0048).
    data class Configuration(val selection: NavigationSelection) : AppScreen

    // `instance` é a instância real de quem está prestes a iniciar sessão -- fonte de
    // collectionPurpose/retentionPeriod pro texto real de EI-REG-09 (decisions/0051).
    data class Consent(val instance: ContentInstance) : AppScreen
    data object ImportContent : AppScreen
    data object Game : AppScreen
    data object Result : AppScreen
}

// EI-REG-09: finalidade (texto livre, escrito por quem monta o conteúdo) e prazo (convertido do
// formato técnico pra frase legível, core/content.retentionPeriodText) -- decisions/0051.
private fun consentTextFor(instance: ContentInstance): String =
    "${instance.collectionPurpose} Os dados que identificam quem joga ficam guardados por " +
        "${retentionPeriodText(instance.retentionPeriod)}."

// Ingredientes já prontos de uma sessão real, escolhidos na Configuração, aguardando só o
// Consentimento (quando não há escolha lembrada) antes de virar um SessionViewModel de verdade --
// sem isso, a Configuração precisaria recalcular tudo de novo depois do Consentimento, ou o
// Consentimento precisaria saber montar uma SessionConfiguration sozinho (duplicando a mesma
// lógica nos dois pontos).
private data class PendingSessionStart(
    val instance: ContentInstance,
    val configuration: SessionConfiguration,
    val initialState: SessionState,
)

// Sessão real em jogo: o ViewModel (decisions/0026) e o nome da instância a que ele pertence, só
// pra nomear o arquivo de relatório (EI-REG-05) -- null enquanto AppScreen.Game mostra o caminho
// de retomada de sessão pausada, ainda sem reconstrução real (ver tasks.md/findings.md).
private data class ActiveSession(val viewModel: SessionViewModel, val instanceName: String)

private fun activateSession(pending: PendingSessionStart, context: Context): ActiveSession = ActiveSession(
    viewModel = SessionViewModel(
        instance = pending.instance,
        configuration = pending.configuration,
        initialState = pending.initialState,
        pausedStateFile = pausedSessionFile(context),
    ),
    instanceName = pending.instance.name,
)

// Visível (não privado) pra MotorAppTest.kt montar o mesmo caminho de arquivo sem duplicar o
// nome, separado da função abaixo porque o teste não tem um Context de produção pra passar por
// ela inteira.
internal const val PAUSED_SESSION_FILE_NAME = "sessao-pausada.json"

private fun pausedSessionFile(context: Context): File =
    File(context.filesDir, PAUSED_SESSION_FILE_NAME)

@Composable
fun MotorApp(
    onGameSessionActivated: (PieceReadListener, ConnectionStateListener, RadioStateListener) -> Unit = { _, _, _ -> },
    onGameSessionDeactivated: () -> Unit = {},
    shouldShowBluetoothPermissionRationale: () -> Boolean = { false },
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var current by remember {
        val paused = loadSessionState(pausedSessionFile(context))
        mutableStateOf<AppScreen>(
            if (paused != null) AppScreen.Paused(paused.expectedEventName) else AppScreen.Navigation,
        )
    }
    // Caminho de retomada de sessão pausada -- ainda não reconstrói o SessionViewModel de verdade
    // (findings.md, 2026-12-14); AppScreen.Game usa isto quando activeSession é null.
    var gameUiState by remember { mutableStateOf(conteudoInicialDeEstadoDeJogo()) }
    var activeSession by remember { mutableStateOf<ActiveSession?>(null) }
    var pendingSessionStart by remember { mutableStateOf<PendingSessionStart?>(null) }
    // decisions/0054: conteúdo do relatório já gerado (EI-PAU-04, dentro do próprio
    // onExitConfirmed), aguardando um pedido explícito de exportar/compartilhar na tela de
    // Resultado -- nulo enquanto AppScreen.Result mostra o caminho de demonstração sem sessão
    // real (activeSession == null).
    var reportContent by remember { mutableStateOf<ReportContent?>(null) }
    // decisions/0048: nenhum id recolhido por padrão -- toda instância/tema nasce expandido;
    // alternar um toque num item expansível soma ou tira o id dele deste conjunto.
    var collapsedNavigationEntryIds by remember { mutableStateOf(emptySet<String>()) }
    // Campo "Tempo de ociosidade" (EI-NAV-05) começa vazio -- EI-CFG-01 diz que esse número é
    // sempre escolhido por quem configura a sessão, nunca pelo motor; unidade do texto decidida
    // em decisions/0049.
    var idleThresholdText by remember { mutableStateOf("") }
    // decisions/0045: null enquanto ninguém marcou "lembrar minha escolha" ainda.
    val rememberedConsent by consentChoiceFlow(context).collectAsState(initial = null)
    var importResult by remember { mutableStateOf<ImportScreenResult?>(null) }
    val importDocumentLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            importResult = importPickedContentPackage(context, uri)
        }
    }

    // decisions/0052: enquanto activeSession existir, o SessionViewModel (já implementa as três
    // interfaces) é quem recebe cada aviso de peça lida/estado de conexão/rádio -- troca de sessão
    // ou saída da tela de jogo (ambas mudam ou zeram activeSession) sempre passam por onDispose
    // antes de um onGameSessionActivated novo, nunca os dois ouvintes ativos ao mesmo tempo.
    //
    // decisions/0053: onGameSessionActivated só é chamado depois que a permissão de Bluetooth já
    // está concedida -- faltando ela, dispara o pedido direto (primeira vez) ou mostra a
    // explicação antes (depois de uma recusa anterior, shouldShowBluetoothPermissionRationale).
    // activatedSession guarda qual sessão de fato chegou a chamar onGameSessionActivated, pra
    // onDispose nunca chamar onGameSessionDeactivated numa sessão cuja ativação ficou pendente --
    // sem onGameSessionActivated, MainActivity nunca chamou bindService, então desvincular
    // (unbindService, dentro de onGameSessionDeactivated) derrubaria o aplicativo de verdade.
    var activatedSession by remember { mutableStateOf<ActiveSession?>(null) }
    var bluetoothPermissionRationaleVisible by remember { mutableStateOf(false) }

    fun activateGameSession(session: ActiveSession) {
        onGameSessionActivated(session.viewModel, session.viewModel, session.viewModel)
        activatedSession = session
        bluetoothPermissionRationaleVisible = false
    }

    val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val session = activeSession
        if (session != null && results.values.all { it }) {
            activateGameSession(session)
        }
    }

    DisposableEffect(activeSession) {
        val session = activeSession
        when {
            session == null -> Unit
            hasBluetoothPermissions(context) -> activateGameSession(session)
            shouldShowBluetoothPermissionRationale() -> bluetoothPermissionRationaleVisible = true
            else -> bluetoothPermissionLauncher.launch(requiredBluetoothPermissions())
        }
        onDispose {
            // session != null é obrigatório aqui -- com os dois nulos (a própria primeira
            // composição, antes de qualquer sessão existir), "activatedSession === session" seria
            // null === null, verdadeiro por acaso, chamando onGameSessionDeactivated() sem nenhuma
            // sessão real de verdade.
            if (session != null && activatedSession === session) {
                onGameSessionDeactivated()
                activatedSession = null
            }
            bluetoothPermissionRationaleVisible = false
        }
    }

    // EI-REG-02/EI-PAU-04: relatório gerado ao final de TODA sessão, não só ao sair --
    // reaproveitado nos dois pontos que levam a AppScreen.Result (sair confirmado, terminar sem
    // próximo evento), nunca duplicado entre eles. onExitConfirmed (decisions/0023) já monta o
    // conteúdo (buildReportCsv/buildReportPdfLines) e limpa o estado retomável, nessa ordem, mesmo
    // sem a tela de Resultado disparar isso sozinha -- só guarda esse conteúdo em memória aqui
    // (decisions/0054), nunca escreve arquivo nenhum sem pedido explícito da pessoa.
    fun finishSessionAndShowResult(session: ActiveSession) {
        session.viewModel.onExitConfirmed { csv, pdfLines ->
            reportContent = ReportContent(instanceName = session.instanceName, csv = csv, pdfLines = pdfLines)
        }
        current = AppScreen.Result
    }

    when (val screen = current) {
        is AppScreen.Paused -> PausedSessionScreen(
            eventName = screen.eventName,
            onResumeRequested = {
                gameUiState = conteudoInicialDeEstadoDeJogo()
                current = AppScreen.Game
            },
            onExitRequested = {
                deleteSessionState(pausedSessionFile(context))
                current = AppScreen.Navigation
            },
        )
        AppScreen.Navigation -> {
            // Lido uma vez por composição, nunca duas (uma pra montar as entradas, outra pra
            // resolver o toque) -- decisions/0046: custo de reler desprezível, nunca duas
            // representações do mesmo pacote podendo divergir entre si.
            val storedInstances = listStoredContentInstances(contentPackagesDirectory(context))
            NavigationScreen(
                searchText = "",
                onSearchTextChanged = {},
                entries = navigationEntriesFrom(storedInstances, collapsedNavigationEntryIds),
                onEntryClicked = { entry ->
                    // decisions/0048: tocar numa entrada expansível (instância ou tema) alterna
                    // expandir/recolher; tocar numa folha (evento) resolve a instância/tema/evento
                    // reais e segue pra Configuração já com essa seleção.
                    if (entry.expandable) {
                        collapsedNavigationEntryIds = if (entry.expanded) {
                            collapsedNavigationEntryIds + entry.id
                        } else {
                            collapsedNavigationEntryIds - entry.id
                        }
                    } else {
                        val selection = navigationSelectionFor(storedInstances, entry.id)
                        if (selection != null) {
                            current = AppScreen.Configuration(selection)
                        }
                    }
                },
                onImportContentRequested = {
                    importResult = null
                    current = AppScreen.ImportContent
                },
            )
        }
        AppScreen.ImportContent -> ImportContentScreen(
            result = importResult,
            onSelectFileRequested = { importDocumentLauncher.launch(arrayOf("application/zip")) },
            onBackRequested = { current = AppScreen.Navigation },
        )
        is AppScreen.Configuration -> {
            val selection = screen.selection
            // remember(selection): cada seleção nova (tocar noutro evento na Navegação) começa
            // com configuração própria, nunca arrastando a edição de uma seleção anterior.
            val sessionEventNamesInScope = remember(selection) { sessionScopeEventNames(selection) }
            var eventConfigs by remember(selection) {
                mutableStateOf(initialEventConfigs(selection.instance, sessionEventNamesInScope))
            }
            var selectedStartingPosition by remember(selection) { mutableStateOf(1) }
            var selectedEventNameForTablet by remember(selection) {
                mutableStateOf(sessionEventNamesInScope.firstOrNull())
            }

            SessionConfigurationScreen(
                isTabletLayout = currentWindowAdaptiveInfo().windowSizeClass
                    .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND),
                startingPositionOptions = (1..selection.event.frames.size).toList(),
                selectedStartingPosition = selectedStartingPosition,
                onStartingPositionSelected = { selectedStartingPosition = it },
                eventConfigs = eventConfigs,
                selectedEventName = selectedEventNameForTablet,
                onEventSelected = { selectedEventNameForTablet = it },
                onSkipAvailableChanged = { eventName, value ->
                    eventConfigs = eventConfigs.map {
                        if (it.eventName == eventName) it.copy(skipAvailable = value) else it
                    }
                },
                onHintThresholdChanged = { eventName, value ->
                    eventConfigs = eventConfigs.map {
                        if (it.eventName == eventName) it.copy(hintThresholdText = value) else it
                    }
                },
                onStudyThresholdChanged = { eventName, value ->
                    eventConfigs = eventConfigs.map {
                        if (it.eventName == eventName) it.copy(studyThresholdText = value) else it
                    }
                },
                idleThresholdText = idleThresholdText,
                onIdleThresholdChanged = { idleThresholdText = it },
                onStartSessionRequested = {
                    val pending = PendingSessionStart(
                        instance = selection.instance,
                        configuration = buildSessionConfiguration(
                            eventNames = sessionEventNamesInScope,
                            eventConfigs = eventConfigs,
                            startingPosition = selectedStartingPosition,
                            idleThresholdMillis = idleThresholdMillisFrom(idleThresholdText),
                        ),
                        initialState = SessionState(
                            expectedEventName = sessionEventNamesInScope.first(),
                            expectedPosition = selectedStartingPosition,
                            paused = false,
                            log = emptyList(),
                        ),
                    )
                    // decisions/0045: sem escolha lembrada, passa por Consentimento antes do jogo;
                    // com escolha lembrada, vai direto -- EI-REG-03 (pedir no momento de registrar
                    // dado de identificação) já foi atendido numa sessão anterior.
                    if (rememberedConsent == null) {
                        pendingSessionStart = pending
                        current = AppScreen.Consent(selection.instance)
                    } else {
                        activeSession = activateSession(pending, context)
                        current = AppScreen.Game
                    }
                },
                rememberedConsentGiven = rememberedConsent?.given,
                onConsentReminderClicked = { current = AppScreen.Consent(selection.instance) },
            )
        }
        is AppScreen.Consent -> ConsentScreen(
            consentText = consentTextFor(screen.instance),
            // EI-REG-03: "Continuar" nunca trava a sessão -- sem "Li e concordo" (given = false),
            // a sessão segue normalmente, só sem dado de identificação (findings.md, 2026-09-07).
            onContinueRequested = { given, rememberChoice ->
                coroutineScope.launch {
                    saveConsentChoice(
                        context,
                        if (rememberChoice) RememberedConsent(given = given) else null,
                    )
                }
                pendingSessionStart?.let { pending ->
                    activeSession = activateSession(pending, context)
                    pendingSessionStart = null
                }
                current = AppScreen.Game
            },
        )
        AppScreen.Game -> {
            val session = activeSession
            if (session != null) {
                val uiState by session.viewModel.uiState.collectAsState()
                SessionGameScreen(
                    uiState = uiState,
                    onScreenAcknowledged = session.viewModel::onScreenAcknowledged,
                    onSkipRequested = session.viewModel::onSkipRequested,
                    onContinueRequested = {
                        val hasNextEvent = when (val gameScreen = uiState.screen) {
                            is SessionScreen.EventSummary -> gameScreen.hasNextEvent
                            is SessionScreen.SkipMessageShown -> gameScreen.hasNextEvent
                            else -> false
                        }
                        if (hasNextEvent) {
                            session.viewModel.onContinueRequested()
                        } else {
                            finishSessionAndShowResult(session)
                        }
                    },
                    onExitRequested = session.viewModel::onExitRequested,
                    onExitCancelled = session.viewModel::onExitCancelled,
                    onExitConfirmed = { finishSessionAndShowResult(session) },
                    onPauseRequested = {
                        session.viewModel.onPauseRequested()
                        current = AppScreen.Paused(session.viewModel.currentEventName())
                    },
                    readFrameImage = { path -> readStoredFrameImage(context, session.instanceName, path) },
                    bluetoothPermissionRationaleVisible = bluetoothPermissionRationaleVisible,
                    onRequestBluetoothPermission = {
                        bluetoothPermissionLauncher.launch(requiredBluetoothPermissions())
                    },
                )
            } else {
                SessionGameScreen(
                    uiState = gameUiState,
                    onScreenAcknowledged = {},
                    onSkipRequested = {},
                    onContinueRequested = { current = AppScreen.Result },
                    onExitRequested = { gameUiState = gameUiState.copy(exitConfirmationRequested = true) },
                    onExitCancelled = { gameUiState = gameUiState.copy(exitConfirmationRequested = false) },
                    onExitConfirmed = { current = AppScreen.Result },
                    onPauseRequested = { current = AppScreen.Paused("") },
                    // conteudoInicialDeEstadoDeJogo() (decisions/0042) sempre começa em
                    // AwaitingAttempt e nunca chega a SessionScreen.Reference -- nunca chamada de
                    // verdade neste caminho de demonstração.
                    readFrameImage = { ByteArray(0) },
                )
            }
        }
        AppScreen.Result -> {
            val session = activeSession
            val content = reportContent
            ResultScreen(
                errorCount = session?.viewModel?.errorCount() ?: 0,
                skipCount = session?.viewModel?.skipCount() ?: 0,
                pauseCount = session?.viewModel?.pauseCount() ?: 0,
                onExportFormatSelected = { format -> content?.let { exportReportFormat(context, it, format) } },
                onShare = { content?.let { shareReport(context, it) } },
                onBackToNavigation = {
                    activeSession = null
                    reportContent = null
                    current = AppScreen.Navigation
                },
            )
        }
    }
}
