package org.nexo.motor.app.ui

/**
 * Fonte de conteúdo pra `MotorApp.kt` (`src/main/`) numa build de produção — decisions/0042.
 * Sempre vazia/neutra: o caminho de retomada de sessão pausada (findings.md, 2026-12-14) e o
 * texto de Consentimento (tasks.md) ainda dependem de conteúdo fixo -- toda sessão nova de
 * verdade usa `SessionViewModel` real, montado a partir da seleção da Navegação, que não passa
 * por aqui. Par exato de `src/debug/ConteudoInicial.kt`, que preenche as mesmas duas funções com
 * conteúdo de exemplo pra teste visual.
 */

internal fun conteudoInicialDeEstadoDeJogo(): SessionUiState = SessionUiState(
    screen = SessionScreen.AwaitingAttempt(connectionState = null),
)

internal fun conteudoInicialDeTextoDeConsentimento(): String = ""
