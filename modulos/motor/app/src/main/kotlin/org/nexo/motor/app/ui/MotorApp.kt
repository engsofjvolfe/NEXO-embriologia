package org.nexo.motor.app.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.window.core.layout.WindowSizeClass
import kotlinx.coroutines.launch
import org.nexo.motor.core.content.listStoredContentInstances
import org.nexo.motor.core.content.storeContentPackage
import org.nexo.motor.core.session.deleteSessionState
import org.nexo.motor.core.session.loadSessionState
import java.io.File

// decisions/0046: diretório privado do aplicativo onde cada pacote de conteúdo já importado fica
// guardado, um arquivo por instância -- core/content só sabe "guardar num diretório", decidir
// que diretório é esse (área privada, decisions/0046 Contexto) é responsabilidade daqui.
private const val CONTENT_PACKAGES_DIRECTORY_NAME = "pacotes-de-conteudo"

internal fun contentPackagesDirectory(context: Context): File =
    File(context.filesDir, CONTENT_PACKAGES_DIRECTORY_NAME)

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
 * Nenhum dado de conteúdo (nome de instância, tema, evento) é declarado aqui -- este arquivo
 * chama `conteudoInicialDe*()` sem saber de onde vem a resposta: em build de depuração, vem de
 * `src/debug/ConteudoInicial.kt` (conteúdo de exemplo, só pra teste visual); em build de
 * produção, vem de `src/release/ConteudoInicial.kt` (sempre vazio, porque o aplicativo ainda não
 * tem nenhum jeito real de carregar conteúdo importado) -- decisions/0042.
 */
private sealed interface AppScreen {
    data class Paused(val eventName: String) : AppScreen
    data object Navigation : AppScreen

    // `selection` é o evento real escolhido na Navegação como ponto de entrada da sessão --
    // ainda não consumido por SessionConfigurationScreen (continua recebendo dado de exemplo),
    // porque isso é a pendência seguinte, "Ligar SessionViewModel de verdade..." (tasks.md).
    data class Configuration(val selection: NavigationSelection) : AppScreen
    data object Consent : AppScreen
    data object ImportContent : AppScreen
    data object Game : AppScreen
    data object Result : AppScreen
}

// Visível (não privado) pra MotorAppTest.kt montar o mesmo caminho de arquivo sem duplicar o
// nome, separado da função abaixo porque o teste não tem um Context de produção pra passar por
// ela inteira.
internal const val PAUSED_SESSION_FILE_NAME = "sessao-pausada.json"

private fun pausedSessionFile(context: Context): File =
    File(context.filesDir, PAUSED_SESSION_FILE_NAME)

@Composable
fun MotorApp() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var current by remember {
        val paused = loadSessionState(pausedSessionFile(context))
        mutableStateOf<AppScreen>(
            if (paused != null) AppScreen.Paused(paused.expectedEventName) else AppScreen.Navigation,
        )
    }
    var gameUiState by remember { mutableStateOf(conteudoInicialDeResumoDeJogo()) }
    val configs = conteudoInicialDeConfiguracoesDeEvento()
    // decisions/0030: quais instâncias/temas estão abertos agora no acordeão de navegação --
    // evento nunca expande (é sempre o nível-folha, navigationListing nunca marca expandable).
    var navigationExpansion by remember { mutableStateOf(NavigationExpansionState()) }
    // Campo "Tempo de ociosidade" (EI-NAV-05) começa vazio -- EI-CFG-01 diz que esse número é
    // sempre escolhido por quem configura a sessão, nunca pelo motor.
    var idleThresholdText by remember { mutableStateOf("") }
    // decisions/0045: null enquanto ninguém marcou "lembrar minha escolha" ainda.
    val rememberedConsent by consentChoiceFlow(context).collectAsState(initial = null)
    var importResult by remember { mutableStateOf<ImportScreenResult?>(null) }
    val importDocumentLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            importResult = importPickedContentPackage(context, uri)
        }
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
            // decisions/0046: relistar a cada composição, nunca guardar cópia à parte -- o custo
            // de reler é desprezível perto do risco de duas representações divergentes do mesmo
            // pacote (mesmo raciocínio já usado lá pra listStoredContentInstances em si).
            val listing = navigationListing(listStoredContentInstances(contentPackagesDirectory(context)), navigationExpansion)
            NavigationScreen(
                searchText = "",
                onSearchTextChanged = {},
                entries = listing.entries,
                onEntryClicked = { entry ->
                    val selection = listing.eventSelections[entry.id]
                    when {
                        selection != null -> current = AppScreen.Configuration(selection)
                        entry.isInstanceEntry -> navigationExpansion = navigationExpansion.toggleInstance(entry.id)
                        entry.isThemeEntry -> navigationExpansion = navigationExpansion.toggleTheme(entry.id)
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
        is AppScreen.Configuration -> SessionConfigurationScreen(
            isTabletLayout = currentWindowAdaptiveInfo().windowSizeClass
                .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND),
            startingPositionOptions = conteudoInicialDePosicoesDeInicio(),
            selectedStartingPosition = conteudoInicialDePosicoesDeInicio().firstOrNull() ?: 1,
            onStartingPositionSelected = {},
            eventConfigs = configs,
            selectedEventName = configs.firstOrNull()?.eventName,
            onEventSelected = {},
            onSkipAvailableChanged = { _, _ -> },
            onHintThresholdChanged = { _, _ -> },
            onStudyThresholdChanged = { _, _ -> },
            idleThresholdText = idleThresholdText,
            onIdleThresholdChanged = { idleThresholdText = it },
            onStartSessionRequested = {
                // decisions/0045: sem escolha lembrada, passa por Consentimento antes do jogo;
                // com escolha lembrada, vai direto -- EI-REG-03 (pedir no momento de registrar
                // dado de identificação) já foi atendido numa sessão anterior.
                if (rememberedConsent == null) {
                    current = AppScreen.Consent
                } else {
                    gameUiState = conteudoInicialDeResumoDeJogo()
                    current = AppScreen.Game
                }
            },
            rememberedConsentGiven = rememberedConsent?.given,
            onConsentReminderClicked = { current = AppScreen.Consent },
        )
        AppScreen.Consent -> ConsentScreen(
            consentText = conteudoInicialDeTextoDeConsentimento(),
            // EI-REG-03: "Continuar" nunca trava a sessão -- sem "Li e concordo" (given = false),
            // a sessão segue normalmente, só sem dado de identificação (findings.md, 2026-09-07).
            onContinueRequested = { given, rememberChoice ->
                coroutineScope.launch {
                    saveConsentChoice(
                        context,
                        if (rememberChoice) RememberedConsent(given = given) else null,
                    )
                }
                gameUiState = conteudoInicialDeResumoDeJogo()
                current = AppScreen.Game
            },
        )
        AppScreen.Game -> SessionGameScreen(
            uiState = gameUiState,
            onScreenAcknowledged = {},
            onSkipRequested = {},
            onContinueRequested = { current = AppScreen.Result },
            onExitRequested = { gameUiState = gameUiState.copy(exitConfirmationRequested = true) },
            onExitCancelled = { gameUiState = gameUiState.copy(exitConfirmationRequested = false) },
            onExitConfirmed = { current = AppScreen.Result },
            onPauseRequested = { current = AppScreen.Paused(configs.firstOrNull()?.eventName ?: "") },
        )
        AppScreen.Result -> ResultScreen(
            errorCount = 0,
            skipCount = 0,
            pauseCount = 0,
            onExportCsv = {},
            onExportPdf = {},
            onShare = {},
            onBackToNavigation = { current = AppScreen.Navigation },
        )
    }
}
