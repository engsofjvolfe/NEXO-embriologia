# 0052 — Como `MotorApp()` liga o rádio (NFC/Bluetooth) ao `SessionViewModel` real

Resumo em linguagem simples: mesmo com o `SessionViewModel` (a peça que
guarda o estado de uma partida em andamento) já pronta pra receber o
aviso de "peça lida", e mesmo com a leitura de NFC e Bluetooth já
funcionando por fora, não existia nenhum fio ligando as duas pontas
dentro das telas construídas em Jetpack Compose (a ferramenta usada
pra desenhar a tela). Esta ADR decide esse fio.

**Status:** aceito

**Contexto:**

Achado completo da lacuna:
[findings.md#2026-12-16-leitura-de-peca-ainda-nao-chega-no-sessionviewmodel-real](<../docs/findings.md#2026-12-16-leitura-de-peca-ainda-nao-chega-no-sessionviewmodel-real>).
[decisions/0020](0020-ligacao-entre-leitura-de-peca-e-a-tela.md) já
tinha decidido o formato geral (a tela repassa o aviso pro `ViewModel`
por função direta, nunca o `ViewModel` conhece a tela) — essa parte
continua certa e não muda aqui. O que faltava, e o próprio achado de
16-12-2026 já apontava como "escolha real entre alternativas, fora do
alcance" da tarefa anterior, é só o mecanismo concreto: como a
`Activity` (`MainActivity`, a tela principal do aplicativo) entrega a
referência de que precisa pra dentro da árvore de Compose, sem quebrar
o teste já existente de `MotorApp()` (`MotorAppTest.kt`), que roda sem
nenhuma `Activity` de verdade por trás (Robolectric,
`createComposeRule()`).

[decisions/0017](0017-quem-decide-a-tecnologia-de-leitura.md) já
decidiu que o aplicativo mantém os dois caminhos de leitura (NFC e
Bluetooth) sempre disponíveis ao mesmo tempo — não há escolha
automática do aplicativo entre os dois. O momento em que cada caminho
liga, porém, não é o mesmo pros dois — ver Decisão, ponto 1.

Pesquisa feita antes desta decisão, em fonte oficial, lida por
inteiro (não resumo de busca):

- GOOGLE, [s.d.]a ("UI layer"): "Keep UI logic in the UI, not in the
  ViewModel, particularly when it involves UI types like Context. [...]
  Simple classes created in the UI can take Android SDK dependencies
  because they follow the lifecycle of the UI; ViewModel objects have a
  longer lifespan." Em tradução livre: código que depende de um recurso
  do próprio Android (como o leitor de NFC ou um serviço vinculado)
  precisa morar do lado da tela, nunca dentro do `ViewModel` — confirma
  que o ponto 1 de `decisions/0020` (`MainActivity` continua dona da
  conectividade) está certo, sem precisar de ajuste.
- GOOGLE, [s.d.]b (`LocalActivity`, biblioteca
  `androidx.activity.compose`, versão 1.10.0 em diante): "when possible
  you should always prefer using the finer grained composition locals
  where available. This API should be used as a fallback when the
  required API is only available via Activity." Em tradução livre:
  quando possível, prefira sempre a referência mais específica
  disponível; peça a `Activity` inteira só quando não houver outro
  jeito — orienta a não entregar a `MainActivity` inteira pra dentro do
  Compose quando só uma capacidade específica é necessária.
- GOOGLE, [s.d.]c (codelab "Jetpack Compose Navigation"): recomenda
  manter uma dependência (no exemplo do codelab, o controlador de
  navegação) "hoisted" — entregue de fora, como parâmetro, pro
  Composable de nível mais alto — pra permitir testar esse Composable
  isoladamente, sem precisar de uma instância real ou simulada daquela
  dependência.
- GOOGLE, [s.d.]d ("Side-effects in Compose"): descreve `DisposableEffect`
  como o mecanismo indicado pra registrar e, principalmente,
  desregistrar automaticamente algo externo (no exemplo do próprio
  texto, um observador de ciclo de vida) sempre que o valor usado como
  chave muda ou o Composable sai de composição.

Fatos confirmados por leitura direta do código já existente (não
presumidos):

- `SessionViewModel.kt` (linha 52) já implementa `PieceReadListener`,
  `ConnectionStateListener` e `RadioStateListener` diretamente — uma
  instância de `SessionViewModel` já serve, ela mesma, como os três
  ouvintes; nenhuma peça tradutora nova é necessária desse lado.
- `MainActivity.kt` expõe `pieceReadListener`/`radioStateListener`,
  usados só pelo NFC; nenhum código, em nenhum arquivo do módulo `app`,
  vincula (`bindService`) o `BleAccessoryService` ainda.
- `MotorApp()` (`app/ui/MotorApp.kt`) não recebe nenhum parâmetro hoje;
  já usa `LocalContext.current`, mas só pra operação genérica de
  arquivo, nunca algo específico de `Activity`.
- `MotorAppTest.kt` chama `composeTestRule.setContent { MotorApp() }`
  sem nenhum argumento, em quinze testes — qualquer mudança de
  assinatura precisa manter essas quinze chamadas funcionando sem
  alteração.
- O momento em que existe, de fato, alguém pra receber o aviso de peça
  lida é só enquanto existe uma sessão real (`activeSession`, dentro de
  `MotorApp()`) — fora disso (Navegação, Configuração, Consentimento,
  Resultado sem sessão), não há `SessionViewModel` nenhum pra entregar o
  aviso.

**Decisão:**

1. `MainActivity` vincula o `BleAccessoryService` e chama
   `startScanAndConnect()`/`disconnect()` dentro dos próprios pontos 3
   e 4 abaixo (ativação/desativação de sessão), nunca em
   `onStart`/`onStop` — `decisions/0018` já fixa que esse `Service` só
   deve ser iniciado depois da permissão de Bluetooth concedida, pedida
   no momento em que uma sessão está prestes a começar, nunca antes. O
   NFC continua ligado sempre que a `Activity` está em primeiro plano,
   sem mudança (`onResume`/`onPause`, já existente) — não depende de
   permissão de risco.
2. `MotorApp()` ganha dois parâmetros novos, cada um com um valor
   padrão que não faz nada — garante que as quinze chamadas já
   existentes em `MotorAppTest.kt` continuem compilando e passando sem
   nenhuma alteração:

   ```
   fun MotorApp(
       onGameSessionActivated: (PieceReadListener, ConnectionStateListener, RadioStateListener) -> Unit = { _, _, _ -> },
       onGameSessionDeactivated: () -> Unit = {},
   )
   ```

3. Dentro de `MotorApp()`, um efeito colateral associado à identidade
   de `activeSession` (`DisposableEffect(activeSession)`) chama
   `onGameSessionActivated` com a instância atual de `SessionViewModel`
   (que já serve como os três ouvintes, ponto acima) assim que uma
   sessão passa a existir, e chama `onGameSessionDeactivated` dentro de
   `onDispose` — cobrindo, de uma vez só, toda troca de sessão e toda
   saída da tela de jogo (sair, terminar sem próximo evento, voltar à
   Navegação), sem duplicar a chamada em cada botão que pode levar a
   isso.
4. `MainActivity`, ao chamar `setContent { MotorApp(...) }`, entrega as
   duas funções de verdade: a de ativação grava os três ouvintes
   recebidos nas propriedades que já existem (`pieceReadListener`,
   `radioStateListener`, mais `connectionStateListener`, nova) e então
   executa o ponto 1 inteiro do lado Bluetooth (vincular, repassar os
   três ouvintes pro `BleAccessoryService`, escanear); a de desativação
   desfaz o ponto 1 (desconectar, desvincular) e limpa as três
   propriedades (atribuindo `null`). Em nenhum momento `MotorApp()`
   recebe a própria `MainActivity`, nem um `Context` convertido pra
   ela — só as duas funções específicas, seguindo a recomendação
   oficial (GOOGLE, [s.d.]b) de preferir o canal mais específico
   disponível em vez da referência inteira.

**Consequências:**

- `MotorAppTest.kt` continua testável sem nenhuma `Activity` real — os
  dois parâmetros novos de `MotorApp()` têm valor padrão vazio.
- A pendência "Ligar a leitura de peça (NFC ou Bluetooth) ao
  `SessionViewModel` real" (`tasks.md`) fica resolvida por esta ADR
  junto com a implementação que a segue.
- `decisions/0020` e `decisions/0017` continuam corretas, sem nenhuma
  revisão — esta ADR só completa o mecanismo concreto que faltava,
  dentro da ferramenta de tela (Jetpack Compose) que ainda não existia
  quando `decisions/0020` foi escrita.
- `architecture.md`, seções "Ligação com o núcleo do motor" e "Ponto de
  entrada real (MotorApp)", precisam de ajuste pra registrar esse
  mecanismo — feito na mesma tarefa desta ADR.
- O aviso de "rádio desligado" (`RadioStateListener`, `decisions/0044`)
  e o estado de conexão do acessório (`ConnectionStateListener`)
  continuam chegando pelo mesmo canal, sem mudança de desenho — só
  passam a ter, de fato, alguém ligando a ponta de origem (o
  `BleAccessoryService` vinculado) à ponta de destino (o `ViewModel` da
  sessão em curso).

**Nota de acompanhamento — 27-12-2026:**

*Resumo simples:* esta decisão ligava a leitura por NFC e o acessório
por Bluetooth à sessão numa chamada só, feita só com a permissão de
Bluetooth concedida — sem a permissão, nem a leitura por NFC chegava na
sessão.
[decisions/0057](0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md)
separa as duas ligações; o restante desta decisão continua valendo.

*Detalhe técnico:* substituídos por decisions/0057: o ponto 2
(assinatura de `MotorApp()`) e o ponto 4 (o que as funções de ativação
e de desativação fazem em `MainActivity`). Continuam valendo: o ponto 1,
agora pela ativação do acessório por Bluetooth, e o ponto 3, agora pela
ativação da leitura por NFC.

## Referências

Fontes externas citadas no Contexto, no formato definido pela norma
ABNT NBR 6023 (Informação e documentação — Referências). Citadas no
corpo do documento como (ENTIDADE, ano, letra).

GOOGLE. **UI layer**. Android Developers, [s.d.]a. Disponível em:
https://developer.android.com/topic/architecture/ui-layer. Acesso em:
18 dez. 2026.

GOOGLE. **LocalActivity**. Android Developers — `androidx.activity.compose`
API reference, [s.d.]b. Disponível em:
https://developer.android.com/reference/kotlin/androidx/activity/compose/package-summary.
Acesso em: 18 dez. 2026.

GOOGLE. **Jetpack Compose Navigation**. Android Developers — codelab,
[s.d.]c. Disponível em:
https://developer.android.com/codelabs/jetpack-compose-navigation.
Acesso em: 18 dez. 2026.

GOOGLE. **Side-effects in Compose**. Android Developers, [s.d.]d.
Disponível em: https://developer.android.com/develop/ui/compose/side-effects.
Acesso em: 18 dez. 2026.
