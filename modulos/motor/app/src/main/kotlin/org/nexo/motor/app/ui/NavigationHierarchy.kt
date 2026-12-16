package org.nexo.motor.app.ui

import org.nexo.motor.core.content.ContentInstance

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
private fun expandedEntry(id: String, name: String, depth: Int, collapsedEntryIds: Set<String>) =
    NavigationEntry(id = id, label = name, depth = depth, expandable = true, expanded = id !in collapsedEntryIds)

internal fun navigationEntriesFrom(instances: List<ContentInstance>, collapsedEntryIds: Set<String>): List<NavigationEntry> =
    instances.sortedBy { it.name }.flatMap { instance ->
        val instanceEntry = expandedEntry(instance.name, instance.name, depth = 0, collapsedEntryIds)
        if (!instanceEntry.expanded) return@flatMap listOf(instanceEntry)

        listOf(instanceEntry) + instance.themes.sortedBy { it.name }.flatMap { theme ->
            val themeId = "${instance.name}|${theme.name}"
            val themeEntry = expandedEntry(themeId, theme.name, depth = 1, collapsedEntryIds)
            if (!themeEntry.expanded) return@flatMap listOf(themeEntry)

            listOf(themeEntry) + theme.events.sortedBy { it.name }.map { event ->
                NavigationEntry(id = "$themeId|${event.name}", label = event.name, depth = 2, expandable = false, expanded = false)
            }
        }
    }
