package org.nexo.motor.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.nexo.motor.core.report.ReportFormat

const val EXPORT_BUTTON_TAG = "export-button"
const val SHARE_BUTTON_TAG = "share-button"
const val BACK_TO_NAVIGATION_BUTTON_TAG = "back-to-navigation-button"
const val EXIT_WITHOUT_EXPORTING_BUTTON_TAG = "exit-without-exporting-button"
const val EXPORT_FROM_WARNING_BUTTON_TAG = "export-from-warning-button"
const val CONFIRM_EXPORT_BUTTON_TAG = "confirm-export-button"

// Mesmo texto mostrado por ExitWithoutExportingWarningDialog, abaixo -- constante única, nunca
// copiada à mão no teste de tela, mesmo motivo das tags acima.
const val EXIT_WITHOUT_EXPORTING_WARNING_TEXT =
    "Você ainda não exportou nem compartilhou o relatório desta sessão."

/**
 * DA-RET-14 (Resultado / relatório). Mostrada ao final de toda sessão, e continua acessível
 * depois, fora de sessão, sem login (EI-REG-06). Os três números vêm do registro já acumulado;
 * "Exportar" e "Compartilhar" chamam código já escrito e testado em core/report e app/report --
 * este Composable só encaminha o toque, nunca decide o conteúdo do relatório nem escreve nada
 * sozinho. Mecanismo completo (janela de formato vinda de dado, aviso de saída sem exportar):
 * decisions/0054. Confirmar "Sair sem exportar" no aviso chama `onExitWithoutExportingConfirmed`
 * antes de `onBackToNavigation` -- quem chama decide o que essa confirmação apaga (decisions/0055,
 * decisão 4b).
 */
@Composable
fun ResultScreen(
    errorCount: Int,
    skipCount: Int,
    pauseCount: Int,
    onExportFormatSelected: (ReportFormat) -> Unit,
    onShare: () -> Unit,
    onExitWithoutExportingConfirmed: () -> Unit,
    onBackToNavigation: () -> Unit,
    availableFormats: List<ReportFormat> = ReportFormat.entries,
    modifier: Modifier = Modifier,
) {
    var exportDialogVisible by remember { mutableStateOf(false) }
    var exitWithoutExportingWarningVisible by remember { mutableStateOf(false) }
    // decisions/0054, ponto 4 e Consequências: exportar e compartilhar contam igual, pra decidir
    // se o aviso de saída aparece -- as duas são ações deliberadas da pessoa sobre o relatório
    // daquela sessão, nunca duas contagens separadas que precisariam ser somadas.
    var hasExportedOrShared by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Text("Erros: $errorCount")
                Text("Pulos: $skipCount")
                Text("Pausas: $pauseCount")
            }
            OutlinedButton(
                onClick = { exportDialogVisible = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .testTag(EXPORT_BUTTON_TAG),
            ) {
                Text("Exportar")
            }
            OutlinedButton(
                onClick = {
                    onShare()
                    hasExportedOrShared = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .testTag(SHARE_BUTTON_TAG),
            ) {
                Text("Compartilhar")
            }
        }
        Button(
            onClick = {
                if (hasExportedOrShared) {
                    onBackToNavigation()
                } else {
                    exitWithoutExportingWarningVisible = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(BACK_TO_NAVIGATION_BUTTON_TAG),
        ) {
            Text("Voltar à navegação")
        }
    }

    if (exportDialogVisible) {
        ExportFormatDialog(
            availableFormats = availableFormats,
            onFormatSelected = { format ->
                onExportFormatSelected(format)
                hasExportedOrShared = true
                exportDialogVisible = false
            },
            onDismissRequest = { exportDialogVisible = false },
        )
    }

    if (exitWithoutExportingWarningVisible) {
        ExitWithoutExportingWarningDialog(
            onExportRequested = {
                exitWithoutExportingWarningVisible = false
                exportDialogVisible = true
            },
            onExitWithoutExportingConfirmed = {
                exitWithoutExportingWarningVisible = false
                onExitWithoutExportingConfirmed()
                onBackToNavigation()
            },
            onDismissRequest = { exitWithoutExportingWarningVisible = false },
        )
    }
}

// decisions/0054, ponto 2: a lista de formatos vem de dado (availableFormats), nunca escrita à
// mão dentro desta janela -- acrescentar um formato novo significa acrescentar um item na lista
// recebida, não reescrever este Composable. Seleção por botão de marcar, com o primeiro formato
// já vindo marcado (padrão Carbon Design System pra "Export": uma opção pré-selecionada quando
// existem poucas alternativas) e confirmação explícita -- evita escrever o arquivo por um toque
// sem querer num item da lista.
@Composable
private fun ExportFormatDialog(
    availableFormats: List<ReportFormat>,
    onFormatSelected: (ReportFormat) -> Unit,
    onDismissRequest: () -> Unit,
) {
    var selectedFormat by remember(availableFormats) { mutableStateOf(availableFormats.first()) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = { onFormatSelected(selectedFormat) },
                modifier = Modifier.testTag(CONFIRM_EXPORT_BUTTON_TAG),
            ) { Text("Confirmar") }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) { Text("Cancelar") }
        },
        title = { Text("Exportar relatório") },
        text = {
            Column(modifier = Modifier.selectableGroup()) {
                availableFormats.forEach { format ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = format == selectedFormat,
                                onClick = { selectedFormat = format },
                                role = Role.RadioButton,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = format == selectedFormat, onClick = null)
                        Text(format.label)
                    }
                }
            }
        },
    )
}

// decisions/0054, ponto 4: avisa, nunca trava -- "Exportar" em destaque, "Sair sem exportar"
// secundário e discreto; fechar a janela sem escolher nenhum dos dois (botão de voltar do
// aparelho, toque fora) só cancela o aviso, sem sair nem exportar nada.
@Composable
private fun ExitWithoutExportingWarningDialog(
    onExportRequested: () -> Unit,
    onExitWithoutExportingConfirmed: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(
                onClick = onExportRequested,
                modifier = Modifier.testTag(EXPORT_FROM_WARNING_BUTTON_TAG),
            ) { Text("Exportar") }
        },
        dismissButton = {
            TextButton(
                onClick = onExitWithoutExportingConfirmed,
                modifier = Modifier.testTag(EXIT_WITHOUT_EXPORTING_BUTTON_TAG),
            ) { Text("Sair sem exportar") }
        },
        text = { Text(EXIT_WITHOUT_EXPORTING_WARNING_TEXT) },
    )
}
