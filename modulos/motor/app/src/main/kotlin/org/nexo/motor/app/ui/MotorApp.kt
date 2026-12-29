package org.nexo.motor.app.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import org.nexo.motor.app.report.pendingReportFile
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
import org.nexo.motor.core.report.PendingReport
import org.nexo.motor.core.report.ReportFormat
import org.nexo.motor.core.report.SessionConfiguration
import org.nexo.motor.core.report.buildReportCsv
import org.nexo.motor.core.report.buildReportPdfLines
import org.nexo.motor.core.report.deletePendingReport
import org.nexo.motor.core.report.loadPendingReport
import org.nexo.motor.core.report.reportErrorCount
import org.nexo.motor.core.report.reportPauseCount
import org.nexo.motor.core.report.reportSkipCount
import org.nexo.motor.core.report.savePendingReport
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

// Escreve um formato do relatório na pasta pública -- a única escrita de arquivo de verdade, por
// trás de "Exportar" e "Compartilhar", sempre por pedido explícito (decisions/0054). Único lugar
// que monta o texto de cada formato a partir do registro da sessão (decisions/0056) e que combina
// o nome base (sanitizado) com a extensão do formato (`ReportFormat.extension`, nunca escrita de
// novo aqui).
private fun writeReportFormat(context: Context, report: PendingReport, format: ReportFormat, onWritten: (Uri) -> Unit) {
    val fileName = "${sanitizeFileNameBase(report.instanceName)}.${format.extension}"
    when (format) {
        ReportFormat.CSV -> writeReportCsv(context, fileName, buildReportCsv(report.configuration, report.log), onWritten)
        ReportFormat.PDF -> writeReportPdf(
            context,
            fileName,
            renderReportPdf(buildReportPdfLines(report.configuration, report.log)),
            onWritten,
        )
    }
}

