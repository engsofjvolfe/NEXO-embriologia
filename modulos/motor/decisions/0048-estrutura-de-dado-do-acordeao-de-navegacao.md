# 0048 — Estrutura de dado da conversão de hierarquia pra lista de acordeão de navegação

Resumo em linguagem simples: [decisions/0030](0030-padrao-de-navegacao-hierarquica-de-conteudo.md)
já decidiu que a navegação abre em acordeão (toca, expande; toca de novo, recolhe) e
[decisions/0034](0034-mecanismo-de-carregamento-preguicoso-do-acordeao-de-navegacao.md) já decidiu
que ela se desenha numa única lista achatada -- mas nenhuma das duas decide como, por dentro do
código, guardar "o que está aberto agora", nem como saber, quando a pessoa toca num evento, qual
evento real (de qual tema, de qual instância) é esse. Esta ADR decide as duas coisas.

**Status:** aceito

**Contexto:**

[decisions/0034](0034-mecanismo-de-carregamento-preguicoso-do-acordeao-de-navegacao.md),
Consequências, já registra essa lacuna como pendente de propósito: "a escrita de verdade dessa
tela (como o estado de 'aberto/fechado' de cada nível é guardado, como a lista achatada é montada
a partir da hierarquia e do estado de expansão) fica para a implementação... esta ADR fixa só o
mecanismo de renderização, não a estrutura de dado que alimenta ele." A pendência "Fazer a lista de
`AppScreen.Navigation` percorrer de verdade a hierarquia..." (`tasks.md`) é essa implementação --
e exige, além de mostrar a lista real, que tocar num evento real vire a entrada de uma sessão de
verdade, não só o rótulo de texto que a tela mostra.

Duas perguntas sem resposta em nenhum documento existente:

1. Como representar "o que está expandido agora"?
2. Como, a partir do toque numa entrada-folha (evento), recuperar a instância/tema/evento reais
   que ela representa?

Alternativas reais consideradas pra pergunta 1 (estado de expansão):

a. **Escolhida.** Dois conjuntos de texto (`Set<String>`) -- nomes de instância expandida, chaves
   de tema expandido --, imutável, substituído por cópia a cada toque.
b. Espelhar a hierarquia inteira numa árvore própria de UI, um nó por instância/tema/evento, cada
   um com o próprio booleano "expandido". Descartada: duplicaria a mesma estrutura que
   `ContentInstance`/`ContentTheme`/`ContentEvent` (`core/content`) já representa, com risco de as
   duas divergirem -- mesma preocupação que já motivou
   [decisions/0046](0046-armazenamento-do-conteudo-importado.md), decisão 1, a não duplicar
   `ContentInstance` em duas formas.
c. Guardar só o caminho de um único item aberto, como uma trilha única. Descartada:
   [decisions/0030](0030-padrao-de-navegacao-hierarquica-de-conteudo.md) permite mais de um item
   aberto ao mesmo tempo (não é um menu que fecha o anterior ao abrir outro) -- uma trilha única
   não representaria isso.

Alternativas reais consideradas pra pergunta 2 (resolver o evento real a partir do toque):

a. **Escolhida.** Montar, junto com a lista achatada, um mapa (`Map<String, NavigationSelection>`)
   ligando o identificador de cada entrada-folha à instância/tema/evento reais -- devolvido junto
   da lista achatada, num só retorno, nunca recalculado depois.
