package org.nexo.motor.app.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.nexo.motor.core.content.ContentEvent
import org.nexo.motor.core.content.ContentInstance
import org.nexo.motor.core.content.ContentTheme
import org.nexo.motor.core.hierarchy.Ordering

/**
 * Prova `navigationEntriesFrom` e `navigationSelectionFor` (DA-NAV-01, decisions/0030,
 * decisions/0034, decisions/0048) -- nenhum tipo usado aqui depende de classe do Android, mesma
 * ferramenta de `SessionViewModelTest.kt`: `kotlin-test`, sem Robolectric. Nenhuma asserção fixa o
 * formato interno de `id` (separador, prefixo) -- só a função sabe disso; os testes de "recolher" e
 * de "resolver seleção" descobrem o id de verdade chamando `navigationEntriesFrom` uma vez e
 * reaproveitando o id que ela mesma devolveu, nunca adivinhando o formato. Nomes de
 * instância/tema/evento sempre genéricos ("Instância A", "Tema A", "Evento 1") -- mesmo padrão de
 * `ConteudoInicial.kt` (decisions/0042): o motor nunca conhece nenhum assunto específico
 * (RNF-MOD-01), nem dentro do próprio código de teste.
 */
class NavigationHierarchyTest {

    // Campos de ContentEvent sem relação nenhuma com navegação (zeroMarkImage, hintEnabled,
    // hintContent, frames) recebem valor mínimo -- `navigationEntriesFrom` nunca os lê, só nome e
    // posição na hierarquia (themes/events). `ordering`/`position` também são irrelevantes aqui:
    // servem pro recorte contíguo de sessão (core/session), não pra ordem de exibição na Navegação
    // (DA-NAV-01, sempre alfabética) -- por isso o teste de ordenação usa posições deliberadamente
    // contrárias à ordem alfabética, pra provar que uma não influencia a outra.
    private fun event(name: String, position: Int = 1) =
        domainEvent(name = name, ordering = Ordering.Ordered(position), zeroMarkImage = "z.png")

    private fun theme(name: String, position: Int = 1, events: List<ContentEvent>) =
        domainTheme(name = name, ordering = Ordering.Ordered(position), events = events)

    private fun instance(name: String, themes: List<ContentTheme>) =
        domainInstance(name = name, themes = themes, retentionPeriod = "P1Y", collectionPurpose = "teste")

    @Test
    fun `lista vazia de instancias produz lista vazia`() {
        assertEquals(emptyList(), navigationEntriesFrom(emptyList(), collapsedEntryIds = emptySet()))
    }

    @Test
    fun `instancia com um tema e um evento aparece totalmente expandida quando nada esta recolhido`() {
        val nexo = instance("Instância A", listOf(theme("Tema A", events = listOf(event("Evento 1")))))

        val entries = navigationEntriesFrom(listOf(nexo), collapsedEntryIds = emptySet())

        assertEquals(
            listOf(
                Triple("Instância A", 0, true to true),
                Triple("Tema A", 1, true to true),
                Triple("Evento 1", 2, false to false),
            ),
            entries.map { Triple(it.label, it.depth, it.expandable to it.expanded) },
        )
    }

    @Test
    fun `recolher a instancia esconde tema e evento, mas a propria instancia continua visivel e recolhida`() {
        val nexo = instance("Instância A", listOf(theme("Tema A", events = listOf(event("Evento 1")))))
        val instanciaId = navigationEntriesFrom(listOf(nexo), collapsedEntryIds = emptySet()).first().id

        val entries = navigationEntriesFrom(listOf(nexo), collapsedEntryIds = setOf(instanciaId))

        assertEquals(listOf(Triple("Instância A", 0, true to false)), entries.map { Triple(it.label, it.depth, it.expandable to it.expanded) })
    }

    @Test
    fun `recolher um tema esconde so os eventos dele, nunca afeta um tema irmao`() {
        val nexo = instance(
            "Instância A",
            listOf(
                theme("Tema A", events = listOf(event("Evento 1"))),
                theme("Tema B", events = listOf(event("Evento 2"))),
            ),
        )
        val temaAId = navigationEntriesFrom(listOf(nexo), collapsedEntryIds = emptySet())
            .first { it.label == "Tema A" }.id

        val entries = navigationEntriesFrom(listOf(nexo), collapsedEntryIds = setOf(temaAId))

        assertEquals(
            listOf(
                Triple("Instância A", 0, true to true),
                Triple("Tema A", 1, true to false),
                Triple("Tema B", 1, true to true),
                Triple("Evento 2", 2, false to false),
            ),
            entries.map { Triple(it.label, it.depth, it.expandable to it.expanded) },
        )
    }

    @Test
    fun `ordem de exibicao e sempre alfabetica pelo nome, mesmo contra a posicao declarada em Ordering`() {
        val nexo = instance(
            "Instância A",
            listOf(
                // "Tema B" tem position 1 (viria primeiro se a ordem seguisse Ordering); "Tema A"
                // tem position 2. DA-NAV-01 exige alfabética -- "Tema A" antes de "Tema B".
                theme("Tema B", position = 1, events = listOf(event("Evento 1", position = 1))),
                theme("Tema A", position = 2, events = listOf(event("Evento 2", position = 1))),
            ),
        )

        val entries = navigationEntriesFrom(listOf(nexo), collapsedEntryIds = emptySet())

        // filtra por profundidade (instância e tema), não pelas três primeiras linhas cruas -- com
        // tudo expandido por padrão, o evento-filho de "Tema A" entra encaixado logo depois dele,
        // antes de "Tema B" aparecer na lista achatada.
        assertEquals(listOf("Instância A", "Tema A", "Tema B"), entries.filter { it.depth <= 1 }.map { it.label })
    }

