# 0061 — Testes de tela montados pela versão v2 da ferramenta de teste do Compose

Resumo em linguagem simples: os testes de tela do motor montam o ambiente pelo jeito antigo da
ferramenta de teste do Compose (a "v1"), que a própria ferramenta marca como ultrapassado. Nele, o
resto de um trabalho que a tela manda pra uma linha de fundo — carregar uma imagem, ler ou gravar
um arquivo — continua nessa linha, diferente do aplicativo de verdade, onde ele volta pra linha
principal. Esta ADR passa todos os testes de tela pra versão nova (a "v2"), em que esse resto entra
numa fila e roda na linha principal do teste, quando o teste avança.

**Status:** aceito — fixa a versão das funções que
[decisions/0037](0037-ferramenta-de-teste-das-telas-compose.md) (ponto 2) e
[decisions/0058](0058-tela-de-fundo-dos-testes-de-motorapp-e-da-mainactivity.md) (pontos 2 e 3)
escolheram; o restante das duas continua valendo.

**Contexto:**

decisions/0037, ponto 2, e decisions/0058, pontos 2 e 3, escolheram as funções que montam o
ambiente dos testes de tela — `createComposeRule()` pra tela testada sozinha,
`createAndroidComposeRule<ComponentActivity>()` e `createAndroidComposeRule<MainActivity>()` pros
dois testes do aplicativo inteiro —, sem escolher versão: quando as duas foram escritas, as
funções de `androidx.compose.ui.test.junit4` (v1) eram as únicas usadas no módulo. A biblioteca em
uso (Compose 1.12.0, pela BOM 2026.08.00, declarada junto com decisions/0037) já traz a v2 das mesmas funções, em
`androidx.compose.ui.test.junit4.v2`, e marca a v1 como ultrapassada.

