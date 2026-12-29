# 0059 — A sessão pausada ignora a peça lida, e "Retomar" tira a sessão da pausa

Resumo em linguagem simples: depois de pausar — pelo botão ou por falta de
tentativa —, a partida continua ligada à leitura de peça, e uma peça encostada no
celular ainda conta como tentativa da partida pausada. Esta ADR decide onde essa
peça para: na própria partida, que passa a ignorar qualquer peça enquanto estiver
pausada, seja qual for o motivo da pausa. Junto, "Retomar" passa a tirar a partida
da pausa de verdade e a religar o relógio do tempo sem tentativa — sem isso, a
partida retomada continuaria ignorando toda peça.

Convenção dos códigos citados abaixo:
- `RF-PAU` — [`2 - requisitos-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/2 - requisitos-conceito-geral.md>), seção 6.12.
- `EI-VAL` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.4.
- `EI-PAU` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.12.
- `EI-REG` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.13.

**Status:** aceito — substitui, em
[decisions/0024](0024-mecanismo-do-gatilho-de-ociosidade.md), o ponto 2 (o que
liga e o que recomeça o relógio de ociosidade) e, no ponto 1, quando o relógio é
relançado; o restante dela continua valendo.

**Contexto:**

Achado completo:
[findings.md#2026-12-27-com-a-sessao-pausada-a-peca-lida-continua-chegando-a-sessao](<../docs/findings.md#2026-12-27-com-a-sessao-pausada-a-peca-lida-continua-chegando-a-sessao>).
A peça lida depois da ociosidade chega pelo mesmo caminho:
[findings.md#2026-12-28-a-ociosidade-marca-a-sessao-como-pausada-sem-mudar-a-tela-de-jogo](<../docs/findings.md#2026-12-28-a-ociosidade-marca-a-sessao-como-pausada-sem-mudar-a-tela-de-jogo>).

O comportamento esperado já está nos documentos aprovados e numa ADR aceita:

- RF-PAU-01: pausa e ociosidade têm o mesmo efeito — o estado é guardado e
  retomado exatamente de onde parou; a diferença entre as duas é só o que dispara
  cada uma.
- EI-PAU-01: nos dois casos, o motor grava a posição esperada, o evento e a sessão
  em curso, e marca a sessão como pausada.
- EI-VAL-01: a posição esperada, com que cada peça lida é comparada, é a de uma
  sessão em curso.
- EI-PAU-06: o tempo sem tentativa é contado dentro da sessão em curso.
- [decisions/0026](0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md),
  decisão 2, com a forma atual de `SessionState` em
  [decisions/0027](0027-sessionstate-referencia-o-evento-atual-pelo-nome.md): o
  campo `paused` cobre pausa e ociosidade juntas.

Uma peça que vira tentativa com a sessão pausada muda o estado guardado — a sessão
deixa de ser retomada exatamente de onde parou — e recomeça um relógio que só conta
numa sessão em curso.

Falta decidir onde a peça lida para. Três formas consideradas:

1. **Desfazer as duas ligações de leitura ao pausar, e refazê-las ao retomar**
   (`MotorApp()`, os dois pares de
   [decisions/0057](0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md)).
   A regra ficaria presa à tela, não à sessão: só valeria com a troca pra tela de
   Sessão pausada, e hoje a ociosidade marca a sessão como pausada sem trocar de
   tela (achado de 28-12-2026, acima) — o mesmo efeito de RF-PAU-01 dependeria de
   cada gatilho trocar de tela do mesmo jeito. Desfazer a ligação do acessório desconecta e desvincula o
   `BleAccessoryService` (decisions/0057, decisão 3) — cada retomada recomeçaria a
   busca e a conexão do acessório. E muda a regra de
   [decisions/0052](0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md), ponto
   3: a ligação acompanha a existência da sessão (`activeSession`), e pausar não
   encerra a sessão — "Retomar" continua a mesma.
2. **A função de tentativa do núcleo (`recordAttempt`, `core/session`) recusando um
   estado pausado.** O `SessionViewModel` continuaria recomeçando o relógio e
   trocando a tela pelo resultado da tentativa, a menos que também olhasse a pausa:
   a mesma regra em dois lugares, que podem divergir — mesmo motivo que descartou a
   forma 2 de decisions/0057.
3. **O `SessionViewModel` ignorando a peça lida enquanto a sessão está pausada.** É
   ele quem já decide quando uma leitura vira tentativa — só com `Reference` ou
   `AwaitingAttempt` à mostra
   ([decisions/0032](0032-gatilho-de-toque-entre-estados-do-sessionscreen.md),
   decisão 6) — e quem chama o núcleo com ela
   ([decisions/0020](0020-ligacao-entre-leitura-de-peca-e-a-tela.md), ponto 4).
   Olhando o campo `paused`, a regra vale pros dois gatilhos de uma vez, sem mexer
   nas ligações de leitura.

A forma 3 depende de uma peça que não existe: a retomada dentro do
`SessionViewModel` — "Retomar", na tela de Sessão pausada, só troca de tela, sem
tirar a sessão da pausa nem religar o relógio de ociosidade (achado completo em
[findings.md#2026-12-28-retomar-com-a-sessao-na-memoria-nao-tirava-a-sessao-da-pausa](<../docs/findings.md#2026-12-28-retomar-com-a-sessao-na-memoria-nao-tirava-a-sessao-da-pausa>)).
Sem a retomada, a forma 3 ignoraria toda peça depois de "Retomar", e o relógio só
voltaria a contar numa tentativa que, com a sessão pausada, nunca chega.

A forma 3, com a retomada, é a única que vale pros dois gatilhos pelo próprio
estado da sessão — sem depender de troca de tela nem mexer na ligação de leitura —,
com a regra num lugar só. Sem fonte externa: a escolha depende só de documentos
aprovados e de ADRs já aceitas.

**Decisão:**

1. **Com a sessão pausada (`SessionState.paused`, pelo botão ou pela ociosidade),
   o `SessionViewModel` ignora a peça lida** — nenhuma tentativa registrada,
   nenhuma troca de tela, nenhum recomeço do relógio de ociosidade. Essa checagem
   vem antes da que já existe pela situação da tela de jogo (decisions/0032,
   decisão 6).
2. **O `SessionViewModel` ganha `onResumeRequested()`**: tira a sessão da pausa
   (`resume`, `core/session`) e recomeça o relógio de ociosidade. Com a sessão já
   em curso, não faz nada. Não acrescenta nada ao registro da sessão — EI-REG-01
   lista pausa e ociosidade entre os fatos registrados, nunca a retomada — nem mexe
   no arquivo da sessão pausada
   ([decisions/0010](0010-persistencia-do-estado-de-sessao-pausada.md)).
3. **O relógio de ociosidade** (substitui o ponto 2 de decisions/0024 e, no ponto 1,
   quando o relógio é relançado) conta só
   com a sessão em curso: começa quando o `SessionViewModel` é criado, se a sessão
   começa em curso; recomeça a cada peça que vira tentativa de verdade e a cada
   retomada; nunca em pulo, dica, sugestão de estudo ou pedido de saída — como
   antes. Pausar pelo botão cancela o relógio, como já fazia; a ociosidade termina
   com ele vencido.
4. **"Retomar", na tela de Sessão pausada, com a sessão ainda na memória do
   aplicativo (`activeSession`), chama `onResumeRequested()` antes de voltar à
   tela de jogo.** Com a sessão lida do arquivo, na abertura do aplicativo, nada
   muda: não existe `SessionViewModel` reconstruído pra retomar (pendência
   "Persistir a configuração da sessão...", em
   [tasks.md](<../docs/tasks.md#em-aberto>)).
5. **As ligações de leitura não mudam**: seguem a existência da sessão, pausada ou
   não (decisions/0052, ponto 3; decisions/0057). Durante a pausa, o acessório por
   Bluetooth segue conectado e a leitura por NFC segue ligada à sessão — a peça
   lida chega ao `SessionViewModel` e é ignorada ali.

**Consequências:**

- Pausa e ociosidade passam a ter o mesmo efeito sobre a peça lida. O que a tela
  mostra quando a ociosidade vence é decisão à parte, tomada junto desta:
  [decisions/0060](0060-ociosidade-leva-a-tela-de-sessao-pausada.md).
- Retomar não exige religar nada: o acessório não perde a conexão durante a pausa.
- `architecture.md`, seções "Ligação com o núcleo do motor" e "Ponto de entrada
  real (MotorApp)", ajustada na mesma tarefa desta ADR; decisions/0024 ganha nota
  de acompanhamento apontando pra cá.
- Ficam de fora, cada uma com pendência própria em `tasks.md`: a linha de execução
  em que a peça lida chega ao `SessionViewModel` — a checagem da pausa roda onde a
  leitura já roda hoje, sem trava nova —; a peça lida com as demais situações da
  tela de jogo à mostra; e "Sair da sessão", na tela de Sessão pausada.
