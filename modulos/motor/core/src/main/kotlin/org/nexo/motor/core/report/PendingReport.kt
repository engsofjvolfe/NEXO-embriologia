package org.nexo.motor.core.report

import kotlinx.serialization.Serializable
import org.nexo.motor.core.session.SessionEvent
import org.nexo.motor.core.session.readJsonFile
import org.nexo.motor.core.session.writeJsonFile
import java.io.File

// O relatório de uma sessão é o registro dela (decisions/0056): a configuração usada e cada
// acontecimento, mais o nome da instância jogada, que nomeia os arquivos exportados. Os três
// números da tela de Resultado e o texto de cada formato saem sempre daqui -- nunca guardados à
// parte (EI-ERR-02). Mesmo tipo usado em memória e na cópia escondida em disco (decisions/0055).
@Serializable
data class PendingReport(
    val instanceName: String,
    val configuration: SessionConfiguration,
    val log: List<SessionEvent>,
)

// java.io.File, nunca uma API de armazenamento do Android -- o caminho de verdade é decidido por
// `app` (decisions/0055, decisão 2), mesma separação de core/session e core/content. Gravação e
// leitura pelo mesmo código JSON do estado da sessão pausada (core/session, decisions/0011).
fun savePendingReport(file: File, report: PendingReport) {
    writeJsonFile(file, PendingReport.serializer(), report)
}

fun loadPendingReport(file: File): PendingReport? = readJsonFile(file, PendingReport.serializer())

fun deletePendingReport(file: File) {
    file.delete()
}