A investigação da falha isolada de `MotorAppTest.kt` achou o efeito disso no módulo: na v1, o resto
de um trabalho que a tela manda pra uma linha de fundo continua nessa linha — achado em
[findings.md](<../docs/findings.md#2026-12-30-nos-testes-de-tela-o-trabalho-de-fundo-da-tela-continuava-fora-da-linha-principal>),
investigação em
[analysis.md](<../docs/analysis.md#2026-12-30-investigacao-da-falha-isolada-de-motorapptest>). O
caminho exato até aquele erro não se confirmou; é, porém, o único trabalho da tela que roda fora da
linha principal no roteiro do teste que falhou, e só existe no ambiente de teste.

Fontes oficiais, lidas na própria fonte em 29-12-2026 (GOOGLE, [s.d.]; GOOGLE (ANDROID OPEN SOURCE
PROJECT), [s.d.]):

- "While the v1 APIs relied on the `UnconfinedTestDispatcher`, the v2 APIs use the
  `StandardTestDispatcher` by default for the running composition" — em tradução livre: a v1 usa o
  `UnconfinedTestDispatcher`; a v2 usa, por padrão, o `StandardTestDispatcher` na composição.
- "v1 APIs (`UnconfinedTestDispatcher`): When a coroutine was launched, it executed immediately on
  the current thread... Unlike production behavior, this immediate execution could inadvertently
  mask real timing issues or race conditions that would occur in a live application" — em tradução
  livre: na v1, a tarefa rodava na hora, na linha de execução em que estava; diferente do
  aplicativo de verdade, isso podia esconder, sem querer, problemas reais de tempo e de corrida
  entre tarefas.
- "v2 APIs (`StandardTestDispatcher`): When a coroutine is launched, it is queued and does not
  execute until the test explicitly advances the virtual clock. Standard Compose test APIs (such as
  `waitForIdle()`) already handle this synchronization" — em tradução livre: na v2, a tarefa entra
  numa fila e só roda quando o teste avança o relógio; as esperas da própria ferramenta (como
  `waitForIdle()`) já fazem isso.
- "The v1 APIs are deprecated, and it's strongly recommended to migrate to the new APIs" — em
  tradução livre: a v1 está ultrapassada, e a migração é fortemente recomendada. A mesma
  recomendação aparece no aviso que a própria biblioteca dá ao compilar cada um dos nove arquivos
  de teste de tela.
- Código-fonte da biblioteca: na v1, o distribuidor da composição é um `UnconfinedTestDispatcher`
  (`createDefaultTestDispatcher`); depois de cada tarefa retomada, as mudanças de estado são
  aplicadas na linha em que ela foi retomada (`ApplyingContinuationInterceptor`). Fora dos testes,
  a composição de uma tela usa `AndroidUiDispatcher.CurrentThread`, a linha da própria tela
  (`createLifecycleAwareWindowRecomposer`).

Alternativas consideradas:

- Manter a v1: o ambiente de teste segue diferente do aplicativo justo no ponto que a falha isolada
  envolveu, e numa versão que a própria biblioteca já marcou pra sair.
- Manter a v1, passando um `StandardTestDispatcher` à mão (`effectContext`) — o jeito de optar
  antes de a v2 existir: chega no mesmo distribuidor da v2 por um caminho que a biblioteca já marca
  como ultrapassado.
- Mudar o código do aplicativo pra forçar a volta à linha principal depois de cada trabalho de
  fundo: mexe no aplicativo por um comportamento que só existe no teste — no aplicativo de verdade,
  a volta já acontece —, e não alcança a leitura contínua da escolha de consentimento, que corre
  dentro do DataStore.
- Tratar uma falha sem nenhuma conferência como ruído e rodar o teste de novo: esconde o que a
  falha pode estar dizendo, em vez de tirar a diferença de ambiente que a investigação achou.

**Decisão:**

1. Todo teste de tela do módulo `app` monta o ambiente pela v2:
   `androidx.compose.ui.test.junit4.v2.createComposeRule()` pra tela testada sozinha
   (decisions/0037, ponto 2) e `androidx.compose.ui.test.junit4.v2.createAndroidComposeRule<...>()`
   pros dois testes do aplicativo inteiro (decisions/0058, pontos 2 e 3). Mesma ferramenta
   (Robolectric 4.16.1, sob JUnit 4), mesma pasta (`test`), mesma versão da biblioteca: nenhuma
   dependência nova.
2. Nenhum teste escolhe o distribuidor à mão: vale o padrão da v2.
3. Quando uma conferência depende de uma tarefa que a v2 deixou na fila, o teste espera pelos
   meios da própria ferramenta — os buscadores de tela (`onNodeWithText` e afins, que já esperam a
   tela parar), `waitForIdle`, `runOnIdle` —, nunca por tempo fixo nem rodando o teste de novo.

**Consequências:**

- decisions/0037 e decisions/0058 ganham nota de acompanhamento apontando pra cá.
- `architecture.md` registra a versão nas três seções que citam as funções de montar o teste de
  tela: "Interface", "Ponto de entrada real (MotorApp)" e "Pacote `connectivity`".
- Conferido depois da troca, em
  [analysis.md](<../docs/analysis.md#2026-12-30-testes-de-tela-na-versao-v2-conferidos-com-erros-plantados>):
  com a v2, o resto do trabalho de fundo da tela roda na linha principal do teste, e os testes de
  tela continuam caindo com os erros plantados a partir das regras das decisões que eles conferem.
- Fica de fora: a causa exata da falha de 29-12-2026 segue sem confirmação. Se ela voltar com a v2,
  não vem mais dessa diferença de ambiente.

## Referências

Fontes externas consultadas para embasar esta decisão, no formato definido pela norma ABNT NBR 6023
(Informação e documentação — Referências). Citações traduzidas livremente no corpo do documento;
texto original preservado entre aspas antes da tradução. Citadas no corpo do documento como
(ENTIDADE, ano).

GOOGLE. **Configure the test environment with v2 testing APIs**. Android Developers — Jetpack
Compose, [s.d.]. Disponível em: https://developer.android.com/develop/ui/compose/testing/migrate-v2.
Acesso em: 29 dez. 2026.

GOOGLE (ANDROID OPEN SOURCE PROJECT). **platform/frameworks/support** [repositório de
código-fonte]. Android Open Source Project, [s.d.]. Disponível em:
https://android.googlesource.com/platform/frameworks/support. Acesso em: 29 dez. 2026. Nota sobre
uso: lidos, no ramo `androidx-main`, `compose/ui/ui-test/src/androidMain/kotlin/androidx/compose/ui/test/ComposeUiTest.android.kt`,
`compose/ui/ui-test/src/commonMain/kotlin/androidx/compose/ui/test/ApplyingContinuationInterceptor.kt`,
`compose/ui/ui-test/src/jvmAndAndroidMain/kotlin/androidx/compose/ui/test/TestMonotonicFrameClock.jvmAndAndroid.kt`,
`compose/ui/ui-test/src/jvmAndAndroidMain/kotlin/androidx/compose/ui/test/FrameDeferringContinuationInterceptor.jvmAndAndroid.kt`
e `compose/ui/ui/src/androidMain/kotlin/androidx/compose/ui/platform/WindowRecomposer.android.kt`.
O ramo é mais novo que a versão em uso; o que a versão em uso faz foi confirmado pelo aviso que ela
mesma dá ao compilar e pelo teste ao vivo descrito em `analysis.md`.
