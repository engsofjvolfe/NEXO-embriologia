package org.nexo.motor.app.ui

/**
 * Fonte de conteúdo pra `MotorApp.kt` (`src/main/`) numa build de produção — decisions/0042.
 * Sempre vazia/neutra: o caminho de retomada de sessão pausada (findings.md, 2026-12-14) ainda
 * depende de conteúdo fixo -- toda sessão nova de verdade usa `SessionViewModel` real, montado a
 * partir da seleção da Navegação, que não passa por aqui. Par exato de
 * `src/debug/ConteudoInicial.kt`, que preenche a mesma função com conteúdo de exemplo pra teste
 * visual.
 */

internal fun conteudoInicialDeEstadoDeJogo(): SessionUiState = SessionUiState(
    screen = SessionScreen.AwaitingAttempt(connectionState = null),
)
