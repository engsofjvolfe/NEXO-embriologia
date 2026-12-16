package org.nexo.motor.app.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.nexo.motor.core.hierarchy.Ordering

/**
 * Prova `sessionScopeEventNames`/`initialEventConfigs`/`buildSessionConfiguration`/
 * `idleThresholdMillisFrom` (`app/ui/SessionConfigurationBuilder.kt`) -- EI-NAV-03, EI-SES-08,
 * EI-CFG-01, decisions/0049. `kotlin-test` puro, sem Robolectric: nenhum tipo usado aqui depende
 * de classe do Android. Objetos de conteúdo reaproveitados de `ContentDomainTestFixtures.kt`,
 * mesmo construtor já usado por `NavigationHierarchyTest.kt`/`SessionViewModelTest.kt`.
 */
class SessionConfigurationBuilderTest {

    // Evento e tema únicos: fromEvent/untilEvent coincidem por construção, então essa forma não
    // pegaria uma troca de maxByOrNull por firstOrNull, nem fromEvent por untilEvent (achado na
    // revisão independente) -- por isso o tema aqui carrega outros dois eventos ordenados, que
    // vazariam pro resultado se o corte por avulso estivesse quebrado.
    @Test
    fun `evento avulso limita a sessao a si mesmo, mesmo com outros eventos ordenados no mesmo tema -- EI-SES-08`() {
        val avulso = domainEvent(name = "Evento avulso", ordering = Ordering.Standalone)
        val outro1 = domainEvent(name = "Outro 1", ordering = Ordering.Ordered(1))
        val outro2 = domainEvent(name = "Outro 2", ordering = Ordering.Ordered(2))
        val tema = domainTheme(name = "Tema", ordering = Ordering.Standalone, events = listOf(avulso, outro1, outro2))
        val instancia = domainInstance(name = "Instância", themes = listOf(tema))
        val selecao = NavigationSelection(instancia, tema, avulso)

        assertEquals(listOf("Evento avulso"), sessionScopeEventNames(selecao))
    }

    @Test
    fun `evento ordenado estende ate o fim do grupo contiguo do mesmo tema -- EI-NAV-03`() {
        val evento1 = domainEvent(name = "Evento 1", ordering = Ordering.Ordered(1))
        val evento2 = domainEvent(name = "Evento 2", ordering = Ordering.Ordered(2))
        val evento3 = domainEvent(name = "Evento 3", ordering = Ordering.Ordered(3))
        val tema = domainTheme(name = "Tema", ordering = Ordering.Standalone, events = listOf(evento1, evento2, evento3))
        val instancia = domainInstance(name = "Instância", themes = listOf(tema))
        val selecao = NavigationSelection(instancia, tema, evento2)

        assertEquals(listOf("Evento 2", "Evento 3"), sessionScopeEventNames(selecao))
    }

    @Test
    fun `evento ordenado estende por mais de um tema -- EI-SES-07`() {
        val eventoA1 = domainEvent(name = "A1", ordering = Ordering.Ordered(1))
        val temaA = domainTheme(name = "Tema A", ordering = Ordering.Ordered(1), events = listOf(eventoA1))
        val eventoB1 = domainEvent(name = "B1", ordering = Ordering.Ordered(1))
        val eventoB2 = domainEvent(name = "B2", ordering = Ordering.Ordered(2))
        val temaB = domainTheme(name = "Tema B", ordering = Ordering.Ordered(2), events = listOf(eventoB1, eventoB2))
        val instancia = domainInstance(name = "Instância", themes = listOf(temaA, temaB))
        val selecao = NavigationSelection(instancia, temaA, eventoA1)

        assertEquals(listOf("A1", "B1", "B2"), sessionScopeEventNames(selecao))
    }

    @Test
    fun `tema avulso nao atravessa pro proximo tema, mesmo com evento ordenado dentro dele -- EI-SES-08`() {
        val eventoA1 = domainEvent(name = "A1", ordering = Ordering.Ordered(1))
        val eventoA2 = domainEvent(name = "A2", ordering = Ordering.Ordered(2))
        val temaA = domainTheme(name = "Tema A", ordering = Ordering.Standalone, events = listOf(eventoA1, eventoA2))
        val eventoB1 = domainEvent(name = "B1", ordering = Ordering.Ordered(1))
        val temaB = domainTheme(name = "Tema B", ordering = Ordering.Ordered(1), events = listOf(eventoB1))
        val instancia = domainInstance(name = "Instância", themes = listOf(temaA, temaB))
        val selecao = NavigationSelection(instancia, temaA, eventoA1)

        assertEquals(listOf("A1", "A2"), sessionScopeEventNames(selecao))
    }

    @Test
    fun `configuracao inicial reflete hint_enabled do conteudo, sem nenhum valor escolhido pela pessoa -- EI-CFG-01`() {
        val eventoComDica = domainEvent(name = "Com dica", ordering = Ordering.Standalone, hintEnabled = true)
        val eventoSemDica = domainEvent(name = "Sem dica", ordering = Ordering.Standalone, hintEnabled = false)
        val tema = domainTheme(name = "Tema", events = listOf(eventoComDica, eventoSemDica))
        val instancia = domainInstance(name = "Instância", themes = listOf(tema))

        val configs = initialEventConfigs(instancia, listOf("Com dica", "Sem dica"))

        assertEquals(
            listOf(
                EventConfigUiState(
                    eventName = "Com dica",
                    hintEnabledInContent = true,
                    skipAvailable = false,
                    hintThresholdText = "",
                    studyThresholdText = "",
                ),
                EventConfigUiState(
                    eventName = "Sem dica",
                    hintEnabledInContent = false,
                    skipAvailable = false,
                    hintThresholdText = "",
                    studyThresholdText = "",
                ),
            ),
            configs,
        )
    }

    @Test
    fun `buildSessionConfiguration converte texto de limiar em branco para null, nunca um numero escondido -- EI-CFG-01`() {
        val configs = listOf(
            EventConfigUiState(
                eventName = "Evento 1",
                hintEnabledInContent = true,
                skipAvailable = true,
                hintThresholdText = "3",
                studyThresholdText = "",
            ),
        )

        val configuracao = buildSessionConfiguration(
            eventNames = listOf("Evento 1"),
            eventConfigs = configs,
            startingPosition = 2,
            idleThresholdMillis = 5_000L,
        )

        assertEquals(listOf("Evento 1"), configuracao.eventNames)
        assertEquals(2, configuracao.startingPosition)
        assertEquals(5_000L, configuracao.idleThresholdMillis)
        assertEquals(true, configuracao.events.single().skipEnabled)
        assertEquals(3, configuracao.events.single().hintThreshold)
        assertNull(configuracao.events.single().studyThreshold)
    }

    @Test
    fun `tempo de ociosidade digitado em segundos vira milissegundos -- decisions0049`() {
        assertEquals(5_000L, idleThresholdMillisFrom("5"))
    }

    @Test
    fun `tempo de ociosidade em branco ou invalido nunca ativa um numero escondido -- EI-CFG-01, decisions0049`() {
        assertEquals(Long.MAX_VALUE, idleThresholdMillisFrom(""))
        assertEquals(Long.MAX_VALUE, idleThresholdMillisFrom("abc"))
    }
}
