package org.nexo.motor.app.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import org.nexo.motor.core.content.ContentViolation
import org.nexo.motor.core.hierarchy.HierarchyViolation

// Formato "caminho: motivo", já estabelecido em ImportContentScreenTest.kt
// ("instance.themes[0]: nome repetido") antes desta função existir -- esta função é quem
// precisa produzir esse formato a partir do ContentViolation real devolvido por storeContentPackage.
class ContentViolationDisplayTest {

    @Test
    fun `InvalidManifest vira so o motivo, sem caminho (nao existe item pra apontar)`() {
        val violacao = ContentViolation.InvalidManifest("schema_version ausente ou incompatível")

        assertEquals("schema_version ausente ou incompatível", violacao.toDisplayText())
    }

    @Test
    fun `InvalidTheme vira caminho dois pontos motivo`() {
        val violacao = ContentViolation.InvalidTheme("instance.themes[0]", "nome ausente")

        assertEquals("instance.themes[0]: nome ausente", violacao.toDisplayText())
    }

    @Test
    fun `InvalidEvent vira caminho dois pontos motivo`() {
        val violacao = ContentViolation.InvalidEvent("instance.themes[0].events[1]", "marco zero ausente")

        assertEquals("instance.themes[0].events[1]: marco zero ausente", violacao.toDisplayText())
    }

    @Test
    fun `InvalidFrame vira caminho dois pontos motivo`() {
        val violacao = ContentViolation.InvalidFrame("instance.themes[0].events[0].frames[2]", "image ausente")

        assertEquals("instance.themes[0].events[0].frames[2]: image ausente", violacao.toDisplayText())
    }

    @Test
    fun `DuplicateTagId lista o identificador repetido e todos os caminhos onde ele aparece`() {
        val violacao = ContentViolation.DuplicateTagId(
            tagId = "01",
            framePaths = listOf("instance.themes[0].events[0].frames[0]", "instance.themes[0].events[1].frames[0]"),
        )

        assertEquals(
            "identificador \"01\" repetido em: instance.themes[0].events[0].frames[0], instance.themes[0].events[1].frames[0]",
            violacao.toDisplayText(),
        )
    }

    @Test
    fun `Hierarchy com tema repetido identifica a instancia e o nome do tema`() {
        val violacao = ContentViolation.Hierarchy(
            HierarchyViolation.DuplicateThemeName(instanceName = "Instancia", name = "Tema repetido"),
        )

        assertEquals("Instancia: tema \"Tema repetido\" repetido", violacao.toDisplayText())
    }

    @Test
    fun `Hierarchy com evento repetido identifica instancia, tema e nome do evento`() {
        val violacao = ContentViolation.Hierarchy(
            HierarchyViolation.DuplicateEventName(instanceName = "Instancia", themeName = "Tema A", name = "Evento repetido"),
        )

        assertEquals("Instancia.Tema A: evento \"Evento repetido\" repetido", violacao.toDisplayText())
    }

    @Test
    fun `Hierarchy com posicao de tema com buraco lista a instancia e as posicoes encontradas`() {
        val violacao = ContentViolation.Hierarchy(
            HierarchyViolation.NonContiguousThemePositions(instanceName = "Instancia", positions = listOf(1, 3)),
        )

        assertEquals("Instancia: posição de tema com buraco ou repetida ([1, 3])", violacao.toDisplayText())
    }

    @Test
    fun `Hierarchy com posicao de evento com buraco lista instancia, tema e as posicoes encontradas`() {
        val violacao = ContentViolation.Hierarchy(
            HierarchyViolation.NonContiguousEventPositions(instanceName = "Instancia", themeName = "Tema A", positions = listOf(1, 3)),
        )

        assertEquals("Instancia.Tema A: posição de evento com buraco ou repetida ([1, 3])", violacao.toDisplayText())
    }
}
