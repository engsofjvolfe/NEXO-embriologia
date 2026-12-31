# 0058 — Tela de fundo dos testes de `MotorApp()` e da ligação real com `MainActivity`

Resumo em linguagem simples: [decisions/0037](0037-ferramenta-de-teste-das-telas-compose.md)
decidiu que cada tela do motor é testada sozinha, montada pelo próprio teste
numa tela de fundo genérica do Android, nunca numa tela do aplicativo. Dois
testes precisam de mais que isso. O do aplicativo inteiro (`MotorAppTest.kt`)
precisa chegar nessa tela de fundo, pra ver e responder o pedido de permissão
de Bluetooth. O da ligação entre a tela de entrada do aplicativo
(`MainActivity`) e o `MotorApp()` (`MainActivityMotorAppTest.kt`) só prova essa
ligação abrindo a `MainActivity` de verdade. Esta ADR decide a forma de cada
um; pra uma tela testada sozinha, a decisions/0037 continua valendo.

**Status:** aceito — substitui, em
[decisions/0037](0037-ferramenta-de-teste-das-telas-compose.md), o ponto 2 só
pros dois testes abaixo; o restante dela continua valendo.

**Contexto:**

decisions/0037, ponto 2, manda montar todo teste de tela com
`createComposeRule()`, "nunca `createAndroidComposeRule<Activity>()`", porque
"uma tela do motor é testada isolada, recebendo um `SessionUiState`/
`SessionScreen` já pronto como parâmetro" e "nenhuma tela depende de uma
`Activity` específica pra ser testada". Dois testes do módulo ficaram fora
dessa regra, sem registro em documento nenhum:

1. **`MotorAppTest.kt`**, desde a implementação de
   [decisions/0053](0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md):
   `createAndroidComposeRule<ComponentActivity>()`. `MotorApp()` registra o
   pedido de permissão de Bluetooth no registro de resultados da tela que
   hospeda o conteúdo (decisions/0053, ponto 2). O teste precisa dessa tela
   pra conferir o pedido feito (`lastRequestedPermission`, do Robolectric) e
   devolver a resposta (`onRequestPermissionsResult`). `MotorApp()` continua
   montado pelo próprio teste (`setContent`), com os parâmetros que cada teste
   escolhe — o mesmo isolamento que o ponto 2 pede.
2. **`MainActivityMotorAppTest.kt`**, de
   [decisions/0057](0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md):
   `createAndroidComposeRule<MainActivity>()`. As quatro funções de ligação de
   `MainActivity` (decisions/0057, pontos 2 e 3) e a pergunta de recusa
   anterior (decisions/0053, ponto 1) chegam a `MotorApp()` como parâmetros,
   dentro do `setContent` da própria `MainActivity`. `MainActivityTest.kt`
   chama cada função direto, e `MotorAppTest.kt` entrega funções próprias no
   lugar delas: nenhum dos dois passa pela entrega em si. Como cada parâmetro
   tem valor padrão que não faz nada, apagar a entrega de uma delas compila,
   e nenhum dos dois falha.

Fonte oficial, lida em 28-12-2026 (GOOGLE, [s.d.]a, [s.d.]b; GOOGLE (ANDROID
TEAM), [s.d.]):

- "You construct the rules using factory functions, either `createComposeRule`
  or, if you need access to an activity, `createAndroidComposeRule`" — em
  tradução livre: as regras de teste são montadas por funções de fábrica,
  `createComposeRule` ou, quando o teste precisa ter acesso à tela de fundo
  (a `Activity`), `createAndroidComposeRule`. É o caso 1.
- Sobre `createAndroidComposeRule`: "This method is useful for tests that
  require a custom Activity. This is usually the case for tests where the
  compose content is set by that Activity, instead of via the test rule's
  setContent" — em tradução livre: útil pra teste que exige uma `Activity`
  própria, normalmente quando o conteúdo em Compose é montado por essa
  `Activity`, e não pelo `setContent` do teste. É o caso 2.
- O código-fonte da própria biblioteca de teste mostra que
  `createComposeRule()` é, por dentro,
  `createAndroidComposeRule<ComponentActivity>()`: a tela de fundo do caso 1 é
  a mesma de qualquer teste de tela, só que acessível ao teste.

Alternativas consideradas:

- Pro caso 1, manter `createComposeRule()` e chegar na tela de fundo por dentro
  do conteúdo (lendo o `Context` da composição e convertendo pra `Activity`):
  leva à mesma tela por um caminho que a fonte oficial não descreve, só pra
  conservar o nome da função.
