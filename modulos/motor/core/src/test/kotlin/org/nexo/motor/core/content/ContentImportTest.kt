package org.nexo.motor.core.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.nexo.motor.core.hierarchy.HierarchyViolation
import org.nexo.motor.core.hierarchy.Ordering

class ContentImportTest {

    @Test
    fun `importContentPackage devolve instancia valida quando o manifesto bate com o contrato`() {
        val result = importContentPackage(testManifest(listOf(testTheme("Tema A"))))

        assertTrue(result.violations.isEmpty())
        val instance = result.instance!!
        assertEquals("Instancia", instance.name)
        assertEquals("P6M", instance.retentionPeriod)
        assertEquals("Acompanhar o progresso e gerar o relatório individual", instance.collectionPurpose)
        assertEquals(1, instance.themes.size)
        assertEquals("Tema A", instance.themes.first().name)
        assertEquals(Ordering.Standalone, instance.themes.first().ordering)
        assertEquals("01", instance.themes.first().events.first().frames.first().tagId)
        assertEquals("fragmento de resumo", instance.themes.first().events.first().frames.first().summaryFragment)
    }

    @Test
    fun `importContentPackage aceita eventos e temas com ordering ordered e posicao contigua`() {
        val eventos = listOf(
            testEvent("Evento 1", ordering = "ordered", position = 1),
            testEvent("Evento 2", ordering = "ordered", position = 2, frames = listOf(testFrame("02"))),
        )
        val result = importContentPackage(testManifest(listOf(testTheme("Tema A", ordering = "ordered", position = 1, events = eventos))))

        assertTrue(result.violations.isEmpty())
        assertEquals(Ordering.Ordered(1), result.instance!!.themes.first().ordering)
        assertEquals(
            listOf(Ordering.Ordered(1), Ordering.Ordered(2)),
            result.instance!!.themes.first().events.map { it.ordering },
        )
    }

    @Test
    fun `importContentPackage aceita eventos com posicao completa mesmo escritos fora de ordem no arquivo`() {
        val eventos = listOf(
            testEvent("Evento 1", ordering = "ordered", position = 1, frames = listOf(testFrame("01"))),
            testEvent("Evento 3", ordering = "ordered", position = 3, frames = listOf(testFrame("03"))),
            testEvent("Evento 2", ordering = "ordered", position = 2, frames = listOf(testFrame("02"))),
        )

        val result = importContentPackage(testManifest(listOf(testTheme("Tema A", events = eventos))))

        assertTrue(result.violations.isEmpty())
        assertEquals(3, result.instance!!.themes.first().events.size)
    }

    @Test
    fun `importContentPackage rejeita JSON invalido`() {
        val result = importContentPackage("{ nao e um json valido")

        assertNull(result.instance)
        assertTrue(result.violations.single() is ContentViolation.InvalidManifest)
    }

    @Test
    fun `importContentPackage rejeita schema_version incompativel`() {
        val result = importContentPackage(testManifest(listOf(testTheme("Tema A")), schemaVersion = "0.1.0"))

        assertNull(result.instance)
        val violation = result.violations.single() as ContentViolation.InvalidManifest
        assertTrue(violation.reason.contains("schema_version"))
    }

    @Test
    fun `importContentPackage rejeita schema_version 1_0_0, versao anterior sem summary_fragment obrigatorio`() {
        val result = importContentPackage(testManifest(listOf(testTheme("Tema A")), schemaVersion = "1.0.0"))

        assertNull(result.instance)
        val violation = result.violations.single() as ContentViolation.InvalidManifest
        assertTrue(violation.reason.contains("schema_version"))
    }

    @Test
    fun `importContentPackage rejeita instance ausente`() {
        val result = importContentPackage("""{"schema_version": "3.0.0"}""")

        assertNull(result.instance)
        val violation = result.violations.single() as ContentViolation.InvalidManifest
        assertTrue(violation.reason.contains("instance"))
    }

    @Test
    fun `importContentPackage rejeita retention_period fora do padrao ISO 8601`() {
        val json = """
            {
              "schema_version": "3.0.0",
              "instance": {
                "name": "Instancia",
                "retention_period": "6 meses",
                "collection_purpose": "Acompanhar o progresso e gerar o relatório individual",
                "themes": [${testTheme("Tema A")}]
              }
            }
        """.trimIndent()

        val result = importContentPackage(json)

        assertNull(result.instance)
        val violation = result.violations.single() as ContentViolation.InvalidManifest
        assertTrue(violation.reason.contains("retention_period"))
    }

