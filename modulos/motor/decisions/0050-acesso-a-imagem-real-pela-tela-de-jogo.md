# 0050 — Acesso da tela de jogo à imagem real do fotograma

Resumo em linguagem simples: [decisions/0038](0038-carregamento-de-imagem-de-fotograma-na-tela.md)
já decidiu como decodificar a imagem (`BitmapFactory`, fora da thread principal, cache por
caminho) — mas deixou de propósito, pro momento da implementação, como a tela chega até os bytes
da imagem (ponto 4 daquela ADR). Esta ADR decide isso: `SessionGameScreen` recebe uma função
`readFrameImage: (String) -> ByteArray`, fornecida por `MotorApp()`, que abre e fecha o pacote
`.zip` já guardado ([decisions/0046](0046-armazenamento-do-conteudo-importado.md)) a cada leitura,
sem manter o arquivo aberto durante toda a sessão.

**Status:** aceito

**Contexto:**

[decisions/0038](0038-carregamento-de-imagem-de-fotograma-na-tela.md), ponto 4, registra:
"`ContentPackageArchive`... precisa estar acessível no momento em que a tela pede a imagem...
Manter essa instância aberta e acessível pra tela consumir imagem sob demanda é trabalho de
implementação, não desta ADR." Chegada a implementação (resolução da pendência "Escrever o teste
do estado 'Referência'... com o conteúdo real", `tasks.md`), essa escolha precisou ser feita de
verdade.

`ContentPackageArchive` (`core/content`) é um `Closeable` que abre um `ZipFile`; `MotorApp.kt` já
sabe onde cada instância importada está guardada
([decisions/0046](0046-armazenamento-do-conteudo-importado.md), `contentPackagesDirectory` +
`sanitizeInstanceFileName`) e qual instância está em jogo (`ActiveSession.instanceName`). `core`
não conhece `Context` nem nada de `app` (RNF-MOD-01) — quem decide onde o arquivo mora e quando
abri-lo é sempre `app`, mesma divisão já usada em
[decisions/0010](0010-persistencia-do-estado-de-sessao-pausada.md) e
[decisions/0046](0046-armazenamento-do-conteudo-importado.md).

Duas alternativas reais:

1. **Abrir e fechar o arquivo a cada leitura de imagem** (alternativa escolhida, ver Decisão) —
   `MotorApp()` fornece uma função simples `(String) -> ByteArray`; nenhuma instância `Closeable`
   atravessa o ciclo de vida da sessão, então não existe risco de vazamento de recurso.
2. **Manter uma única instância de `ContentPackageArchive` aberta durante toda a sessão em jogo**,
   fechando só ao sair/terminar — evitaria reabrir o `ZipFile` a cada imagem, mas exige gerenciar o
   ciclo de vida desse `Closeable` em paralelo ao do `SessionViewModel` (abrir ao montar a sessão,
   fechar em `onCleared` ou equivalente), com risco real de vazamento se algum caminho de saída
   esquecer de fechar.

A troca de imagem de referência acontece só quando a sessão avança de posição (cada vez que uma
peça é aceita ou pulada) — nunca a cada recomposição de tela, porque `ReferenceContent` já cacheia
o resultado decodificado por caminho ([decisions/0038](0038-carregamento-de-imagem-de-fotograma-na-tela.md),
decisão 3, via `produceState`). Abrir um `ZipFile` pra ler uma única imagem pequena, algumas vezes
por sessão, é custo desprezível perto da complexidade de gerenciar um recurso de longa duração
dentro do `ViewModel`.

**Decisão:**

1. `SessionGameScreen` (e a cadeia até `ReferenceContent`) recebe o parâmetro
   `readFrameImage: (String) -> ByteArray` — nunca um `ContentPackageArchive` nem um `File`
   direto, mantendo a tela agnóstica de onde o pacote está guardado.
2. `MotorApp()` fornece essa função abrindo `ContentPackageArchive` sobre o arquivo já guardado
   (`contentPackagesDirectory(context)` + `sanitizeInstanceFileName(instanceName)`,
   [decisions/0046](0046-armazenamento-do-conteudo-importado.md)) a cada chamada, dentro de um
   bloco `use {}` que fecha o arquivo assim que a imagem é lida — nunca mantém a instância viva
   entre uma leitura e outra.
3. O caminho de demonstração (`gameUiState`, sem `ActiveSession`,
   [decisions/0042](0042-conteudo-de-teste-visual-isolado-por-tipo-de-build.md)) recebe uma função
   que nunca é chamada de verdade — esse caminho nunca produz `SessionScreen.Reference`.

**Consequências:**

Fecha o ponto 4 de [decisions/0038](0038-carregamento-de-imagem-de-fotograma-na-tela.md). Se um dia
a troca de imagem de referência passar a acontecer com frequência alta o bastante pra o custo de
abrir o `ZipFile` repetidamente se tornar relevante (nenhum documento aponta isso hoje), a
alternativa 2 pode ser revisitada — substituindo este ADR, não editando por cima dele.

## Referências

Nenhuma fonte externa nova — decisão de engenharia interna, apoiada só em
[decisions/0038](0038-carregamento-de-imagem-de-fotograma-na-tela.md),
[decisions/0046](0046-armazenamento-do-conteudo-importado.md) e
[decisions/0010](0010-persistencia-do-estado-de-sessao-pausada.md), já citados acima.
