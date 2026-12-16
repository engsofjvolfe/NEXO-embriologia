# 0048 — Conversão da hierarquia guardada em entradas do acordeão de navegação

Resumo em linguagem simples: a tela de Navegação precisa transformar as instâncias já guardadas no
aparelho (cada uma com seus temas e eventos) na lista achatada que o acordeão (decisions/0030,
decisions/0034) desenha -- essa conversão nunca tinha sido escrita, só prevista como pendência de
implementação. Esta ADR decide o formato do identificador de cada linha, se uma entrada nasce
aberta ou fechada, e para de usar o dado de exemplo fixo na lista real.

Convenção dos códigos citados abaixo:
- `DA-NAV` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.8.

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
que liga os dois lados.

Duas perguntas sem resposta em nenhum documento anterior:

1. **Identificador de cada linha.** `name` sozinho não serve: dois temas (ou dois eventos) em
   instâncias diferentes podem ter o mesmo nome -- só `EI-HIE-01` garante nome único dentro do
   grupo imediatamente acima, nunca entre instâncias diferentes. Um identificador repetido quebra a
   identidade usada pela `LazyColumn` (`key`, decisions/0034) entre uma recomposição e outra.
2. **Estado inicial de uma entrada nova (expandida ou recolhida).** Nenhum documento da cascata nem
   as duas ADRs de navegação decidem isso -- é puramente uma escolha de implementação, sem
   requisito por trás.

**Decisão:**

1. **A lista de Navegação lê `listStoredContentInstances` de verdade, nunca mais o dado de exemplo
   fixo.** `conteudoInicialDeNavegacao()` (`ConteudoInicial.kt`, decisions/0042) deixa de existir,
   nos dois lados (`src/debug/`, `src/release/`) -- as outras cinco funções desse arquivo continuam,
   porque as telas que elas alimentam (Configuração, jogo, Consentimento) seguem sem lógica real,
   pendências próprias e separadas.
2. **Identificador de cada linha é o caminho completo a partir da raiz** (nome da instância, depois
   nome do tema, depois nome do evento, cada nível separado por um caractere fixo) -- nunca só o
   nome isolado. Resolve a colisão entre ramos sem precisar de nenhum contador artificial.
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

Fora desta decisão, registrado como pendência em `tasks.md`: a busca (campo "Buscar") continua sem
filtrar nada -- `decisions/0030` já decidiu o comportamento esperado dela, mas ligá-la de verdade à
hierarquia real não fazia parte do pedido resolvido aqui; e qual entrada tocada (evento) fica
guardada como "a sessão que vai começar" pra alimentar `AppScreen.Configuration`/`SessionViewModel`
-- essa parte é da pendência "ligar `SessionViewModel` de verdade", que começa a poder avançar a
partir desta ADR, mas não é resolvida por ela.

**Consequências:**

`app/ui/NavigationHierarchy.kt` (função pura, sem depender de nenhuma classe do Android) e
`NavigationHierarchyTest.kt` (`kotlin-test`, sem Robolectric) escritos. `ConteudoInicial.kt`
(`src/debug/`, `src/release/`) perde `conteudoInicialDeNavegacao()`. `MotorApp.kt` passa a ler
`listStoredContentInstances(contentPackagesDirectory(context))` e a guardar, como estado local, o
conjunto de identificadores recolhidos -- toque numa entrada expansível alterna esse conjunto; toque
numa entrada folha (evento) continua levando pra `AppScreen.Configuration`, mesmo comportamento de
antes. `MotorAppTest.kt`, que dependia do dado de exemplo pra clicar em "Evento 1" direto, passa a
guardar um pacote de conteúdo real (via `storeContentPackage`) antes de cada teste, em vez de contar
com `ConteudoInicial.kt`.
