# 0049 — Resolução da seleção real de evento ao tocar numa entrada-folha da Navegação

Resumo em linguagem simples: [decisions/0048](0048-conversao-da-hierarquia-em-entradas-de-navegacao.md)
já fez a lista de Navegação mostrar a hierarquia real de conteúdo, mas deixou registrado, de
propósito, que tocar num evento ainda não repassa adiante qual instância/tema/evento foi escolhido
-- a tela de Configuração só troca de tela, sem saber de qual sessão real se trata. Esta ADR decide
como resolver essa seleção real e carregá-la adiante.

Convenção dos códigos citados abaixo:
- `EI-HIE` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.1.

**Status:** aceito

**Contexto:**

[decisions/0048](0048-conversao-da-hierarquia-em-entradas-de-navegacao.md), Consequências, já registra
a lacuna: "qual entrada tocada (evento) fica guardada como 'a sessão que vai começar' pra alimentar
`AppScreen.Configuration`/`SessionViewModel` -- essa parte é da pendência 'ligar `SessionViewModel`
de verdade', que começa a poder avançar a partir desta ADR, mas não é resolvida por ela."
`tasks.md` confirma a mesma lacuna, já mais estreita: "tocar num evento, em `MotorApp.kt`, só troca
de tela (`current = AppScreen.Configuration`), sem guardar em nenhum lugar qual instância/tema/evento
foi escolhido."

`navigationEntriesFrom` (decisions/0048) já identifica cada entrada-folha por um id único e estável
(caminho completo a partir da raiz, separado por `|`) -- o problema não é "como identificar a
entrada tocada" (já resolvido), é "como voltar desse id pra um objeto `ContentInstance`/
`ContentTheme`/`ContentEvent` real".

Duas alternativas reais consideradas:

1. **Decompor o texto do id** (separar por `|`, usar cada pedaço como nome de instância/tema/evento
   pra buscar na lista). Descartada: nome de instância/tema/evento é texto livre no esquema (só
   `minLength: 1`, sem proibição de conter o caractere `|`) -- um nome que contivesse o próprio
   separador quebraria essa decomposição; exigiria reimplementar, no sentido inverso, a mesma regra
   de montagem que `navigationEntriesFrom` já usa, duplicando lógica em vez de reaproveitá-la.
2. **Escolhida.** Percorrer a hierarquia de novo e comparar o id que cada evento *geraria* (usando a
   mesma função de montagem de id já existente) contra o id procurado -- nunca decompor o texto em
   si. Resolve a pergunta sem nenhuma suposição sobre o conteúdo de um nome.

**Decisão:**

1. `app/ui/NavigationHierarchy.kt` ganha `data class NavigationSelection(instance: ContentInstance,
   theme: ContentTheme, event: ContentEvent)` -- a instância/tema/evento reais correspondentes a uma
   entrada-folha.
2. A montagem do id de uma entrada-folha, antes embutida direto no corpo de `navigationEntriesFrom`,
   vira uma função nomeada própria (`eventEntryId`), usada tanto por `navigationEntriesFrom` (pra
   rotular a entrada) quanto pela função nova abaixo (pra achar de volta qual evento um id
   corresponde) -- nunca duplicada entre as duas.
3. `navigationSelectionFor(instances, entryId)` percorre a hierarquia e devolve a
   `NavigationSelection` cujo id (gerado por `eventEntryId`) bate com o procurado -- `null` se
   nenhum evento corresponder (id de instância/tema, ou id de um pacote que já não existe mais em
   disco).
4. `MotorApp.kt`: `AppScreen.Configuration` passa a carregar `selection: NavigationSelection`.
   `onEntryClicked`, no ramo de entrada-folha (evento), chama `navigationSelectionFor` e só troca de
   tela se a seleção resolver (nunca navega com uma seleção ausente).

Fora desta decisão, registrado em `tasks.md`: `SessionConfigurationScreen` e `SessionViewModel`
continuam sem consumir essa seleção -- isso é a pendência "Ligar `SessionViewModel` de verdade...",
que passa a ter o dado que faltava, sem ainda usá-lo.

**Consequências:**

`NavigationHierarchyTest.kt` ganha quatro testes novos pra `navigationSelectionFor`: resolução
correta, `null` pra id de instância/tema, `null` pra id inexistente, e não confundir eventos de
temas homônimos em instâncias diferentes (mesmo cenário de colisão que `EI-HIE-01` já não impede
entre instâncias distintas). `MotorAppTest.kt` continua passando sem nenhuma mudança de
comportamento visível -- a seleção ainda não é consumida por nenhuma tela.

Achado de revisão, sem relação com a decisão acima: a duplicação da construção manual de
`ContentInstance`/`ContentTheme`/`ContentEvent` de teste, espalhada entre `NavigationHierarchyTest.kt`
e `SessionViewModelTest.kt`, e a duplicação do manifesto/zip de pacote de teste, espalhada entre
`MotorAppTest.kt` e `ImportPickedContentPackageTest.kt`, foram consolidadas em dois fixtures
compartilhados (`ContentDomainTestFixtures.kt`, `ContentPackageTestFixtures.kt`) -- nenhuma escolha
de desenho concorrente envolvida, mesma categoria de manutenção que não exige ADR própria.