    @Test
    fun `importContentPackage rejeita instance sem collection_purpose`() {
        val json = """
            {
              "schema_version": "3.0.0",
              "instance": {
                "name": "Instancia",
                "retention_period": "P6M",
                "themes": [${testTheme("Tema A")}]
              }
            }
        """.trimIndent()

        val result = importContentPackage(json)

        assertNull(result.instance)
        val violation = result.violations.single() as ContentViolation.InvalidManifest
        assertTrue(violation.reason.contains("collection_purpose"))
    }

    @Test
    fun `importContentPackage rejeita name que nao e string, mesmo com o mesmo texto`() {
        val json = """
            {
              "schema_version": "3.0.0",
              "instance": {
                "name": 123,
                "retention_period": "P6M",
                "collection_purpose": "Acompanhar o progresso e gerar o relatório individual",
                "themes": [${testTheme("Tema A")}]
              }
            }
        """.trimIndent()

        val result = importContentPackage(json)

        assertNull(result.instance)
        val violation = result.violations.single() as ContentViolation.InvalidManifest
        assertTrue(violation.reason.contains("name"))
    }

    @Test
    fun `importContentPackage recusa o pacote inteiro quando um tema vem invalido, mesmo com outro tema correto`() {
        val temaSemOrdering = """{"name": "Tema invalido", "events": [${testEvent("Evento 1")}]}"""

        val result = importContentPackage(testManifest(listOf(temaSemOrdering, testTheme("Tema valido"))))

        assertNull(result.instance)
        assertTrue(result.violations.any { it is ContentViolation.InvalidTheme && it.reason.contains("ordering") })
    }

    @Test
    fun `importContentPackage recusa o pacote inteiro quando um evento vem invalido, mesmo com outro evento correto no mesmo tema`() {
        val eventoSemZeroMark = """
            {"name": "Evento invalido", "ordering": "standalone", "hint_enabled": false, "frames": [${testFrame("01")}]}
        """.trimIndent()

        val result = importContentPackage(
            testManifest(listOf(testTheme("Tema A", events = listOf(eventoSemZeroMark, testEvent("Evento valido", frames = listOf(testFrame("02"))))))),
        )

        assertNull(result.instance)
        assertTrue(result.violations.any { it is ContentViolation.InvalidEvent && it.reason.contains("zero_mark") })
    }

    @Test
    fun `importContentPackage recusa o pacote inteiro quando um fotograma vem malformado, mesmo com outro fotograma correto no mesmo evento`() {
        val fotogramaSemImage = """{"tag_id": "01", "summary_fragment": "fragmento"}"""
        val eventoComFotogramaRuim = testEvent("Evento com fotograma ruim", frames = listOf(fotogramaSemImage, testFrame("02")))

        val result = importContentPackage(testManifest(listOf(testTheme("Tema A", events = listOf(eventoComFotogramaRuim)))))

        assertNull(result.instance)
        assertTrue(
            result.violations.any { it is ContentViolation.InvalidFrame && it.reason.contains("image") },
        )
    }

    @Test
    fun `importContentPackage rejeita fotograma sem summary_fragment`() {
        val fotogramaSemFragmento = testFrame("01", summaryFragment = null)
        val eventoComFotogramaSemFragmento = testEvent("Evento", frames = listOf(fotogramaSemFragmento))

        val result = importContentPackage(testManifest(listOf(testTheme("Tema A", events = listOf(eventoComFotogramaSemFragmento)))))

        assertNull(result.instance)
        assertTrue(
            result.violations.any { it is ContentViolation.InvalidFrame && it.reason.contains("summary_fragment") },
        )
    }

    @Test
    fun `importContentPackage exige position quando ordering e ordered`() {
        val eventoSemPosition = testEvent("Evento 1", ordering = "ordered")

        val result = importContentPackage(testManifest(listOf(testTheme("Tema A", events = listOf(eventoSemPosition)))))

        assertNull(result.instance)
        assertTrue(result.violations.any { it is ContentViolation.InvalidEvent && it.reason.contains("position") })
    }

    @Test
    fun `importContentPackage proibe position quando ordering e standalone`() {
        val eventoComPositionIndevida = testEvent("Evento 1", ordering = "standalone", position = 1)

        val result = importContentPackage(testManifest(listOf(testTheme("Tema A", events = listOf(eventoComPositionIndevida)))))

        assertNull(result.instance)
        assertTrue(result.violations.any { it is ContentViolation.InvalidEvent && it.reason.contains("position") })
    }

