package org.nexo.motor.app.ui

/**
 * Fonte de conteúdo pra `MotorApp.kt` (`src/main/`) numa build de depuração — decisions/0042.
 * Existe só pra permitir testar visualmente o caminho de retomada de sessão pausada (ainda sem
 * reconstrução real do `SessionViewModel` -- findings.md, 2026-12-14) e o texto de Consentimento
 * (ainda de exemplo -- tasks.md), os dois únicos pontos do motor que ainda dependem de conteúdo
 * fixo. Toda sessão nova de verdade usa `SessionViewModel` real, montado a partir da seleção da
 * Navegação (decisions/0048, `SessionConfigurationBuilder.kt`) -- não depende mais destas funções.
 * `src/main/` nunca declara estas duas funções — só chama, cada tipo de build fornecendo a
 * própria versão (ver `src/release/` pro par vazio).
 */

internal fun conteudoInicialDeEstadoDeJogo(): SessionUiState = SessionUiState(
    screen = SessionScreen.AwaitingAttempt(connectionState = null),
)

internal fun conteudoInicialDeTextoDeConsentimento(): String =
    "Texto de consentimento de exemplo, só pra teste visual -- o texto legal exato fica fora do " +
        "escopo da cascata do motor (Projeto Arquitetônico, §2.2)."
