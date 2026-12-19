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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * DA-RET-14 (Resultado / relatório). Mostrada ao final de toda sessão, e continua acessível
 * depois, fora de sessão, sem login (EI-REG-06). Os três números vêm do registro já acumulado.
 * "Exportar" abre uma janela própria do aplicativo onde a pessoa escolhe o formato (CSV ou PDF) --
 * nenhum arquivo é escrito sem essa escolha confirmada (decisions/0054). "Compartilhar" continua
 * separado, sem janela. As duas ações chamam código já escrito e testado em core/report e
 * app/report -- este Composable só encaminha o toque, nunca decide o conteúdo do relatório.
 */
private enum class ExportFormat { CSV, PDF }

@Composable
fun ResultScreen(
    errorCount: Int,
    skipCount: Int,
    pauseCount: Int,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onShare: () -> Unit,
    onBackToNavigation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // decisions/0054: a janela some assim que a pessoa confirma ou cancela -- CSV já vem marcado
    // por padrão (Carbon Design System, padrão "Export": uma opção pré-selecionada quando existem
    // poucos formatos possíveis).
    var exportDialogVisible by remember { mutableStateOf(false) }
    var selectedFormat by remember { mutableStateOf(ExportFormat.CSV) }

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
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            ) {
                Text("Exportar")
            }
            OutlinedButton(onClick = onShare, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text("Compartilhar")
            }
        }
        Button(onClick = onBackToNavigation, modifier = Modifier.fillMaxWidth()) {
            Text("Voltar à navegação")
        }
    }

    if (exportDialogVisible) {
        AlertDialog(
            onDismissRequest = { exportDialogVisible = false },
            title = { Text("Exportar relatório") },
            text = {
                Column(modifier = Modifier.selectableGroup()) {
                    ExportFormatOption(
                        label = "CSV (planilha)",
                        selected = selectedFormat == ExportFormat.CSV,
                        onClick = { selectedFormat = ExportFormat.CSV },
                    )
                    ExportFormatOption(
                        label = "PDF (documento)",
                        selected = selectedFormat == ExportFormat.PDF,
                        onClick = { selectedFormat = ExportFormat.PDF },
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    exportDialogVisible = false
                    when (selectedFormat) {
                        ExportFormat.CSV -> onExportCsv()
                        ExportFormat.PDF -> onExportPdf()
                    }
                }) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { exportDialogVisible = false }) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun ExportFormatOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label)
    }
}
