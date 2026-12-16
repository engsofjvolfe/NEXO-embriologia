# 0048 — Conversão da hierarquia guardada em entradas do acordeão de navegação

Resumo em linguagem simples: a tela de Navegação precisa transformar as instâncias já guardadas no
aparelho (cada uma com seus temas e eventos) na lista achatada que o acordeão (decisions/0030,
decisions/0034) desenha -- essa conversão nunca tinha sido escrita, só prevista como pendência de
implementação. Esta ADR decide o formato do identificador de cada linha, se uma entrada nasce
aberta ou fechada, para de usar o dado de exemplo fixo na lista real, e como tocar numa entrada-folha
(evento) resolve de volta a instância/tema/evento reais que ela representa.

Convenção dos códigos citados abaixo:
- `DA-NAV` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.8.
- `EI-HIE` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.1.

**Status:** aceito

**Contexto:**

[decisions/0030](0030-padrao-de-navegacao-hierarquica-de-conteudo.md) já decidiu o padrão (acordeão,
nunca troca de tela inteira) e [decisions/0034](0034-mecanismo-de-carregamento-preguicoso-do-acordeao-de-navegacao.md)
já decidiu o mecanismo de renderização (`LazyColumn` única, achatada) -- mas a segunda registra,
explicitamente, que "a estrutura de dado que alimenta ele" fica pra quando a implementação de
verdade chegar até essa tela. `tasks.md` registrava essa pendência como "Fazer a lista de
`AppScreen.Navigation` percorrer de verdade a hierarquia das instâncias já guardadas... em vez do
dado de exemplo fixo de hoje" -- bloqueando outras três pendências (ligar `SessionViewModel`,
testar a Referência com imagem real, ligar o Consentimento aos dados reais).

`listStoredContentInstances` ([decisions/0046](0046-armazenamento-do-conteudo-importado.md)) já
devolve a lista de `ContentInstance` guardadas; `NavigationEntry` (`NavigationScreen.kt`) já existe,
como dado achatado de cada linha (`id`, `label`, `depth`, `expandable`, `expanded`). Falta a função
que liga os dois lados -- e falta também o caminho inverso: a partir do toque numa entrada-folha,
voltar pro objeto `ContentInstance`/`ContentTheme`/`ContentEvent` real que ela representa, já que
`AppScreen.Configuration` precisa saber de qual sessão real se trata, não só trocar de tela.

Três perguntas sem resposta em nenhum documento anterior:

1. **Identificador de cada linha.** `name` sozinho não serve: dois temas (ou dois eventos) em
   instâncias diferentes podem ter o mesmo nome -- só `EI-HIE-01` garante nome único dentro do
   grupo imediatamente acima, nunca entre instâncias diferentes. Um identificador repetido quebra a
   identidade usada pela `LazyColumn` (`key`, decisions/0034) entre uma recomposição e outra.
2. **Estado inicial de uma entrada nova (expandida ou recolhida).** Nenhum documento da cascata nem
   as duas ADRs de navegação decidem isso -- é puramente uma escolha de implementação, sem
   requisito por trás.
3. **Como voltar do id de uma entrada-folha pro evento real que ela representa.** Duas alternativas
   reais consideradas:
   a. Decompor o texto do id (separar pelo caractere usado como separador entre níveis, usar cada
      pedaço como nome de instância/tema/evento pra buscar na lista). Descartada: nome de
      instância/tema/evento é texto livre no esquema (só `minLength: 1`, sem proibição de conter o
      caractere separador) -- um nome que contivesse o próprio separador quebraria essa
      decomposição; exigiria reimplementar, no sentido inverso, a mesma regra de montagem do id,
      duplicando lógica em vez de reaproveitá-la.
   b. **Escolhida.** Percorrer a hierarquia de novo e comparar o id que cada evento *geraria*
      (usando a mesma função de montagem de id da pergunta 1) contra o id procurado -- nunca
      decompor o texto em si. Resolve a pergunta sem nenhuma suposição sobre o conteúdo de um nome.

**Decisão:**

1. **A lista de Navegação lê `listStoredContentInstances` de verdade, nunca mais o dado de exemplo
   fixo.** `conteudoInicialDeNavegacao()` (`ConteudoInicial.kt`, decisions/0042) deixa de existir,
   nos dois lados (`src/debug/`, `src/release/`) -- as outras cinco funções desse arquivo continuam,
   porque as telas que elas alimentam (Configuração, jogo, Consentimento) seguem sem lógica real,
   pendências próprias e separadas.