    @Test
    fun `importContentPackage exige hint_content quando hint_enabled e true`() {
        val eventoSemHintContent = testEvent("Evento 1", hintEnabled = true)

        val result = importContentPackage(testManifest(listOf(testTheme("Tema A", events = listOf(eventoSemHintContent)))))

        assertNull(result.instance)
        assertTrue(result.violations.any { it is ContentViolation.InvalidEvent && it.reason.contains("hint_content") })
    }

    @Test
    fun `importContentPackage proibe hint_content quando hint_enabled e false`() {
        val eventoComHintContentIndevido = testEvent("Evento 1", hintEnabled = false, hintContent = "dica")

        val result = importContentPackage(testManifest(listOf(testTheme("Tema A", events = listOf(eventoComHintContentIndevido)))))

        assertNull(result.instance)
        assertTrue(result.violations.any { it is ContentViolation.InvalidEvent && it.reason.contains("hint_content") })
    }

    @Test
    fun `importContentPackage rejeita tag_id fora do padrao hexadecimal`() {
        val eventoComTagIdInvalido = testEvent("Evento 1", frames = listOf(testFrame("nao-hex")))

        val result = importContentPackage(testManifest(listOf(testTheme("Tema A", events = listOf(eventoComTagIdInvalido)))))

        assertNull(result.instance)
        assertTrue(result.violations.any { it is ContentViolation.InvalidFrame && it.reason.contains("tag_id") })
    }

    @Test
    fun `importContentPackage recusa o pacote inteiro quando ha tag_id duplicado em todo o pacote`() {
        val eventoA = testEvent("Evento A", frames = listOf(testFrame("01")))
        val eventoB = testEvent("Evento B", frames = listOf(testFrame("01")))

        val result = importContentPackage(testManifest(listOf(testTheme("Tema A", events = listOf(eventoA, eventoB)))))

        assertNull(result.instance)
        assertTrue(result.violations.any { it is ContentViolation.DuplicateTagId && it.tagId == "01" })
    }

    @Test
    fun `importContentPackage recusa o pacote inteiro quando dois temas tem nome repetido, mesmo com conteudo correto em cada um`() {
        val temaA = testTheme("Tema repetido", events = listOf(testEvent("Evento 1", frames = listOf(testFrame("01")))))
        val temaB = testTheme("Tema repetido", events = listOf(testEvent("Evento 1", frames = listOf(testFrame("02")))))

        val result = importContentPackage(testManifest(listOf(temaA, temaB)))

        assertNull(result.instance)
        assertTrue(
            result.violations.any {
                it is ContentViolation.Hierarchy && it.violation is HierarchyViolation.DuplicateThemeName
            },
        )
    }

    @Test
    fun `importContentPackage recusa o pacote inteiro quando a posicao de eventos com ordem pula um numero, mesmo com todo o resto correto`() {
        val eventos = listOf(
            testEvent("Evento 1", ordering = "ordered", position = 1, frames = listOf(testFrame("01"))),
            testEvent("Evento 3", ordering = "ordered", position = 3, frames = listOf(testFrame("02"))),
            testEvent("Evento avulso", ordering = "standalone", frames = listOf(testFrame("03"))),
        )

        val result = importContentPackage(testManifest(listOf(testTheme("Tema A", events = eventos))))

        assertNull(result.instance)
        assertTrue(
            result.violations.any {
                it is ContentViolation.Hierarchy && it.violation is HierarchyViolation.NonContiguousEventPositions
            },
        )
    }

    @Test
    fun `importContentPackage acumula mais de uma violacao independente na mesma passada, varredura completa da decisao 3 da ADR 0013`() {
        val temaA = testTheme("Tema repetido", events = listOf(testEvent("Evento 1", frames = listOf(testFrame("01")))))
        val temaB = testTheme("Tema repetido", events = listOf(testEvent("Evento 2", frames = listOf(testFrame("01")))))

        val result = importContentPackage(testManifest(listOf(temaA, temaB)))

        assertNull(result.instance)
        assertTrue(
            result.violations.any {
                it is ContentViolation.Hierarchy && it.violation is HierarchyViolation.DuplicateThemeName
            },
        )
        assertTrue(result.violations.any { it is ContentViolation.DuplicateTagId && it.tagId == "01" })
    }
}
