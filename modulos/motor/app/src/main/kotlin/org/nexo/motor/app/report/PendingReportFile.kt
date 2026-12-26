package org.nexo.motor.app.report

import android.content.Context
import java.io.File

// decisions/0055, decisão 2: a cópia escondida do relatório mais recente mora na área privada do
// aplicativo (context.filesDir), nunca na pasta pública "Downloads" -- único lugar que conhece
// esse caminho; core/report só recebe o File pronto.
private const val PENDING_REPORT_FILE_NAME = "relatorio-pendente.json"

fun pendingReportFile(context: Context): File = File(context.filesDir, PENDING_REPORT_FILE_NAME)
