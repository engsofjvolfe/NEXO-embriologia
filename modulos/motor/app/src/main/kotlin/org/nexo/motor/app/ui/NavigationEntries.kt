package org.nexo.motor.app.ui

import org.nexo.motor.core.content.ContentEvent
import org.nexo.motor.core.content.ContentInstance
import org.nexo.motor.core.content.ContentTheme

/**
 * Evento real escolhido como ponto de entrada de uma sessão, junto com o tema e a instância a que
 * ele pertence -- dado que a pendência "Ligar SessionViewModel de verdade..." (tasks.md) exige
 * existir antes de montar uma sessão de verdade (construtor de SessionViewModel, decisions/0026).
 */
data class NavigationSelection(
    val instance: ContentInstance,
    val theme: ContentTheme,
    val event: ContentEvent,
)

/**
 * Estado de expansão do acordeão de navegação (decisions/0030) -- quais instâncias e quais temas
 * estão abertos agora. Evento é sempre o nível-folha: nunca expande.
 */
data class NavigationExpansionState(
    val expandedInstanceNames: Set<String> = emptySet(),
    val expandedThemeKeys: Set<String> = emptySet(),
) {
    fun toggleInstance(instanceName: String): NavigationExpansionState =
        copy(expandedInstanceNames = expandedInstanceNames.toggled(instanceName))

    fun toggleTheme(themeKey: String): NavigationExpansionState =
        copy(expandedThemeKeys = expandedThemeKeys.toggled(themeKey))
}

private fun Set<String>.toggled(value: String): Set<String> = if (value in this) this - value else this + value

/**
 * Resultado de achatar a hierarquia real num único nível de lista (decisions/0034) -- os rótulos
 * prontos pra NavigationScreen, mais o mapa que liga o id de cada entrada-folha (evento) de volta
 * à instância/tema/evento reais que ela representa, pra quem trata o toque não precisar
 * redescobrir isso.
 */
data class NavigationListing(
    val entries: List<NavigationEntry>,
    val eventSelections: Map<String, NavigationSelection>,
)

// Separador improvável de colidir com nome de instância/tema (texto livre, sem essa restrição no
// esquema) -- só precisa ser único e estável como chave de LazyColumn (decisions/0034), nunca é
// desfeito de volta em pedaços, então não existe reimplementação de parsing pra manter em sincronia.
private const val ENTRY_ID_SEPARATOR = "\u0000"

// Nome pro valor de NavigationEntry.depth em cada nível -- único lugar que fixa esse número, em vez
// de cada arquivo que consome NavigationEntry repetir 0/1/2 por conta própria (achado de revisão,
// decisions/0048 não cobria este ponto).
private const val INSTANCE_DEPTH = 0
private const val THEME_DEPTH = 1
private const val EVENT_DEPTH = 2

/** Verdadeiro quando a entrada representa uma instância (nível 0 do acordeão). */
val NavigationEntry.isInstanceEntry: Boolean get() = depth == INSTANCE_DEPTH

/** Verdadeiro quando a entrada representa um tema (nível 1 do acordeão). */
val NavigationEntry.isThemeEntry: Boolean get() = depth == THEME_DEPTH

/**
 * DA-RET-02/EI-NAV-02: converte as instâncias já guardadas (decisions/0046,
 * listStoredContentInstances) e o estado de expansão corrente (decisions/0030) na lista achatada
 * que NavigationScreen (decisions/0034, LazyColumn única) sabe desenhar -- só os níveis já
 * expandidos entram na lista, nunca a estrutura inteira de uma vez.
 */
fun navigationListing(instances: List<ContentInstance>, expansion: NavigationExpansionState): NavigationListing {
    val entries = mutableListOf<NavigationEntry>()
    val eventSelections = mutableMapOf<String, NavigationSelection>()

    for (instance in instances) {
        val instanceId = instance.name
        val instanceExpanded = instanceId in expansion.expandedInstanceNames
        entries += NavigationEntry(
            id = instanceId,
            label = instance.name,
            depth = INSTANCE_DEPTH,
            expandable = instance.themes.isNotEmpty(),
            expanded = instanceExpanded,
        )
        if (!instanceExpanded) continue

        for (theme in instance.themes) {
            val themeId = instanceId + ENTRY_ID_SEPARATOR + theme.name
            val themeExpanded = themeId in expansion.expandedThemeKeys
            entries += NavigationEntry(
                id = themeId,
                label = theme.name,
                depth = THEME_DEPTH,
                expandable = theme.events.isNotEmpty(),
                expanded = themeExpanded,
            )
            if (!themeExpanded) continue

            for (event in theme.events) {
                val eventId = themeId + ENTRY_ID_SEPARATOR + event.name
                entries += NavigationEntry(
                    id = eventId,
                    label = event.name,
                    depth = EVENT_DEPTH,
                    expandable = false,
                    expanded = false,
                )
                eventSelections[eventId] = NavigationSelection(instance, theme, event)
            }
        }
    }

    return NavigationListing(entries, eventSelections)
}
