package org.nexo.motor.app.ui

import org.nexo.motor.core.content.ContentInstance
import org.nexo.motor.core.content.eventNamed
import org.nexo.motor.core.hierarchy.Ordering
import org.nexo.motor.core.report.EventConfiguration
import org.nexo.motor.core.report.SessionConfiguration
import org.nexo.motor.core.session.sessionEventNames

// Último item "com ordem" de um grupo (maior posição), ou `fallback` se o grupo não tiver nenhum
// item "com ordem" -- mesmo cálculo de 3 passos (filtrar avulso, pegar o de maior posição, cair
// pro valor de entrada se a lista ficar vazia) usado tanto no nível de tema quanto no de evento
// dentro de `sessionScopeEventNames`, nunca duplicado entre os dois.
private fun <T> lastOrderedOrFallback(items: List<T>, ordering: (T) -> Ordering, fallback: T): T =
    items.filter { ordering(it) !is Ordering.Standalone }
        .maxByOrNull { (ordering(it) as Ordering.Ordered).position }
        ?: fallback

/**
 * A partir de uma seleção real da Navegação (decisions/0048), resolve o alcance de eventos da
 * sessão: EI-NAV-03 já decide que o motor "oferece montar uma sessão que siga a partir dali,
 * cobrindo o restante do grupo contíguo" -- nunca pergunta até onde parar. `sessionEventNames`
 * (core/session) já garante, sozinha, que um item avulso (tema ou evento) fica limitado a si
 * mesmo (EI-SES-08); esta função só calcula o "até onde vai o grupo contíguo" (o último tema e o
 * último evento, por posição) que `sessionEventNames` precisa como `untilTheme`/`untilEvent`.
 */
internal fun sessionScopeEventNames(selection: NavigationSelection): List<String> {
    val untilTheme = lastOrderedOrFallback(selection.instance.themes, { it.ordering }, selection.theme)
    val untilEvent = lastOrderedOrFallback(untilTheme.events, { it.ordering }, selection.event)
    return sessionEventNames(
        themes = selection.instance.themes,
        themeOrdering = { it.ordering },
        eventsOf = { it.events },
        eventOrdering = { it.ordering },
        eventName = { it.name },
        fromTheme = selection.theme,
        fromEvent = selection.event,
        untilTheme = untilTheme,
        untilEvent = untilEvent,
    )
}

/**
 * Configuração inicial de cada evento do alcance, antes de a pessoa escolher nada -- só o que já
 * vem do próprio conteúdo (`hintEnabledInContent`, EI-DIC-02) entra com valor real; os demais
 * (`skipAvailable`, limiares) começam desligados/vazios, nunca um número escondido (EI-CFG-01: o
 * motor nunca impõe valor de configuração de sessão).
 */
internal fun initialEventConfigs(instance: ContentInstance, eventNames: List<String>): List<EventConfigUiState> =
    eventNames.map { name ->
        val event = instance.eventNamed(name)
        EventConfigUiState(
            eventName = name,
            hintEnabledInContent = event.hintEnabled,
            skipAvailable = false,
            hintThresholdText = "",
            studyThresholdText = "",
        )
    }

internal fun buildSessionConfiguration(
    eventNames: List<String>,
    eventConfigs: List<EventConfigUiState>,
    startingPosition: Int,
    idleThresholdMillis: Long,
): SessionConfiguration = SessionConfiguration(
    eventNames = eventNames,
    startingPosition = startingPosition,
    idleThresholdMillis = idleThresholdMillis,
    events = eventConfigs.map { config ->
        EventConfiguration(
            eventName = config.eventName,
            skipEnabled = config.skipAvailable,
            hintThreshold = config.hintThresholdText.toIntOrNull(),
            studyThreshold = config.studyThresholdText.toIntOrNull(),
        )
    },
)

/**
 * Texto digitado em "Tempo de ociosidade" (EI-NAV-05), interpretado em segundos -- unidade
 * decidida em decisions/0049. Texto em branco ou não numérico não ativa nenhum valor escondido
 * (EI-CFG-01: o motor nunca impõe um padrão) -- vira "nunca fica ocioso" (`Long.MAX_VALUE`), não
 * um número arbitrário.
 */
internal fun idleThresholdMillisFrom(text: String): Long =
    text.toLongOrNull()?.let { it * 1000 } ?: Long.MAX_VALUE