2. **Identificador de cada linha é o caminho completo a partir da raiz** (nome da instância, depois
   nome do tema, depois nome do evento, cada nível separado por um caractere fixo) -- nunca só o
   nome isolado. Resolve a colisão entre ramos sem precisar de nenhum contador artificial. A
   montagem desse id (`eventEntryId`) é uma função nomeada própria, reaproveitada tanto por quem
   monta a lista quanto pela resolução de seleção (ponto 5) -- nunca duplicada entre as duas.
3. **Toda entrada nasce expandida**, a não ser que já tenha sido recolhida manualmente nesta mesma
   sessão de uso (conjunto de identificadores recolhidos, vazio por padrão). Escolha de
   implementação, sem requisito por trás -- motivo: menos fricção inicial (a pessoa já vê o
   conteúdo, sem precisar abrir cada nível manualmente após importar um pacote novo), e evita a
   lista aparecer vazia logo após a primeira importação bem-sucedida. Revisável depois, com uso
   real -- mesma postura já registrada pro limiar de busca aproximada (Projeto Detalhado, PD-NAV-02,
   seção 8).
4. **Ordenação alfabética pelo nome, em cada nível** (`DA-NAV-01`) -- nunca a posição declarada em
   `Ordering` (`core/hierarchy`), que serve só pro recorte contíguo de uma sessão (`core/session`),
   não pra ordem de exibição na lista.
5. `app/ui/NavigationHierarchy.kt` ganha `data class NavigationSelection(instance: ContentInstance,
   theme: ContentTheme, event: ContentEvent)` -- a instância/tema/evento reais correspondentes a uma
   entrada-folha -- e `navigationSelectionFor(instances, entryId)`, que percorre a hierarquia e
   devolve a `NavigationSelection` cujo id (gerado por `eventEntryId`) bate com o procurado -- `null`
   se nenhum evento corresponder (id de instância/tema, ou id de um pacote que já não existe mais em
   disco).
6. `MotorApp.kt`: `AppScreen.Configuration` carrega `selection: NavigationSelection`. Tocar numa
   entrada expansível (instância ou tema) alterna expandir/recolher; tocar numa entrada-folha
   (evento) chama `navigationSelectionFor` e só troca de tela se a seleção resolver (nunca navega
   com uma seleção ausente).

Fora desta decisão, registrado como pendência em `tasks.md`: a busca (campo "Buscar") continua sem
filtrar nada -- `decisions/0030` já decidiu o comportamento esperado dela, mas ligá-la de verdade à
hierarquia real não fazia parte do pedido resolvido aqui; e `SessionConfigurationScreen`/
`SessionViewModel` continuam sem consumir a seleção carregada no ponto 6 -- isso é a pendência
"ligar `SessionViewModel` de verdade", que passa a ter o dado que faltava, sem ainda usá-lo.

**Consequências:**

`app/ui/NavigationHierarchy.kt` (funções puras, sem depender de nenhuma classe do Android) e
`NavigationHierarchyTest.kt` (`kotlin-test`, sem Robolectric) escritos -- oito testes: quatro pra
`navigationEntriesFrom` e quatro pra `navigationSelectionFor` (resolução correta, `null` pra id de
instância/tema, `null` pra id inexistente, e não confundir eventos de temas homônimos em instâncias
diferentes, mesmo cenário de colisão que `EI-HIE-01` já não impede entre instâncias distintas).
`ConteudoInicial.kt` (`src/debug/`, `src/release/`) perde `conteudoInicialDeNavegacao()`. `MotorApp.kt`
passa a ler `listStoredContentInstances(contentPackagesDirectory(context))` e a guardar, como estado
local, o conjunto de identificadores recolhidos -- toque numa entrada expansível alterna esse
conjunto; toque numa entrada-folha (evento) resolve a seleção real via `navigationSelectionFor` antes
de trocar pra `AppScreen.Configuration`, que passa a carregá-la. `MotorAppTest.kt`, que dependia do
dado de exemplo pra clicar em "Evento 1" direto, passa a guardar um pacote de conteúdo real (via
`storeContentPackage`) antes de cada teste, em vez de contar com `ConteudoInicial.kt`.
`ContentDomainTestFixtures.kt` e `ContentPackageTestFixtures.kt` consolidam construção de
instância/tema/evento e de pacote de conteúdo de teste, antes duplicadas entre arquivos de teste
diferentes. `AppScreen.Configuration` segue sem ser consumida por `SessionConfigurationScreen`/
`SessionViewModel` -- isso é a pendência seguinte, "Ligar `SessionViewModel` de verdade...", que
passa a ter o dado que faltava.