- Pro caso 2, abrir a `MainActivity` pelo Robolectric sem regra de Compose
  (`Robolectric.buildActivity`): perde os buscadores de tela do Compose
  (`onNodeWithText` e afins), que levam a sessão até a tela de jogo pelo
  caminho de verdade (Navegação, Configuração, Consentimento). Ou continuar só
  com funções falsas no lugar das de `MainActivity`, como `MotorAppTest.kt` já
  faz: não exercita a entrega das funções reais.

**Decisão:**

1. Teste de uma tela isolada continua como decisions/0037, ponto 2:
   `createComposeRule()`.
2. Teste de `MotorApp()` (`MotorAppTest.kt`):
   `createAndroidComposeRule<ComponentActivity>()` — a mesma tela de fundo
   genérica de `createComposeRule()`, aberta ao teste pra ele conferir e
   responder o pedido de permissão de Bluetooth. Nenhuma `Activity` do próprio
   aplicativo.
3. Teste da ligação real entre `MainActivity` e `MotorApp()`
   (`MainActivityMotorAppTest.kt`): `createAndroidComposeRule<MainActivity>()`
   — o único teste que abre a `MainActivity` de verdade, só pra provar, de
   ponta a ponta, que as funções dela chegam a `MotorApp()` e fazem o que
   decisions/0057 decide. O que depende do aparelho (antena NFC simulada,
   permissão de Bluetooth, pacote de conteúdo guardado) fica pronto antes de a
   tela abrir: `MainActivity` procura o NFC em `onCreate`, e a Navegação lê o
   conteúdo guardado já na primeira composição.
4. Mesma ferramenta de [decisions/0025](0025-ferramenta-de-teste-do-modulo-app.md)
   (Robolectric 4.16.1, sob JUnit 4) e mesma pasta (`test`): nenhuma
   dependência nova.

**Consequências:**

- decisions/0037 ganha nota de acompanhamento apontando pra cá.
- `architecture.md` registra a ferramenta de teste de `MotorApp()` (seção
  "Ponto de entrada real (MotorApp)") e a da ligação real de `MainActivity`
  (seção "Pacote `connectivity`"), na mesma tarefa desta ADR.
- O que `MainActivityMotorAppTest.kt` confere fica no próprio teste: com e sem
  a permissão de Bluetooth, a peça lida chega à sessão como tentativa, e a
  saída desfaz as ligações (decisions/0057; decisions/0052, ponto 3).

**Nota de acompanhamento — 30-12-2026:**

*Resumo simples:* as duas funções dos pontos 2 e 3 passam a ser as da versão
nova da ferramenta de teste do Compose (a v2) —
[decisions/0061](0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md).
A escolha da tela de fundo de cada teste não muda.

*Detalhe técnico:* `createAndroidComposeRule<ComponentActivity>()` e
`createAndroidComposeRule<MainActivity>()` passam a vir de
`androidx.compose.ui.test.junit4.v2`. Os pontos 1 a 4 continuam valendo.

## Referências

Fontes externas consultadas para embasar esta decisão, no formato definido pela
norma ABNT NBR 6023 (Informação e documentação — Referências). Citações
traduzidas livremente no corpo do documento; texto original preservado entre
aspas antes da tradução. Citadas no corpo do documento como (ENTIDADE, ano).

GOOGLE. **Test your Compose layout**. Android Developers, [s.d.]a. Disponível
em: https://developer.android.com/develop/ui/compose/testing. Acesso em: 28
dez. 2026. Mesma fonte já citada em
[decisions/0037](0037-ferramenta-de-teste-das-telas-compose.md).

GOOGLE. **androidx.compose.ui.test.junit4**. Android Developers — referência
de API, [s.d.]b. Disponível em:
https://developer.android.com/reference/kotlin/androidx/compose/ui/test/junit4/package-summary.
Acesso em: 28 dez. 2026.

GOOGLE (ANDROID TEAM). **androidx/androidx** [repositório de código-fonte].
GitHub, [s.d.]. Disponível em: https://github.com/androidx/androidx. Acesso em:
28 dez. 2026. Nota sobre uso: consultado por leitura direta de
`compose/ui/ui-test-junit4/src/androidMain/kotlin/androidx/compose/ui/test/junit4/AndroidComposeTestRule.android.kt`
(branch `androidx-main`), não por resultado de busca de código.
