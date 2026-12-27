package org.nexo.motor.app.ui

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick

// Passos da tela de Resultado usados por mais de um arquivo de teste (ResultScreenTest.kt,
// MotorAppTest.kt), num lugar só.

// O primeiro formato da janela já vem marcado (decisions/0054, Nota de acompanhamento) --
// Confirmar direto exporta nele.
internal fun SemanticsNodeInteractionsProvider.exportarNoFormatoPreMarcado() {
    onNodeWithTag(EXPORT_BUTTON_TAG).performClick()
    onNodeWithTag(CONFIRM_EXPORT_BUTTON_TAG).performClick()
}

// "Voltar à navegação" sem ter exportado nem compartilhado abre o aviso (decisions/0054, ponto 4);
// "Sair sem exportar" confirma a saída.
internal fun SemanticsNodeInteractionsProvider.sairSemExportar() {
    onNodeWithTag(BACK_TO_NAVIGATION_BUTTON_TAG).performClick()
    onNodeWithTag(EXIT_WITHOUT_EXPORTING_BUTTON_TAG).performClick()
}