b. Codificar instância/tema/evento dentro do próprio identificador de texto da entrada (ex.:
   `"Instância/Tema/Evento"`) e decompor essa string de volta quando a pessoa tocar. Descartada:
   nome de instância, tema e evento é texto livre (só `minLength: 1` no esquema,
   [`concept.md`, Contrato de dado](<../docs/concept.md#contrato-de-dado>)) -- um nome que
   contivesse o próprio caractere separador quebraria essa decomposição; exigiria reimplementar,
   no sentido inverso, a mesma regra de montagem, duplicando lógica em vez de reaproveitá-la.
c. Guardar só o rótulo (`label`) de cada entrada e procurar de novo, por nome, a instância/tema/
   evento correspondente no momento do toque. Descartada: nome não é garantidamente único entre
   instâncias diferentes (`EI-HIE-01` só garante nome único dentro do mesmo grupo imediatamente
   acima) -- duas instâncias com um tema do mesmo nome poderiam devolver o evento errado.

**Decisão:**

1. Estado de expansão: `NavigationExpansionState(expandedInstanceNames: Set<String>,
   expandedThemeKeys: Set<String>)`, imutável, com `toggleInstance`/`toggleTheme` devolvendo uma
   cópia nova -- mesmo padrão de substituição total já usado em `core/session`
   ([decisions/0008](0008-representacao-do-estado-da-sessao.md)) pro estado de uma sessão em
   curso.
2. A conversão (`navigationListing`) devolve, num só retorno (`NavigationListing`), a lista
   achatada pronta pra tela (`entries`) e o mapa de seleção (`eventSelections: Map<String,
   NavigationSelection>`) -- nunca dois cálculos separados que precisariam concordar depois.
3. O identificador de cada entrada é só uma chave técnica de exibição/`LazyColumn`
   ([decisions/0034](0034-mecanismo-de-carregamento-preguicoso-do-acordeao-de-navegacao.md)) --
   nunca decomposto de volta em pedaços; a chave de tema/evento usa um separador (caractere nulo,
   `\u0000`) improvável de aparecer num nome digitado por uma pessoa, só pra garantir unicidade da
   chave, nunca pra guardar significado que precise ser lido de volta.
4. A função mora em `app/ui` (`NavigationEntries.kt`), não em `core` -- o tipo de saída
   (`NavigationEntry`, já existente em `NavigationScreen.kt`) é um tipo de apresentação de tela,
   não um tipo de domínio; mesma fronteira já usada entre `core` (decide) e `app/ui` (mostra) em
   toda a Interface (ver [`architecture.md`, Interface](<../docs/architecture.md#interface>)).

**Consequências:**

Fecha a lacuna que [decisions/0034](0034-mecanismo-de-carregamento-preguicoso-do-acordeao-de-navegacao.md)
(Consequências) já previa, registrando-a como "pra quando a implementação acontecer".
`navigationListing`/`NavigationExpansionState`/`NavigationSelection` testados isoladamente, sem
nenhuma classe do Android -- ver `NavigationEntriesTest.kt`. A pendência "Ligar `SessionViewModel`
de verdade..." (`tasks.md`) passa a ter disponível o dado que faltava (`NavigationSelection` real,
carregada por `AppScreen.Configuration`); continua sem consumir esse dado -- isso é o que essa
outra pendência resolve.

**Nota de acompanhamento (16-12-2026):**

*Resumo simples:* revisão de código achou um ponto sem nome próprio nesta decisão -- `MotorApp.kt`
e `NavigationEntries.kt` concordavam sobre o que cada valor de `NavigationEntry.depth` (0, 1, 2)
significa, mas só por número cru repetido nos dois lugares, sem nenhum nome ligando os dois.
Corrigido com duas propriedades nomeadas, sem mudar nenhuma das quatro decisões já tomadas acima
-- mesma categoria de correção factual já usada na nota de acompanhamento de
[decisions/0026](0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md) (três
nomes de parâmetro corrigidos, "nenhuma das três é uma escolha de desenho concorrente... por isso
entram como correção factual, não como ADR nova").

*Detalhe técnico:* `NavigationEntries.kt` ganha `NavigationEntry.isInstanceEntry`/`.isThemeEntry`
(propriedades de extensão, só leem `depth`), e as três ocorrências de `depth = 0/1/2` dentro de
`navigationListing` passam a usar `INSTANCE_DEPTH`/`THEME_DEPTH`/`EVENT_DEPTH` (constantes privadas
do mesmo arquivo), em vez do número cru. `MotorApp.kt`, `onEntryClicked`, passa a testar
`entry.isInstanceEntry`/`entry.isThemeEntry` em vez de `entry.depth == 0`/comparação implícita por
`else`. `NavigationEntry.depth` em si (o campo público já existente em `NavigationScreen.kt`, usado
pra indentação visual) não muda de tipo nem de valor -- só ganha, no mesmo arquivo que já decide o
que cada nível significa, um nome pros dois valores que `MotorApp.kt` precisa distinguir.
