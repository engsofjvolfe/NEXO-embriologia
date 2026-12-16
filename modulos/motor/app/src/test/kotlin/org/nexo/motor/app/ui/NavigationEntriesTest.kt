package org.nexo.motor.app.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NavigationEntriesTest {

    @Test
    fun `sem instancia guardada, a lista fica vazia`() {
        val listing = navigationListing(emptyList(), NavigationExpansionState())

        assertEquals(emptyList(), listing.entries)
        assertEquals(emptyMap(), listing.eventSelections)
    }

    @Test
    fun `instancia nao expandida mostra so a propria entrada, sem temas`() {
        val instancia = domainInstance("Embriologia", listOf(domainTheme("Fecundação", listOf(domainEvent("Zigoto")))))

        val listing = navigationListing(listOf(instancia), NavigationExpansionState())

        assertEquals(1, listing.entries.size)
        val entrada = listing.entries.single()
        assertEquals("Embriologia", entrada.label)
        assertEquals(0, entrada.depth)
        assertTrue(entrada.expandable)
        assertTrue(!entrada.expanded)
    }

    @Test
    fun `instancia expandida mostra seus temas, mas nao os eventos de um tema ainda fechado`() {
        val instancia = domainInstance(
            "Embriologia",
            listOf(domainTheme("Fecundação", listOf(domainEvent("Zigoto"), domainEvent("Clivagem")))),
        )

        val listing = navigationListing(
            listOf(instancia),
            NavigationExpansionState(expandedInstanceNames = setOf("Embriologia")),
        )

        val rotulos = listing.entries.map { it.label }
        assertEquals(listOf("Embriologia", "Fecundação"), rotulos)
        assertEquals(emptyMap(), listing.eventSelections)
    }

    @Test
    fun `instancia e tema expandidos mostram os eventos, cada um como folha nao expansivel`() {
        val instancia = domainInstance(
            "Embriologia",
            listOf(domainTheme("Fecundação", listOf(domainEvent("Zigoto"), domainEvent("Clivagem")))),
        )
        val tema = instancia.themes.single()
        val expansion = NavigationExpansionState(
            expandedInstanceNames = setOf(instancia.name),
            expandedThemeKeys = setOf(instancia.name + "\u0000" + tema.name),
        )

        val listing = navigationListing(listOf(instancia), expansion)

        val eventos = listing.entries.filter { it.depth == 2 }
        assertEquals(listOf("Zigoto", "Clivagem"), eventos.map { it.label })
        assertTrue(eventos.none { it.expandable })
    }

    @Test
    fun `evento folha resolve de volta pra instancia, tema e evento reais, sem ambiguidade entre instancias com mesmo nome de tema`() {
        val eventoA = domainEvent("Mitose")
        val eventoB = domainEvent("Mitose")
        val instanciaA = domainInstance("Biologia Celular", listOf(domainTheme("Divisão", listOf(eventoA))))
        val instanciaB = domainInstance("Biologia Vegetal", listOf(domainTheme("Divisão", listOf(eventoB))))
        val expansion = NavigationExpansionState(
            expandedInstanceNames = setOf(instanciaA.name, instanciaB.name),
            expandedThemeKeys = setOf(
                instanciaA.name + "\u0000Divisão",
                instanciaB.name + "\u0000Divisão",
            ),
        )

        val listing = navigationListing(listOf(instanciaA, instanciaB), expansion)

        assertEquals(2, listing.eventSelections.size)
        val selecoes = listing.eventSelections.values.toList()
        assertTrue(selecoes.any { it.instance == instanciaA && it.event === eventoA })
        assertTrue(selecoes.any { it.instance == instanciaB && it.event === eventoB })
    }

    @Test
    fun `instancia sem tema nenhum nao e expansivel`() {
        val instancia = domainInstance("Instância vazia", emptyList())

        val listing = navigationListing(listOf(instancia), NavigationExpansionState())

        assertTrue(!listing.entries.single().expandable)
    }

    @Test
    fun `tema sem evento nenhum nao e expansivel, mesmo com a instancia expandida`() {
        val instancia = domainInstance("Embriologia", listOf(domainTheme("Tema sem eventos", emptyList())))

        val listing = navigationListing(
            listOf(instancia),
            NavigationExpansionState(expandedInstanceNames = setOf("Embriologia")),
        )

        val tema = listing.entries.single { it.depth == 1 }
        assertTrue(!tema.expandable)
    }

    @Test
    fun `alternar duas vezes a mesma instancia volta ao estado original`() {
        val estadoInicial = NavigationExpansionState()

        val depoisDeAlternarDuasVezes = estadoInicial.toggleInstance("Embriologia").toggleInstance("Embriologia")

        assertEquals(estadoInicial, depoisDeAlternarDuasVezes)
    }
}
