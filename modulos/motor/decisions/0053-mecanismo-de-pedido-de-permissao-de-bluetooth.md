# 0053 — Mecanismo do pedido de permissão de Bluetooth em tempo de execução

Resumo em linguagem simples: `decisions/0018` já tinha decidido *quando*
pedir a permissão de Bluetooth pra pessoa (no momento de começar uma
sessão) e *quais* permissões pedir, mas deixou de fora o mecanismo
exato -- qual código dispara o pedido, o que mostrar antes dele, e o
que fazer se a pessoa recusar. Esta ADR decide esse mecanismo, a partir
de uma pesquisa nova na fonte oficial (a antiga já estava citada desde
agosto e o próprio `decisions/0018` avisava que esse assunto muda).

**Status:** aceito

**Contexto:**

Achado completo da lacuna:
[findings.md#2026-12-16-leitura-de-peca-ainda-nao-chega-no-sessionviewmodel-real](<../docs/findings.md#2026-12-16-leitura-de-peca-ainda-nao-chega-no-sessionviewmodel-real>)
(o pedido de permissão foi citado ali como consequência indireta) e
[findings.md#2026-12-18-startscanandconnect-sem-checagem-de-permissao-de-bluetooth](<../docs/findings.md#2026-12-18-startscanandconnect-sem-checagem-de-permissao-de-bluetooth>)
(a checagem já existe, o pedido em si não). `decisions/0018` já fixou o
momento (início de sessão) e a lista de permissões por versão de
Android (`requiredBluetoothPermissions()`, já escrita); deixou
explicitamente de fora "o texto exato mostrado pra pessoa... e como a
pessoa fica sabendo se o Bluetooth ou NFC estão desligados", empurrando
os dois pra "desenho visual das telas, ainda pendente" -- referência já
desatualizada (o desenho visual terminou, ver `architecture.md`,
seção Interface), mas que nunca cobriu este ponto específico de
qualquer forma.

[decisions/0052](0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md)
já decidiu onde a ligação real do Bluetooth acontece hoje: dentro de
`MainActivity`, disparada por dois parâmetros novos de `MotorApp()`
(`onGameSessionActivated`/`onGameSessionDeactivated`), nunca entregando
a `Activity` inteira pro Compose -- só funções específicas, seguindo a
recomendação oficial já citada lá de preferir o canal mais específico
disponível.

[decisions/0017](0017-quem-decide-a-tecnologia-de-leitura.md) já
decidiu que o aplicativo mantém os dois caminhos de leitura (NFC e
Bluetooth) sempre disponíveis ao mesmo tempo, sem escolha automática —
qual caminho funciona de verdade depende só do que a pessoa ligou e do
que ela concedeu. Essa independência entre os dois caminhos é o que
permite, abaixo, tratar a recusa da permissão de Bluetooth sem precisar
de nenhum estado de erro novo: o caminho por NFC simplesmente continua
intacto.

Pesquisa feita antes desta decisão, em fonte oficial, lida por inteiro
(não resumo de busca) -- a mesma página já citada em `decisions/0018`,
reconferida agora porque aquele documento já avisava que esse assunto
muda:

- GOOGLE, [s.d.]a ("Request runtime permissions"): "Ask for a
  permission in context, when the user starts to interact with the
  feature that requires it" -- confirma que `decisions/0018` continua
  certo sobre o momento, sem precisar de ajuste.
- Mesma fonte, fluxo completo recomendado: checar se a permissão já
  foi concedida; se não, checar `shouldShowRequestPermissionRationale()`
  -- "If this method returns true, show an educational UI to the user.
  In this UI, describe why the feature... needs a particular
  permission"; só então disparar o pedido de verdade. Ou seja, o texto
  de explicação não aparece sempre -- só depois de uma recusa anterior,
  nunca na primeira vez.
- Mesma fonte, sobre o mecanismo recomendado: "use the RequestPermission
  contract... it is the recommended solution when possible" -- pra mais
  de uma permissão ao mesmo tempo (o caso daqui, ver
  `requiredBluetoothPermissions()`), o equivalente é
  `RequestMultiplePermissions`, registrado via `registerForActivityResult()`
  (ou, em Compose, `rememberLauncherForActivityResult`), guardando o
  retorno como um `ActivityResultLauncher` chamado depois com `.launch(...)`.
- Mesma fonte, sobre recusa: "Don't block the user interface"; "Accept
  the user's preference... persistent nagging to reconsider is not
  respectful"; "Minimize functionality loss" -- a pessoa que recusar
  continua jogando normalmente; nenhum aviso bloqueante, nenhuma
  insistência repetida.

**Decisão:**

1. `MotorApp()` ganha um terceiro parâmetro novo, também com valor
   padrão que não faz nada (preserva as chamadas já existentes em
   `MotorAppTest.kt`, mesmo cuidado de `decisions/0052`):

   ```
   fun MotorApp(
       onGameSessionActivated: (PieceReadListener, ConnectionStateListener, RadioStateListener) -> Unit = { _, _, _ -> },
       onGameSessionDeactivated: () -> Unit = {},
       shouldShowBluetoothPermissionRationale: () -> Boolean = { false },
   )
   ```

   `MainActivity` entrega a versão real:
   `{ requiredBluetoothPermissions().any { ActivityCompat.shouldShowRequestPermissionRationale(this, it) } }`
   -- nunca a própria `Activity` nem um `Context` convertido pra ela,
   só a pergunta específica que falta responder, mesmo padrão de
   `decisions/0052`.

2. Dentro de `MotorApp()`, um `ActivityResultLauncher` é registrado uma
   única vez, por `rememberLauncherForActivityResult(RequestMultiplePermissions())`
   -- mecanismo nativo do Compose, hospedado pela própria `MainActivity`
   (que já estende `ComponentActivity`), sem precisar de nenhuma
   referência nova a ela.

3. No mesmo ponto em que `decisions/0052` já verifica `activeSession`
   pra chamar `onGameSessionActivated`, a ordem passa a ser:
   - Permissão já concedida (`hasBluetoothPermissions`, já existente)
     -> chama `onGameSessionActivated` direto, sem nenhuma mudança.
   - Permissão não concedida, mas `shouldShowBluetoothPermissionRationale()`
     devolve falso (nunca foi recusada antes) -> dispara o pedido do
     sistema direto, sem nenhuma explicação extra (mesma lógica da
     fonte oficial: pedir em contexto já basta na primeira vez).
   - Permissão não concedida e `shouldShowBluetoothPermissionRationale()`
     devolve verdadeiro (já recusada antes) -> mostra, numa camada
     própria dentro do `Box` de `SessionGameScreen` (visível
     independente de qual `SessionScreen` está em tela no momento,
     nunca amarrada a um estado específico como `AwaitingAttempt`, já
     que o pedido acontece assim que a sessão começa a existir, antes
     mesmo de a tela chegar lá), uma frase curta explicando o motivo e
     oferecendo o botão que dispara o pedido -- nunca uma tela nova,
     nunca travando quem só quer continuar pelo NFC.
   - Resultado do pedido: concedida -> chama `onGameSessionActivated`
     agora; recusada -> não chama nada -- o caminho por Bluetooth
     simplesmente não ativa, o caminho por NFC continua intacto (mesma
     independência entre os dois já fixada em
     [decisions/0017](0017-quem-decide-a-tecnologia-de-leitura.md)),
     sem precisar de nenhum estado de erro novo.

4. Texto da explicação (ponto 3, terceiro caso), em português simples:
   "O NEXO usa Bluetooth só pra se conectar ao acessório físico de
   leitura de peças, se você preferir ele em vez da antena do próprio
   celular. Recusando, continua dando pra jogar normalmente, lendo a
   peça direto pelo celular." -- cobre as duas exigências da fonte
   oficial (explicar o quê e o porquê; deixar claro que recusar não
   impede o uso do aplicativo).

**Consequências:**

- `decisions/0018` continua correta sobre momento e lista de
  permissões -- esta ADR só fecha o mecanismo concreto que faltava,
  igual `decisions/0052` fechou o mecanismo de ligação do rádio.
- Nenhuma classe nova de erro nem tela nova: o resultado de recusa
  reaproveita a mesma independência NFC/Bluetooth já decidida em
  `decisions/0017`, e a explicação aparece numa camada própria dentro
  do `Box` de `SessionGameScreen`, no mesmo espírito não bloqueante que
  `decisions/0044` já usa pra rádio desligado -- só o texto muda
  conforme o motivo (rádio desligado ou permissão ausente).
- `MotorAppTest.kt` continua testável sem nenhuma `Activity` real --
  o terceiro parâmetro de `MotorApp()` também tem valor padrão vazio.
- `architecture.md`, seção "Ponto de entrada real (MotorApp)", precisa
  de um parágrafo novo registrando este mecanismo -- feito na mesma
  tarefa desta ADR.
- Escrita do código em si (o `ActivityResultLauncher`, a ligação em
  `MainActivity`, o texto no indicador) continua como pendência própria
  em `tasks.md` -- esta ADR decide o desenho, não implementa.

**Nota de acompanhamento — 27-12-2026:**

*Resumo simples:* concedida a permissão de Bluetooth, esta decisão
chamava a mesma função que também liga a leitura por NFC à sessão — por
isso, sem a permissão, nem o NFC chegava nela.
[decisions/0057](0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md)
separa as duas ligações: a permissão passa a decidir só a do Bluetooth.

*Detalhe técnico:* substituídos por decisions/0057: a assinatura
completa de `MotorApp()` do ponto 1 (o parâmetro
`shouldShowBluetoothPermissionRationale` continua, igual) e, no ponto 3,
a função chamada com a permissão concedida —
`onBluetoothAccessoryActivated`, no lugar de `onGameSessionActivated`.
Continuam valendo: o ponto 2, a ordem de checagem do ponto 3 e o texto
do ponto 4.

## Referências

Fonte externa citada no Contexto, no formato definido pela norma ABNT
NBR 6023 (Informação e documentação — Referências). Citada no corpo do
documento como (ENTIDADE, ano, letra).

GOOGLE. **Request runtime permissions**. Android Developers, [s.d.]a.
Disponível em: https://developer.android.com/training/permissions/requesting.
Acesso em: 18 dez. 2026. Mesma fonte já citada em
[decisions/0018](0018-estrategia-de-permissao-de-bluetooth-e-nfc.md),
reconferida nesta data porque aquele documento já avisava que esse
assunto muda com o tempo.
