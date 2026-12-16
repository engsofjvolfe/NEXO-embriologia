package org.nexo.motor.app.ui

/**
 * Fonte de conteúdo pra `MotorApp.kt` (`src/main/`) numa build de produção — decisions/0042.
 * Sempre vazia/neutra: o aplicativo, hoje, não tem nenhum jeito real de carregar conteúdo
 * importado (pendência própria, já registrada). Par exato de `src/debug/ConteudoInicial.kt`, que
 * preenche as mesmas cinco funções com conteúdo de exemplo pra teste visual. A lista de
 * Navegação não entra mais aqui: vem sempre da hierarquia real já guardada (`navigationListing`,
 * `listStoredContentInstances`), vazia ou não, igual em qualquer tipo de build.
 */

internal fun conteudoInicialDeConfiguracoesDeEvento(): List<EventConfigUiState> = emptyList()

internal fun conteudoInicialDePosicoesDeInicio(): List<Int> = emptyList()

internal fun conteudoInicialDeEstadoDeJogo(): SessionUiState = SessionUiState(
    screen = SessionScreen.AwaitingAttempt(connectionState = null),
)

internal fun conteudoInicialDeResumoDeJogo(): SessionUiState = SessionUiState(
    screen = SessionScreen.EventSummary(synthesis = "", hasNextEvent = false),
)

internal fun conteudoInicialDeTextoDeConsentimento(): String = ""
