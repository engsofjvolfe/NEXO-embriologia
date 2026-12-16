package org.nexo.motor.app.ui

import org.nexo.motor.core.content.ContentEvent
import org.nexo.motor.core.content.ContentInstance
import org.nexo.motor.core.content.ContentTheme

/**
 * Converte as instâncias já guardadas (`core/content`) na lista achatada que o acordeão de
 * navegação (decisions/0030, decisions/0034) desenha. A hierarquia de navegação tem sempre três
 * níveis fixos -- instância, tema, evento (`1 - documento-de-conceito-geral.md`, seção 2; o quarto
 * nível, sequência de fotogramas, nunca aparece na navegação). Evento nunca tem filho, então nunca
 * é expansível -- consequência direta da forma de `ContentEvent`, nunca um caso especial escrito à
 * parte. Instância e tema sempre são expansíveis sem checagem nenhuma: o esquema
 * (`themes`/`events`, `minItems: 1`) já garante que nenhum dos dois existe vazio.
 *
 * Ordem alfabética pelo nome em cada nível (DA-NAV-01) -- nunca a posição de `Ordering`, que serve
 * só pra calcular o recorte contíguo de uma sessão (`core/session`), não a ordem de exibição aqui.
 * Identificador de cada linha: caminho completo a partir da raiz, nunca só o nome -- dois ramos
 * diferentes da hierarquia podem ter um tema ou evento com o mesmo nome (ex.: duas instâncias com
 * um tema "Introdução" cada), e cada linha do acordeão precisa de um identificador só seu, estável
 * entre uma recomposição e outra.
 */
// Separador fixo entre cada nível do identificador (decisions/0048, Decisão 2) -- nomeado, em vez
// de repetido como literal, pra não divergir entre os dois pontos que o usam.
private const val ID_SEPARATOR = "|"

// Profundidade de cada nível, sempre as mesmas três (ver comentário do arquivo) -- nomeadas, em
// vez de números soltos repetidos pela função.
private const val INSTANCE_DEPTH = 0
private const val THEME_DEPTH = 1
private const val EVENT_DEPTH = 2

private fun expandedEntry(id: String, name: String, depth: Int, collapsedEntryIds: Set<String>) =
    NavigationEntry(id = id, label = name, depth = depth, expandable = true, expanded = id !in collapsedEntryIds)

// Único lugar que monta o id de uma entrada-folha (evento) -- usado tanto por
// `navigationEntriesFrom` (pra rotular a entrada) quanto por `navigationSelectionFor` (pra achar
// de volta qual evento um id corresponde), nunca duplicado entre os dois.
private fun eventEntryId(instanceName: String, themeName: String, eventName: String) =
    "$instanceName$ID_SEPARATOR$themeName$ID_SEPARATOR$eventName"

internal fun navigationEntriesFrom(instances: List<ContentInstance>, collapsedEntryIds: Set<String>): List<NavigationEntry> =
    instances.sortedBy { it.name }.flatMap { instance ->
        val instanceEntry = expandedEntry(instance.name, instance.name, INSTANCE_DEPTH, collapsedEntryIds)
        if (!instanceEntry.expanded) return@flatMap listOf(instanceEntry)

        listOf(instanceEntry) + instance.themes.sortedBy { it.name }.flatMap { theme ->
            val themeId = "${instance.name}$ID_SEPARATOR${theme.name}"
            val themeEntry = expandedEntry(themeId, theme.name, THEME_DEPTH, collapsedEntryIds)
            if (!themeEntry.expanded) return@flatMap listOf(themeEntry)

            listOf(themeEntry) + theme.events.sortedBy { it.name }.map { event ->
                NavigationEntry(
                    id = eventEntryId(instance.name, theme.name, event.name),
                    label = event.name,
                    depth = EVENT_DEPTH,
                    expandable = false,
                    expanded = false,
                )
            }
        }
    }

/**
 * Instância/tema/evento reais correspondentes a uma entrada-folha tocada na Navegação -- o dado
 * que a pendência "Ligar SessionViewModel de verdade..." (`tasks.md`) precisa pra montar uma
 * sessão real, sem nenhum código ainda lendo antes desta função existir.
 */
data class NavigationSelection(
    val instance: ContentInstance,
    val theme: ContentTheme,
    val event: ContentEvent,
)

/**
 * Resolve o id de uma entrada-folha de volta pra instância/tema/evento reais -- nunca decompõe o
 * texto do id (mesmo risco de nome livre contendo o separador já registrado em
 * `navigationEntriesFrom`); em vez disso, percorre a hierarquia e compara o id que cada evento
 * geraria com o id procurado, usando a mesma função (`eventEntryId`) que gerou os ids originais.
 * `null` se nenhum evento corresponder (id de instância/tema, ou id de um pacote que já não existe
 * mais em disco).
 */
internal fun navigationSelectionFor(instances: List<ContentInstance>, entryId: String): NavigationSelection? {
    for (instance in instances) {
        for (theme in instance.themes) {
            for (event in theme.events) {
                if (eventEntryId(instance.name, theme.name, event.name) == entryId) {
                    return NavigationSelection(instance, theme, event)
                }
            }
        }
    }
    return null
}