// decisions/0054, ponto 3: monta os dois formatos na hora e entrega direto pra outro aplicativo --
// escreve os dois arquivos pra obter o Uri de cada um (exigido por ACTION_SEND_MULTIPLE),
// encadeado porque o caminho anterior ao Android 10 só devolve o Uri de forma assíncrona
// (MediaScannerConnection.scanFile). `onShared` roda depois dos dois arquivos escritos.
private fun shareReport(context: Context, report: PendingReport, onShared: () -> Unit) {
    writeReportFormat(context, report, ReportFormat.CSV) { csvUri ->
        writeReportFormat(context, report, ReportFormat.PDF) { pdfUri ->
            onShared()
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
 * (EI-NAV-01), a cópia escondida do relatório mais recente (decisions/0055) e navegação normal
 * (EI-NAV-02), e encadeia as telas de navegação com a tela de jogo. Mecanismo decidido em
 * decisions/0040. Encadeamento de pausar/sair confere com o protótipo navegável já validado
 * (decisions/0036): pausar leva à tela de Sessão pausada (DA-RET-01), sair confirmado leva ao
 * Resultado (DA-RET-14, EI-PAU-04), nunca direto à Navegação. A ociosidade vencida leva à mesma
 * Sessão pausada (decisions/0060) -- caminho que o protótipo não tem (findings.md). Gatilho de
 * Consentimento e de Importar conteúdo: decisions/0045.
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

    // decisions/0056: o registro mostrado viaja dentro da própria tela, nunca num estado solto ao
    // lado dela (mesmo mecanismo de Consent, decisions/0051) -- nulo só no caminho de
    // demonstração, sem sessão real. decisions/0055: `reopenedAtLaunch` diz se este Resultado veio
    // da abertura do aplicativo (cópia escondida reaberta) ou do fim de uma sessão agora -- decide
    // se confirmar sair sem exportar apaga a cópia (decisão 4b).
    data class Result(val report: PendingReport?, val reopenedAtLaunch: Boolean = false) : AppScreen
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

// Sessão real em jogo: o ViewModel (decisions/0026) e o nome da instância a que ele pertence, pra
// ler as imagens dos fotogramas do pacote guardado -- null enquanto AppScreen.Game mostra o
// caminho de retomada de sessão pausada, ainda sem reconstrução real (ver tasks.md/findings.md).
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

private const val PAUSED_SESSION_FILE_NAME = "sessao-pausada.json"

// Visível (não privado) pra MotorAppTest.kt preparar e conferir o mesmo arquivo, mesmo papel de
// contentPackagesDirectory, acima.
internal fun pausedSessionFile(context: Context): File =
    File(context.filesDir, PAUSED_SESSION_FILE_NAME)

// decisions/0040 (EI-NAV-01/EI-NAV-02), estendido por decisions/0055 (decisão 3): sessão pausada
// primeiro; sem ela, a cópia escondida do relatório mais recente; sem as duas, a Navegação. Cada
// arquivo lido uma vez só, na primeira composição.
private fun launchScreenFor(context: Context): AppScreen {
    loadSessionState(pausedSessionFile(context))?.let { return AppScreen.Paused(it.expectedEventName) }
    loadPendingReport(pendingReportFile(context))?.let { return AppScreen.Result(it, reopenedAtLaunch = true) }
    return AppScreen.Navigation
}

@Composable
fun MotorApp(
    onGameSessionActivated: (PieceReadListener, RadioStateListener) -> Unit = { _, _ -> },
    onGameSessionDeactivated: () -> Unit = {},
    shouldShowBluetoothPermissionRationale: () -> Boolean = { false },
    onBluetoothAccessoryActivated: (PieceReadListener, ConnectionStateListener, RadioStateListener) -> Unit = { _, _, _ -> },
    onBluetoothAccessoryDeactivated: () -> Unit = {},
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var current by remember { mutableStateOf(launchScreenFor(context)) }
    // Caminho de retomada de sessão pausada -- ainda não reconstrói o SessionViewModel de verdade
    // (findings.md, 2026-12-14); AppScreen.Game usa isto quando activeSession é null.
    var gameUiState by remember { mutableStateOf(conteudoInicialDeEstadoDeJogo()) }
    var activeSession by remember { mutableStateOf<ActiveSession?>(null) }
    var pendingSessionStart by remember { mutableStateOf<PendingSessionStart?>(null) }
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
    // interfaces) é quem recebe cada aviso de peça lida/estado de conexão/rádio -- trocar de sessão
    // ou zerar activeSession sempre passa por onDispose antes de uma ativação nova, nunca os
    // ouvintes de duas sessões ativos ao mesmo tempo.
    //
    // decisions/0057: duas ligações separadas, uma por leitura, as duas entregando a mesma
    // instância de SessionViewModel. A da leitura por NFC (onGameSessionActivated) acontece assim
    // que a sessão existe, sem depender de permissão nenhuma. A do acessório por Bluetooth
    // (onBluetoothAccessoryActivated) segue a checagem de decisions/0053: só com a permissão de
    // Bluetooth concedida -- faltando ela, dispara o pedido direto (primeira vez) ou mostra a
    // explicação antes (depois de uma recusa anterior, shouldShowBluetoothPermissionRationale).
    // accessoryActivatedSession guarda qual sessão de fato chegou a chamar
    // onBluetoothAccessoryActivated, pra onDispose nunca chamar onBluetoothAccessoryDeactivated numa
    // sessão cujo acessório não chegou a ser ativado (pedido pendente ou recusado) -- sem
    // onBluetoothAccessoryActivated, MainActivity nunca chamou bindService, então desvincular
    // (unbindService, dentro de onBluetoothAccessoryDeactivated) derrubaria o aplicativo de verdade.
    var accessoryActivatedSession by remember { mutableStateOf<ActiveSession?>(null) }
    var bluetoothPermissionRationaleVisible by remember { mutableStateOf(false) }

    // decisions/0053, ponto 3: o acessório liga só com a permissão de Bluetooth concedida -- a
    // regra num lugar só, usada antes do pedido e no retorno dele. Devolve se ligou.
    fun activateBluetoothAccessoryIfPermitted(session: ActiveSession): Boolean {
        if (!hasBluetoothPermissions(context)) return false
        onBluetoothAccessoryActivated(session.viewModel, session.viewModel, session.viewModel)
        accessoryActivatedSession = session
        bluetoothPermissionRationaleVisible = false
        return true
    }

    // O retorno do pedido decide pela mesma regra de antes dele, nunca pelo mapa devolvido pelo
    // próprio pedido -- um pedido interrompido devolve o mapa vazio, que passaria por concedido
    // (findings.md).
    val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { _ ->
        activeSession?.let { activateBluetoothAccessoryIfPermitted(it) }
    }

    // Único lugar que dispara o pedido do sistema: direto, na primeira vez; pelo botão da
    // explicação, depois de uma recusa anterior (decisions/0053, ponto 3).
    fun requestBluetoothPermission() = bluetoothPermissionLauncher.launch(requiredBluetoothPermissions())

    DisposableEffect(activeSession) {
        val session = activeSession
        if (session != null) {
            onGameSessionActivated(session.viewModel, session.viewModel)
            if (!activateBluetoothAccessoryIfPermitted(session)) {
                if (shouldShowBluetoothPermissionRationale()) {
                    bluetoothPermissionRationaleVisible = true
                } else {
                    requestBluetoothPermission()
                }
            }
        }
        onDispose {
            // decisions/0057, ponto 4: ordem inversa da ativação -- primeiro o acessório, se
            // ativado; depois a leitura por NFC. session != null é obrigatório aqui -- com os dois
            // nulos (a própria primeira composição, antes de qualquer sessão existir),
            // "accessoryActivatedSession === session" seria null === null, verdadeiro por acaso.
            if (session != null) {
                if (accessoryActivatedSession === session) {
                    onBluetoothAccessoryDeactivated()
                    accessoryActivatedSession = null
                }
                onGameSessionDeactivated()
            }
            bluetoothPermissionRationaleVisible = false
        }
    }

    // EI-REG-02/EI-PAU-04: relatório gerado ao final de TODA sessão, não só ao sair --
    // reaproveitado nos dois pontos que levam a AppScreen.Result (sair confirmado, terminar sem
    // próximo evento), nunca duplicado entre eles. onExitConfirmed (decisions/0023) entrega o
    // registro da sessão (decisions/0056) antes de limpar o estado retomável -- gravado ali mesmo
    // como cópia escondida na área privada do aplicativo, nunca na pasta pública (decisions/0055),
    // e levado pra tela de Resultado dentro da própria AppScreen.Result. decisions/0052, ponto 3:
    // sair e terminar são saídas da tela de jogo -- a sessão deixa de existir aqui, e as ligações
    // de leitura dela se desfazem junto (onDispose, acima).
    fun finishSessionAndShowResult(session: ActiveSession) {
        session.viewModel.onExitConfirmed { report ->
            savePendingReport(pendingReportFile(context), report)
            current = AppScreen.Result(report)
        }
        activeSession = null
    }

    when (val screen = current) {
        is AppScreen.Paused -> PausedSessionScreen(
            eventName = screen.eventName,
            onResumeRequested = {
                // decisions/0059, decisão 4: com a sessão ainda na memória, "Retomar" tira ela da
                // pausa antes de voltar à tela de jogo.
                activeSession?.viewModel?.onResumeRequested()
                gameUiState = conteudoInicialDeEstadoDeJogo()
                current = AppScreen.Game
            },
            onExitRequested = {
                deleteSessionState(pausedSessionFile(context))
                // decisions/0052, ponto 3: sair da sessão desfaz as ligações de leitura dela.
                activeSession = null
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
                // decisions/0060, decisão 3: a tela segue o estado da sessão -- pausada pelo botão
                // ou pela ociosidade, vai pra Sessão pausada pelo mesmo caminho.
                val paused = uiState.paused
                LaunchedEffect(paused) {
                    if (paused) current = AppScreen.Paused(session.viewModel.currentEventName())
                }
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
                    onPauseRequested = session.viewModel::onPauseRequested,
                    readFrameImage = { path -> readStoredFrameImage(context, session.instanceName, path) },
                    bluetoothPermissionRationaleVisible = bluetoothPermissionRationaleVisible,
                    onRequestBluetoothPermission = ::requestBluetoothPermission,
                )
            } else {
                SessionGameScreen(
                    uiState = gameUiState,
                    onScreenAcknowledged = {},
                    onSkipRequested = {},
                    // Sem SessionViewModel, não existe registro (architecture.md, Ponto de entrada
                    // real): o Resultado vai sem ele.
                    onContinueRequested = { current = AppScreen.Result(report = null) },
                    onExitRequested = { gameUiState = gameUiState.copy(exitConfirmationRequested = true) },
                    onExitCancelled = { gameUiState = gameUiState.copy(exitConfirmationRequested = false) },
                    onExitConfirmed = { current = AppScreen.Result(report = null) },
                    onPauseRequested = { current = AppScreen.Paused("") },
                    // conteudoInicialDeEstadoDeJogo() (decisions/0042) sempre começa em
                    // AwaitingAttempt e nunca chega a SessionScreen.Reference -- nunca chamada de
                    // verdade neste caminho de demonstração.
                    readFrameImage = { ByteArray(0) },
                )
            }
        }
        is AppScreen.Result -> {
            val report = screen.report
            // decisions/0056: os três números saem do registro mostrado, pela regra única de
            // core/report -- sem registro (caminho de demonstração), a lista vazia conta zero.
            val log = report?.log.orEmpty()
            // decisions/0055, decisão 4a: exportar ou compartilhar, em qualquer uma das duas telas
            // de Resultado, apaga a cópia escondida depois de o arquivo de verdade ser escrito.
            val discardPendingReport = { deletePendingReport(pendingReportFile(context)) }
            ResultScreen(
                errorCount = reportErrorCount(log),
                skipCount = reportSkipCount(log),
                pauseCount = reportPauseCount(log),
                onExportFormatSelected = { format ->
                    report?.let { writeReportFormat(context, it, format) { discardPendingReport() } }
                },
                onShare = { report?.let { shareReport(context, it, onShared = discardPendingReport) } },
                // decisions/0055, decisão 4b: só no Resultado reaberto na abertura do aplicativo
                // confirmar sair sem exportar apaga a cópia -- ali é a segunda chance; no Resultado
                // de uma sessão que acabou de terminar, a cópia continua guardada.
                onExitWithoutExportingConfirmed = {
                    if (screen.reopenedAtLaunch) discardPendingReport()
                },
                onBackToNavigation = { current = AppScreen.Navigation },
            )
        }
    }
}
