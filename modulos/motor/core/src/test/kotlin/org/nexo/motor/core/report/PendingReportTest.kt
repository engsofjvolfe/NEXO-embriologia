package org.nexo.motor.core.report

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.nexo.motor.core.session.SessionEvent
import kotlin.io.path.createTempFile
import kotlin.io.path.deleteIfExists
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PendingReportTest {

    private val arquivoTemporario = createTempFile(prefix = "relatorio-pendente-", suffix = ".json")

    @AfterTest
    fun limpar() {
        arquivoTemporario.deleteIfExists()
    }

    // Um evento com limiares preenchidos e outro sem (dica desabilitada, limiares nulos), e um
    // registro com variantes diferentes de SessionEvent -- prova que a configuração inteira e o
    // registro inteiro sobrevivem à gravação, não só o caso mais simples.
    private val relatorio = PendingReport(
        instanceName = "Instância A",
        configuration = SessionConfiguration(
            eventNames = listOf("Evento A", "Evento B"),
            startingPosition = 2,
            idleThresholdMillis = 30_000L,
            events = listOf(
                EventConfiguration(eventName = "Evento A", skipEnabled = true, hintThreshold = 3, studyThreshold = 5),
                EventConfiguration(eventName = "Evento B", skipEnabled = false, hintThreshold = null, studyThreshold = null),
            ),
        ),
        log = listOf(
            SessionEvent.AttemptRejected(eventName = "Evento A", position = 2, timestamp = 1000L),
            SessionEvent.AttemptAccepted(eventName = "Evento A", position = 2, timestamp = 1001L),
            SessionEvent.PositionSkipped(eventName = "Evento B", position = 1, timestamp = 1002L),
            SessionEvent.Paused(eventName = "Evento B", position = 2, timestamp = 1003L),
        ),
    )

    @Test
    fun `savePendingReport seguido de loadPendingReport devolve o mesmo registro, decisions0056`() {
        savePendingReport(arquivoTemporario.toFile(), relatorio)

        assertEquals(relatorio, loadPendingReport(arquivoTemporario.toFile()))
    }

    @Test
    fun `loadPendingReport devolve nulo quando nenhuma copia foi guardada`() {
        arquivoTemporario.deleteIfExists()

        assertNull(loadPendingReport(arquivoTemporario.toFile()))
    }

    @Test
    fun `deletePendingReport apaga a copia guardada, decisions0055 decisao 4`() {
        savePendingReport(arquivoTemporario.toFile(), relatorio)

        deletePendingReport(arquivoTemporario.toFile())

        assertNull(loadPendingReport(arquivoTemporario.toFile()))
    }

    // decisions/0055, decisão 5: uma cópia só por vez -- gravar a de uma sessão nova substitui a
    // anterior, nunca acumula.
    @Test
    fun `savePendingReport de uma sessao nova substitui a copia anterior, decisions0055 decisao 5`() {
        savePendingReport(arquivoTemporario.toFile(), relatorio)
        val outro = relatorio.copy(instanceName = "Instância B", log = emptyList())

        savePendingReport(arquivoTemporario.toFile(), outro)

        assertEquals(outro, loadPendingReport(arquivoTemporario.toFile()))
    }

    // DA-IMP-06: arquivo legível por qualquer ferramenta de JSON, nunca um formato próprio --
    // confere que o conteúdo é um objeto JSON válido e que o nome da instância aparece nele como
    // texto comum, sem depender do nome do campo nem do espaçamento da gravação.
    @Test
    fun `savePendingReport grava JSON legivel, DA-IMP-06`() {
        savePendingReport(arquivoTemporario.toFile(), relatorio)
        val conteudo = arquivoTemporario.toFile().readText()

        assertIs<JsonObject>(Json.parseToJsonElement(conteudo))
        assertTrue(conteudo.contains("\"${relatorio.instanceName}\""))
    }
}