    @Test
    fun `ordem de exibicao dos eventos de um tema tambem e alfabetica, nunca pela posicao declarada`() {
        val nexo = instance(
            "Instância A",
            // Mesma lógica do teste de tema acima, um nível abaixo: "Evento B" tem position 1
            // (viria primeiro se a ordem seguisse Ordering), "Evento A" tem position 2. Instância
            // não entra nesse teste porque ContentInstance não tem campo de posição nenhum pra
            // contradizer -- só tema e evento têm Ordering.
            listOf(theme("Tema A", events = listOf(event("Evento B", position = 1), event("Evento A", position = 2)))),
        )

        val entries = navigationEntriesFrom(listOf(nexo), collapsedEntryIds = emptySet())

        assertEquals(listOf("Instância A", "Tema A", "Evento A", "Evento B"), entries.map { it.label })
    }

    @Test
    fun `evento nunca e expansivel, mesmo que o id dele esteja no conjunto de recolhidos`() {
        val nexo = instance("Instância A", listOf(theme("Tema A", events = listOf(event("Evento 1")))))
        val eventoId = navigationEntriesFrom(listOf(nexo), collapsedEntryIds = emptySet()).last().id

        val entries = navigationEntriesFrom(listOf(nexo), collapsedEntryIds = setOf(eventoId))

        val evento = entries.single { it.depth == 2 }
        assertEquals(false, evento.expandable)
        assertEquals(false, evento.expanded)
    }

    @Test
    fun `temas de mesmo nome em instancias diferentes recebem identificadores diferentes e estaveis`() {
        val instancias = listOf(
            instance("Instância A", listOf(theme("Tema A", events = listOf(event("Evento 1"))))),
            instance("Instância B", listOf(theme("Tema A", events = listOf(event("Evento 2"))))),
        )

        val primeiraChamada = navigationEntriesFrom(instancias, collapsedEntryIds = emptySet())
        val segundaChamada = navigationEntriesFrom(instancias, collapsedEntryIds = emptySet())
        val idsDosTemas = primeiraChamada.filter { it.depth == 1 }.map { it.id }

        assertEquals(2, idsDosTemas.size)
        assertNotEquals(idsDosTemas[0], idsDosTemas[1])
        // estável entre chamadas com a mesma entrada -- necessário pra servir de `key` numa
        // LazyColumn (decisions/0034) sem perder identidade a cada recomposição.
        assertTrue(primeiraChamada.map { it.id } == segundaChamada.map { it.id })
    }

    @Test
    fun `navigationSelectionFor resolve o id de um evento de volta pra instancia, tema e evento reais`() {
        val evento1 = event("Evento 1")
        val nexo = instance("Instância A", listOf(theme("Tema A", events = listOf(evento1))))
        val eventoId = navigationEntriesFrom(listOf(nexo), collapsedEntryIds = emptySet()).last().id

        val selecao = navigationSelectionFor(listOf(nexo), eventoId)

        assertEquals(nexo, selecao?.instance)
        assertEquals(nexo.themes.single(), selecao?.theme)
        assertEquals(evento1, selecao?.event)
    }

    @Test
    fun `navigationSelectionFor devolve null pra id de instancia ou de tema, nunca resolve um nivel errado`() {
        val nexo = instance("Instância A", listOf(theme("Tema A", events = listOf(event("Evento 1")))))
        val entradas = navigationEntriesFrom(listOf(nexo), collapsedEntryIds = emptySet())
        val instanciaId = entradas.first { it.depth == 0 }.id
        val temaId = entradas.first { it.depth == 1 }.id

        assertNull(navigationSelectionFor(listOf(nexo), instanciaId))
        assertNull(navigationSelectionFor(listOf(nexo), temaId))
    }

    @Test
    fun `navigationSelectionFor devolve null pra um id que nao corresponde a nenhum evento guardado`() {
        val nexo = instance("Instância A", listOf(theme("Tema A", events = listOf(event("Evento 1")))))

        assertNull(navigationSelectionFor(listOf(nexo), "id-que-nunca-existiu"))
        assertNull(navigationSelectionFor(emptyList(), "qualquer-id"))
    }

    @Test
    fun `navigationSelectionFor nao confunde eventos de temas homonimos em instancias diferentes`() {
        val evento1 = event("Evento 1")
        val evento2 = event("Evento 1")
        val instanciaA = instance("Instância A", listOf(theme("Tema A", events = listOf(evento1))))
        val instanciaB = instance("Instância B", listOf(theme("Tema A", events = listOf(evento2))))
        val instancias = listOf(instanciaA, instanciaB)
        val entradas = navigationEntriesFrom(instancias, collapsedEntryIds = emptySet())
        val idDoEventoDeA = entradas.first { it.depth == 2 && it.id.startsWith("Instância A") }.id
        val idDoEventoDeB = entradas.first { it.depth == 2 && it.id.startsWith("Instância B") }.id

        val selecaoA = navigationSelectionFor(instancias, idDoEventoDeA)
        val selecaoB = navigationSelectionFor(instancias, idDoEventoDeB)

        assertEquals(instanciaA, selecaoA?.instance)
        assertTrue(selecaoA?.event === evento1)
        assertEquals(instanciaB, selecaoB?.instance)
        assertTrue(selecaoB?.event === evento2)
    }
}
