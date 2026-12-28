# 0057 — Ligação da leitura por NFC separada da ligação do acessório por Bluetooth

Resumo em linguagem simples: o aplicativo lê a peça de dois jeitos — encostada
direto no celular (NFC) ou pelo acessório externo, ligado sem fio (Bluetooth).
Os dois deveriam funcionar um sem o outro, mas hoje se ligam à partida numa
chamada só, que só acontece com a permissão de Bluetooth concedida: recusada a
permissão, nem a peça encostada no celular chega na partida. Esta ADR separa as
duas ligações — cada uma liga no próprio momento, e a permissão de Bluetooth
passa a decidir só a do Bluetooth.

**Status:** aceito — substitui, em
[decisions/0052](0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md), os
pontos 2 e 4, e, em
[decisions/0053](0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md), a
assinatura de `MotorApp()` (ponto 1) e a função chamada com a permissão
concedida (ponto 3); o restante das duas continua valendo.

**Contexto:**

Achado completo da lacuna:
[findings.md#2026-12-27-sem-a-permissao-de-bluetooth-a-leitura-por-nfc-nao-chega-na-sessao](<../docs/findings.md#2026-12-27-sem-a-permissao-de-bluetooth-a-leitura-por-nfc-nao-chega-na-sessao>).

O comportamento esperado já está decidido em ADRs aceitas:

- [decisions/0017](0017-quem-decide-a-tecnologia-de-leitura.md): os dois
  caminhos de leitura existem sempre, ao mesmo tempo; qual funciona depende
  só do rádio que a pessoa ligou e da permissão que ela concedeu.
- [decisions/0018](0018-estrategia-de-permissao-de-bluetooth-e-nfc.md): a
  permissão de NFC não passa por pedido nenhum; o `BleAccessoryService` só é
  iniciado depois da permissão de Bluetooth concedida.
- [decisions/0052](0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md),
  ponto 1: o NFC fica ligado sempre que a `MainActivity` está em primeiro
  plano, sem depender de permissão de risco; o `BleAccessoryService` é
  vinculado na ativação, nunca em `onStart`/`onStop`.
- [decisions/0053](0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md),
  pontos 3 e 4: recusada a permissão, o caminho por NFC continua intacto; o
  texto mostrado depois de uma recusa diz que dá pra continuar jogando,
  "lendo a peça direto pelo celular".

Falta só o mecanismo que separa as duas ligações, hoje juntas na função de
ativação de decisions/0052 (ponto 4), chamada só com a permissão concedida
(decisions/0053, ponto 3). Quatro formas consideradas:

1. **Dois pares de chamada em `MotorApp()`, um por leitura.** O da leitura por
   NFC, chamado assim que a sessão existe; o do acessório por Bluetooth,
   chamado só com a permissão concedida — pela mesma checagem de
   decisions/0053, que hoje decide a chamada única.
2. **Uma chamada só, feita sempre, com `MainActivity` checando a permissão
   antes de vincular o `Service`.** Concedida a permissão mais tarde, pelo
   pedido que mora em `MotorApp()` (decisions/0053, ponto 2), `MainActivity`
   não fica sabendo — ainda faltaria um segundo aviso, de `MotorApp()` pra
   ela. E a regra "com a permissão, liga o Bluetooth" passaria a morar em dois
   lugares (`MotorApp()` decide se pede ou explica; `MainActivity` decide se
   vincula), duas cópias da mesma regra que podem divergir.
3. **Uma chamada só, vinculando o `Service` sempre, com a busca recusando
   sozinha sem a permissão** — `startScanAndConnect()` já devolve `false`
   nesse caso
   ([findings.md#2026-12-18-startscanandconnect-sem-checagem-de-permissao-de-bluetooth](<../docs/findings.md#2026-12-18-startscanandconnect-sem-checagem-de-permissao-de-bluetooth>)).
   Contraria decisions/0018 (o `Service` só é iniciado depois da permissão
   concedida), e a busca recusada no começo também precisaria de um segundo
   aviso pra recomeçar depois de uma permissão concedida.
4. **`MainActivity` descobrindo sozinha a permissão concedida, conferindo de
   novo ao voltar pra primeiro plano (`onResume`).** Leva o vínculo do
   Bluetooth pro ciclo de vida da tela, o que decisions/0052, ponto 1,
   descarta, e depende de a tela passar por `onResume` depois do pedido —
   comportamento que nenhum documento deste módulo fixa.

A forma 1 é a única que não precisa de aviso extra e deixa a regra da
permissão num lugar só — onde o pedido já mora. Sem fonte externa: a escolha
depende só de peças já fixadas nas ADRs citadas acima.

**Decisão:**

1. `MotorApp()` passa a ter dois pares de parâmetros, um por leitura, cada um
   com valor padrão que não faz nada — preserva as chamadas sem argumento de
   `MotorAppTest.kt`, mesmo cuidado de decisions/0052:

   ```
   fun MotorApp(
       onGameSessionActivated: (PieceReadListener, RadioStateListener) -> Unit = { _, _ -> },
       onGameSessionDeactivated: () -> Unit = {},
       shouldShowBluetoothPermissionRationale: () -> Boolean = { false },
       onBluetoothAccessoryActivated: (PieceReadListener, ConnectionStateListener, RadioStateListener) -> Unit = { _, _, _ -> },
       onBluetoothAccessoryDeactivated: () -> Unit = {},
   )
   ```

   Os dois pares recebem a mesma instância de `SessionViewModel` como
   ouvinte, como em decisions/0052.

2. **Leitura por NFC** — `onGameSessionActivated`/`onGameSessionDeactivated`:
   chamados pelo `DisposableEffect(activeSession)` de decisions/0052, ponto 3,
   assim que uma sessão passa a existir e quando ela deixa de existir, sem
   checagem de permissão nenhuma. Em `MainActivity`, a ativação grava os dois
   ouvintes recebidos nas propriedades que já existem (`pieceReadListener`,
   `radioStateListener`) e avisa ao `radioStateListener` o estado atual do NFC
   (`nfcAdapter?.isEnabled`) — a mesma checagem que `onResume` já faz
   ([decisions/0044](0044-deteccao-de-nfc-bluetooth-desligado-no-aparelho.md)).
   A sessão só passa a existir depois de um toque da pessoa na tela, com a
   `MainActivity` já em primeiro plano, portanto depois de `onResume`: sem
   essa checagem na ativação, um NFC já desligado no começo da sessão só
   chegaria a ela na próxima troca de estado do rádio. A desativação limpa as
   duas propriedades (`null`).

3. **Acessório por Bluetooth** — `onBluetoothAccessoryActivated`/
   `onBluetoothAccessoryDeactivated`: a checagem de permissão de
   decisions/0053, ponto 3, continua igual, na mesma ordem; só a função
   chamada com a permissão concedida (já concedida, ou concedida no retorno
   do pedido) passa a ser `onBluetoothAccessoryActivated`. Em `MainActivity`,
   a ativação faz a parte Bluetooth de decisions/0052, ponto 4: vincula o
   `BleAccessoryService` e, com ele vinculado, repassa os três ouvintes
   recebidos e busca o acessório (`startScanAndConnect()`); a desativação
   tira os três ouvintes do `Service`, desconecta (`disconnect()`) e
   desvincula, nessa ordem — sem os ouvintes, uma peça notificada pelo
   acessório enquanto a conexão termina já não chega à sessão que está
   saindo. `onBluetoothAccessoryDeactivated`
   só é chamada quando o acessório daquela sessão chegou a ser ativado — com a
   permissão recusada, ou com o pedido ainda sem resposta, não existe nada a
   desfazer.

4. Quando a sessão deixa de existir, os dois pares se desfazem no mesmo
   `onDispose`, na ordem inversa da ativação: primeiro o acessório, se ativado;
   depois a leitura por NFC.

**Consequências:**

- Com a permissão de Bluetooth recusada, a peça encostada no celular chega
  na sessão, e o aviso de NFC desligado também — o comportamento que
  decisions/0017 e decisions/0053 já descrevem. Com o pedido ainda sem
  resposta, a janela do sistema fica na frente da tela, que entra em pausa:
  o NFC fica desligado enquanto ela está aberta (decisions/0052, ponto 1) e
  volta assim que ela fecha, já ligado à sessão.
- `SessionViewModel` não muda: já serve, ele mesmo, como os três ouvintes
  (decisions/0052, Contexto). Sem o acessório ativado, ele nunca recebe estado
  de conexão — e a regra de decisions/0044 já trata esse caso (sem estado de
  conexão, só o NFC importa), sem mudança.
- Os três testes de `MotorAppTest.kt` que conferem que, sem a permissão,
  `onGameSessionActivated` não é chamado (listados no achado citado no
  Contexto) passam a conferir duas coisas separadas: a ativação da leitura
  por NFC acontece; a do acessório, não. Os testes da guarda de desativação
  passam a valer pro par do acessório. `MainActivityTest.kt` ganha a checagem
  do estado do NFC avisado na ativação.
- `architecture.md`, seções "Pacote `connectivity`" e "Ponto de entrada real
  (MotorApp)", ajustada na mesma tarefa desta ADR; decisions/0052 e
  decisions/0053 ganham nota de acompanhamento apontando pra cá.